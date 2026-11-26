package dev.bossesexpeditions.expedition;

import dev.bossesexpeditions.BossesExpeditions;
import dev.bossesexpeditions.ModBlocks;
import dev.bossesexpeditions.block.ExpeditionPortalBlock;
import dev.bossesexpeditions.config.ExpeditionConfig;
import dev.bossesexpeditions.config.SpawnOffset;
import dev.bossesexpeditions.data.ExpeditionSavedData;
import dev.bossesexpeditions.data.ModAttachments;
import dev.bossesexpeditions.data.PlayerExpeditionData;
import dev.bossesexpeditions.data.ReturnPoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.portal.DimensionTransition;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.function.Function;

/** Hub, téléportations et recherche de point d'arrivée. */
public final class ExpeditionWorld {
    private static final int HUB_Y = 64;
    private static final int HUB_RADIUS = 14;
    private static final int PORTAL_RADIUS = 9;

    // ------------------------------------------------------------------ niveaux

    @Nullable
    public static ServerLevel hubLevel(MinecraftServer server) {
        return server.getLevel(DimKind.OVERWORLD.key());
    }

    // ------------------------------------------------------------------ téléportations

    /** Mémorise d'où vient le joueur (sauf s'il est déjà dans une dimension d'expédition) puis l'envoie au hub. */
    public static void enterHub(ServerPlayer player) {
        if (!DimKind.isExpeditionDimension(player.level().dimension())) {
            ReturnPoint point = new ReturnPoint(player.level().dimension().location(),
                    player.getX(), player.getY(), player.getZ(), player.getYRot());
            PlayerExpeditionData data = player.getData(ModAttachments.PLAYER_DATA);
            player.setData(ModAttachments.PLAYER_DATA, data.withReturn(point));
        }
        teleportToHub(player);
    }

    public static void teleportToHub(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        ServerLevel hub = hubLevel(server);
        if (hub == null) {
            player.sendSystemMessage(Component.translatable("error.bosses_expeditions.start.no_dimension"));
            return;
        }
        ensureHub(server);
        player.teleportTo(hub, 0.5, HUB_Y, 3.5, 180.0F, 0.0F);
    }

    /** Ramène le joueur à son point d'origine, ou à son lit / au spawn du monde à défaut. */
    public static void leaveHub(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        ExpeditionManager.leave(player);

        PlayerExpeditionData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.returnPoint().isPresent()) {
            ReturnPoint p = data.returnPoint().get();
            ServerLevel target = server.getLevel(ResourceKey.create(Registries.DIMENSION, p.dimension()));
            if (target != null && !DimKind.isExpeditionDimension(target.dimension())) {
                player.teleportTo(target, p.x(), p.y(), p.z(), p.yRot(), 0.0F);
                return;
            }
        }
        DimensionTransition transition = player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
        player.changeDimension(transition);
    }

    // ------------------------------------------------------------------ hub

    /** Construit le hub une seule fois et garde ses chunks chargés (les affichages de lobby y vivent). */
    public static void ensureHub(MinecraftServer server) {
        ServerLevel hub = hubLevel(server);
        if (hub == null) {
            BossesExpeditions.LOGGER.error("Dimension du hub introuvable : le datapack du mod est-il bien chargé ?");
            return;
        }
        for (int cx = -1; cx <= 0; cx++) {
            for (int cz = -1; cz <= 0; cz++) {
                hub.setChunkForced(cx, cz, true);
                hub.getChunk(cx, cz);
            }
        }
        ExpeditionSavedData data = ExpeditionSavedData.get(hub);
        if (data.isHubBuilt()) return;

        buildHub(hub);
        data.setHubBuilt(true);
        for (Expedition e : Expedition.values()) {
            setDisplay(server, e, ExpeditionLobby.idleText(e));
        }
        BossesExpeditions.LOGGER.info("Hub des expéditions construit.");
    }

    private static BlockPos portalPos(Expedition e) {
        double angle = e.ordinal() * (2.0 * Math.PI / Expedition.values().length);
        int x = (int) Math.round(PORTAL_RADIUS * Math.sin(angle));
        int z = -(int) Math.round(PORTAL_RADIUS * Math.cos(angle));
        return new BlockPos(x, HUB_Y, z);
    }

    private static void buildHub(ServerLevel level) {
        BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState plain = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        BlockState rim = Blocks.OBSIDIAN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -HUB_RADIUS; dx <= HUB_RADIUS; dx++) {
            for (int dz = -HUB_RADIUS; dz <= HUB_RADIUS; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > HUB_RADIUS * HUB_RADIUS) continue;
                BlockState floor = d2 >= (HUB_RADIUS - 1) * (HUB_RADIUS - 1) ? rim : (((dx + dz) & 1) == 0 ? bricks : plain);
                level.setBlock(new BlockPos(dx, HUB_Y - 1, dz), floor, 3);
                for (int y = HUB_Y; y < HUB_Y + 6; y++) {
                    level.setBlock(new BlockPos(dx, y, dz), air, 2);
                }
            }
        }

        level.setBlock(new BlockPos(0, HUB_Y, 0), ModBlocks.RETURN_ANCHOR.get().defaultBlockState(), 3);

        for (Expedition e : Expedition.values()) {
            BlockPos p = portalPos(e);
            BlockState portal = ModBlocks.EXPEDITION_PORTAL.get().defaultBlockState().setValue(ExpeditionPortalBlock.EXPEDITION, e);
            level.setBlock(p.below(), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(p, portal, 3);
            level.setBlock(p.above(), portal, 3);
            level.setBlock(p.above(2), Blocks.OBSIDIAN.defaultBlockState(), 3);
        }
    }

    // ------------------------------------------------------------------ affichages de lobby (TextDisplay)

    /** Met à jour (ou crée) le texte flottant au-dessus du portail de l'expédition. */
    public static void setDisplay(MinecraftServer server, Expedition e, Component text) {
        ServerLevel hub = hubLevel(server);
        if (hub == null) return;
        ExpeditionSavedData data = ExpeditionSavedData.get(hub);
        String json = Component.Serializer.toJson(text, hub.registryAccess());

        UUID id = data.getDisplay(e);
        Entity existing = id == null ? null : hub.getEntity(id);
        if (existing != null) {
            CompoundTag tag = new CompoundTag();
            existing.saveWithoutId(tag);
            tag.putString("text", json);
            existing.load(tag);
            return;
        }

        BlockPos p = portalPos(e);
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "minecraft:text_display");
        tag.putString("text", json);
        tag.putString("billboard", "center");
        tag.putString("alignment", "center");
        tag.putInt("line_width", 240);
        tag.putInt("background", 0x66000000);
        ListTag pos = new ListTag();
        pos.add(DoubleTag.valueOf(p.getX() + 0.5));
        pos.add(DoubleTag.valueOf(p.getY() + 3.6));
        pos.add(DoubleTag.valueOf(p.getZ() + 0.5));
        tag.put("Pos", pos);

        Entity created = EntityType.loadEntityRecursive(tag, hub, Function.identity());
        if (created != null && hub.addFreshEntity(created)) {
            data.setDisplay(e, created.getUUID());
        }
    }

    // ------------------------------------------------------------------ point d'arrivée

    public static SpawnPoint resolveSpawn(ServerLevel level, Expedition e, BoundingBox box) {
        SpawnOffset offset = SpawnOffset.parse(ExpeditionConfig.CONFIG.spawnOffsets.get(e).get());
        if (offset != null) {
            return new SpawnPoint(box.minX() + offset.dx(), box.minY() + offset.dy(),
                    box.minZ() + offset.dz(), offset.yaw());
        }
        return autoSpawn(level, box);
    }

    /** Cherche un sol sûr (2 blocs d'air, pas d'eau) le plus près du milieu du bord nord de la boîte, face au centre. */
    private static SpawnPoint autoSpawn(ServerLevel level, BoundingBox box) {
        int cx = (box.minX() + box.maxX()) / 2;
        int cz = (box.minZ() + box.maxZ()) / 2;
        int prefZ = box.minZ() + 2;

        List<int[]> candidates = new ArrayList<>();
        for (int x = box.minX() + 1; x < box.maxX(); x += 2) {
            for (int z = box.minZ() + 1; z < box.maxZ(); z += 2) {
                candidates.add(new int[]{x, z});
            }
        }
        candidates.sort(Comparator.comparingInt(c -> (c[0] - cx) * (c[0] - cx) + (c[1] - prefZ) * (c[1] - prefZ)));

        for (int[] c : candidates) {
            OptionalInt y = findStandingY(level, c[0], c[1], box);
            if (y.isPresent()) {
                return new SpawnPoint(c[0] + 0.5, y.getAsInt(), c[1] + 0.5, yawToward(c[0], c[1], cx, cz));
            }
        }
        BossesExpeditions.LOGGER.warn("Aucun sol sûr trouvé dans {} : point d'arrivée de secours au-dessus de la structure.", box);
        return new SpawnPoint(cx + 0.5, box.maxY() + 2, cz + 0.5, 0.0F);
    }

    private static OptionalInt findStandingY(ServerLevel level, int x, int z, BoundingBox box) {
        int top = Math.min(box.maxY(), level.getMaxBuildHeight() - 3);
        int bottom = Math.max(box.minY(), level.getMinBuildHeight() + 1);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = top; y > bottom; y--) {
            p.set(x, y - 1, z);
            BlockState below = level.getBlockState(p);
            if (!below.isFaceSturdy(level, p, Direction.UP)) continue;
            p.set(x, y, z);
            BlockState feet = level.getBlockState(p);
            if (!feet.getCollisionShape(level, p).isEmpty() || !feet.getFluidState().isEmpty()) continue;
            p.set(x, y + 1, z);
            BlockState head = level.getBlockState(p);
            if (!head.getCollisionShape(level, p).isEmpty() || !head.getFluidState().isEmpty()) continue;
            return OptionalInt.of(y);
        }
        return OptionalInt.empty();
    }

    private static float yawToward(double fromX, double fromZ, double toX, double toZ) {
        return (float) (Mth.atan2(-(toX - fromX), toZ - fromZ) * (180.0 / Math.PI));
    }

    /** Pose l'ancre d'expédition à deux blocs du point d'arrivée, sur un emplacement libre. */
    public static void placeAnchor(ServerLevel level, SpawnPoint spawn) {
        BlockPos base = BlockPos.containing(spawn.x(), spawn.y(), spawn.z());
        Block anchor = ModBlocks.EXPEDITION_ANCHOR.get();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos p = base.relative(d, 2);
            if (level.getBlockState(p).isAir()) {
                level.setBlock(p, anchor.defaultBlockState(), 3);
                return;
            }
        }
        level.setBlock(base.relative(Direction.WEST), anchor.defaultBlockState(), 3);
    }

    public static ChunkPos chunkOf(BlockPos pos) {
        return new ChunkPos(pos);
    }

    private ExpeditionWorld() {}
}

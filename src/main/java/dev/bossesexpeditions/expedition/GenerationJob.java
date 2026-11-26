package dev.bossesexpeditions.expedition;

import dev.bossesexpeditions.BossesExpeditions;
import dev.bossesexpeditions.ModBlocks;
import dev.bossesexpeditions.config.ExpeditionConfig;
import dev.bossesexpeditions.data.ExpeditionSavedData;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Génère une structure de Bosses'Rise par petits lots de chunks (un lot par tick), puis pose la barrière mortelle
 * et l'ancre d'expédition, et calcule le point d'arrivée.
 */
public final class GenerationJob {
    private enum Stage { STRUCTURE, BOUNDARY, FINALIZE, DONE, FAILED }

    private static final int BOUNDARY_BLOCKS_PER_TICK = 4000;

    private final ServerLevel level;
    private final Expedition expedition;
    private final StructureStart start;
    private final BoundingBox box;
    private final List<ChunkPos> chunks = new ArrayList<>();

    private Stage stage = Stage.STRUCTURE;
    private int chunkIndex = 0;
    private LongArrayList boundary = new LongArrayList();
    private int boundaryIndex = 0;
    private boolean released = false;
    @Nullable
    private SpawnPoint spawn;

    private GenerationJob(ServerLevel level, Expedition expedition, StructureStart start) {
        this.level = level;
        this.expedition = expedition;
        this.start = start;
        this.box = start.getBoundingBox();

        ChunkPos min = new ChunkPos(SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ()));
        ChunkPos max = new ChunkPos(SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ()));
        ChunkPos.rangeClosed(min, max).forEach(chunks::add);
        for (ChunkPos cp : chunks) {
            level.setChunkForced(cp.x, cp.z, true);
        }
    }

    public static GenerationJob create(MinecraftServer server, Expedition expedition) throws ExpeditionException {
        ServerLevel level = server.getLevel(expedition.getDimension().key());
        if (level == null) throw new ExpeditionException("error.bosses_expeditions.start.no_dimension");

        Registry<Structure> registry = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure structure = registry.get(expedition.getStructureLocation());
        if (structure == null) throw new ExpeditionException("error.bosses_expeditions.start.no_structure");

        ExpeditionSavedData data = ExpeditionSavedData.get(level);
        int n = data.getCounter();
        data.incrementCounter();
        int distance = ExpeditionConfig.CONFIG.structureDistanceChunks.get();
        ChunkPos origin = new ChunkPos((n % 16 + 1) * distance, (n / 16 + 1) * distance);

        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = structure.generate(server.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(),
                origin, 0, level, biome -> true);
        if (!start.isValid()) throw new ExpeditionException("error.bosses_expeditions.structure_generation_failed");

        return new GenerationJob(level, expedition, start);
    }

    // ------------------------------------------------------------------ état

    public boolean isDone() {
        return stage == Stage.DONE;
    }

    public boolean isFailed() {
        return stage == Stage.FAILED;
    }

    public ServerLevel level() {
        return level;
    }

    @Nullable
    public SpawnPoint spawn() {
        return spawn;
    }

    public float progress() {
        return switch (stage) {
            case STRUCTURE -> 0.6F * chunkIndex / Math.max(1, chunks.size());
            case BOUNDARY -> 0.6F + 0.35F * boundaryIndex / Math.max(1, boundary.size());
            case FINALIZE -> 0.97F;
            case DONE -> 1.0F;
            case FAILED -> 0.0F;
        };
    }

    // ------------------------------------------------------------------ exécution

    public void tick() {
        try {
            switch (stage) {
                case STRUCTURE -> tickStructure();
                case BOUNDARY -> tickBoundary();
                case FINALIZE -> {
                    spawn = ExpeditionWorld.resolveSpawn(level, expedition, box);
                    ExpeditionWorld.placeAnchor(level, spawn);
                    stage = Stage.DONE;
                }
                default -> { }
            }
        } catch (Exception ex) {
            BossesExpeditions.LOGGER.error("Échec de la génération de l'expédition {}", expedition.getId(), ex);
            stage = Stage.FAILED;
        }
    }

    private void tickStructure() {
        int batch = ExpeditionConfig.CONFIG.generationBatchSize.get();
        while (batch-- > 0 && chunkIndex < chunks.size()) {
            ChunkPos cp = chunks.get(chunkIndex++);
            level.getChunk(cp.x, cp.z); // force la génération du chunk plat avant d'y poser la structure
            BoundingBox chunkBox = new BoundingBox(cp.getMinBlockX(), level.getMinBuildHeight(), cp.getMinBlockZ(),
                    cp.getMaxBlockX(), level.getMaxBuildHeight(), cp.getMaxBlockZ());
            start.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(),
                    level.getRandom(), chunkBox, cp);
        }
        if (chunkIndex >= chunks.size()) {
            buildBoundaryList();
            stage = Stage.BOUNDARY;
        }
    }

    /** Coque d'un bloc d'épaisseur autour de la structure : 4 murs + plafond. */
    private void buildBoundaryList() {
        int m = ExpeditionConfig.CONFIG.boundaryMargin.get();
        int x0 = box.minX() - m, x1 = box.maxX() + m;
        int z0 = box.minZ() - m, z1 = box.maxZ() + m;
        int y0 = Math.max(level.getMinBuildHeight(), box.minY() - 2);
        int y1 = Math.min(level.getMaxBuildHeight() - 1, box.maxY() + m);

        LongArrayList list = new LongArrayList();
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                list.add(BlockPos.asLong(x0, y, z));
                list.add(BlockPos.asLong(x1, y, z));
            }
            for (int x = x0 + 1; x < x1; x++) {
                list.add(BlockPos.asLong(x, y, z0));
                list.add(BlockPos.asLong(x, y, z1));
            }
        }
        for (int x = x0 + 1; x < x1; x++) {
            for (int z = z0 + 1; z < z1; z++) {
                list.add(BlockPos.asLong(x, y1, z));
            }
        }
        this.boundary = list;
    }

    private void tickBoundary() {
        BlockState wall = ModBlocks.VOID_DEATH.get().defaultBlockState();
        int end = Math.min(boundary.size(), boundaryIndex + BOUNDARY_BLOCKS_PER_TICK);
        for (; boundaryIndex < end; boundaryIndex++) {
            BlockPos pos = BlockPos.of(boundary.getLong(boundaryIndex));
            BlockState existing = level.getBlockState(pos);
            if (existing.isAir() || !existing.getFluidState().isEmpty()) {
                level.setBlock(pos, wall, 18); // 2 | 16 : clients + pas de mise à jour des voisins
            }
        }
        if (boundaryIndex >= boundary.size()) {
            stage = Stage.FINALIZE;
        }
    }

    /** Relâche les chunks forcés. À appeler quand les joueurs sont partis (ou en cas d'abandon). */
    public void release() {
        if (released) return;
        released = true;
        for (ChunkPos cp : chunks) {
            level.setChunkForced(cp.x, cp.z, false);
        }
    }
}

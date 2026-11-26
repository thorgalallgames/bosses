package dev.bossesexpeditions.data;

import dev.bossesexpeditions.expedition.Expedition;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Données persistantes d'une dimension d'expédition : compteur d'emplacements, hub construit, affichages. */
public class ExpeditionSavedData extends SavedData {
    private static final String NAME = "bosses_expeditions_data";

    private int counter;
    private boolean hubBuilt;
    private final Map<String, UUID> displays = new HashMap<>();

    public static ExpeditionSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ExpeditionSavedData::new, ExpeditionSavedData::load), NAME);
    }

    public static ExpeditionSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        ExpeditionSavedData d = new ExpeditionSavedData();
        d.counter = tag.getInt("counter");
        d.hubBuilt = tag.getBoolean("hubBuilt");
        CompoundTag disp = tag.getCompound("displays");
        for (String key : disp.getAllKeys()) {
            try {
                d.displays.put(key, UUID.fromString(disp.getString(key)));
            } catch (IllegalArgumentException ignored) {
                // UUID corrompu : l'affichage sera recréé
            }
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("counter", counter);
        tag.putBoolean("hubBuilt", hubBuilt);
        CompoundTag disp = new CompoundTag();
        displays.forEach((k, v) -> disp.putString(k, v.toString()));
        tag.put("displays", disp);
        return tag;
    }

    public int getCounter() {
        return counter;
    }

    public void incrementCounter() {
        counter++;
        setDirty();
    }

    public boolean isHubBuilt() {
        return hubBuilt;
    }

    public void setHubBuilt(boolean built) {
        this.hubBuilt = built;
        setDirty();
    }

    @Nullable
    public UUID getDisplay(Expedition e) {
        return displays.get(e.getId());
    }

    public void setDisplay(Expedition e, UUID id) {
        displays.put(e.getId(), id);
        setDirty();
    }
}

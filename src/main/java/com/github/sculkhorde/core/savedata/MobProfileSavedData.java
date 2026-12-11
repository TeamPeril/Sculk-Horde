package com.github.sculkhorde.core.savedata;

import com.github.sculkhorde.core.ModConfig;
import com.github.sculkhorde.core.SculkHorde;
import com.github.sculkhorde.systems.debugger_system.DebuggerSystem;
import com.github.sculkhorde.util.TickUnits;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.function.Supplier;

public class MobProfileSavedData extends SavedData {
    private static final String DATA_ID = SculkHorde.MOD_ID + "_mob_profiles";
    private final ArrayList<MobProfileEntry> mobProfileEntries = new ArrayList<>();

    public static MobProfileSavedData getSaveData() {
        MobProfileSavedData data = ServerLifecycleHooks.getCurrentServer().overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(MobProfileSavedData::new, MobProfileSavedData::load), DATA_ID);
        data.setDirty();
        return data;
    }

    public ArrayList<MobProfileEntry> getMobProfileEntries() {
        return mobProfileEntries;
    }

    public static MobProfileSavedData load(CompoundTag nbt, HolderLookup.Provider registries) {
        MobProfileSavedData data = new MobProfileSavedData();
        ListTag entries = nbt.getList("mob_profile_entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            data.mobProfileEntries.add(MobProfileEntry.load(entries.getCompound(i)));
        }
        return data;
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        for (MobProfileEntry entry : mobProfileEntries) entries.add(entry.save());
        nbt.put("mob_profile_entries", entries);
        return nbt;
    }

    public static class MobProfileEntry {
        public final EntityType<?> entityType;
        public int relationshipToTheHorde;
        public int sculkHordeKills = 0;
        public long timeOfLastHit = 0;
        public int difficultyOfNextHit = 1;
        protected long timeofLastGhastDeployment = 0;
        public static final int MAX_RELATIONSHIP_VALUE = 1000;
        public static final int MIN_RELATIONSHIP_VALUE = -1000;

        public MobProfileEntry(Mob mob) { this(mob.getType()); }
        public MobProfileEntry(EntityType<?> entityTypeIn) { this.entityType = entityTypeIn; }
        public boolean isValid() {
            return !entityType.equals(EntityType.PIG) && BuiltInRegistries.ENTITY_TYPE.containsKey(BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
        }
        public EntityType<?> getEntityType() { return entityType; }
        public void setSculkHordeKills(int amount) { sculkHordeKills = amount; }
        public void incrementSculkHordeKills() { sculkHordeKills += 1; }
        public int getSculkHordeKills() { return sculkHordeKills; }
        public boolean isHighPriorityTarget() { return getSculkHordeKills() >= 100; }
        public boolean isMediumPriorityTarget() { return !isHighPriorityTarget() && getSculkHordeKills() >= 50; }
        public boolean isLowPriorityTarget() { return getSculkHordeKills() < 50; }
        public void setTimeOfLastHit(long value) { timeOfLastHit = value; }
        public long getTimeOfLastHit() { return timeOfLastHit; }
        public boolean isHitCooldownOver() {
            return ServerLifecycleHooks.getCurrentServer().overworld().getGameTime() - getTimeOfLastHit() > TickUnits.convertMinutesToTicks(ModConfig.SERVER.sculk_node_spawn_cooldown_minutes.get() * 2);
        }
        public long getTimeofLastGhastDeployment() { return timeofLastGhastDeployment; }
        public void setTimeofLastGhastDeployment(long value) { timeofLastGhastDeployment = value; }
        public int getRelationshipToTheHorde() { return relationshipToTheHorde; }
        public void setRelationshipToTheHorde(int value) {
            relationshipToTheHorde = value < 0 ? Math.max(MIN_RELATIONSHIP_VALUE, value) : Math.min(MAX_RELATIONSHIP_VALUE, value);
        }
        public void increaseOrDecreaseRelationshipToHorde(int value) { setRelationshipToTheHorde(getRelationshipToTheHorde() + value); }
        public int getDifficultyOfNextHit() { return difficultyOfNextHit; }
        public void increaseDifficultyOfNextHit() { difficultyOfNextHit = Math.min(254, difficultyOfNextHit + 1); }
        public void decreaseDifficultyOfNextHit() { difficultyOfNextHit = Math.max(1, difficultyOfNextHit - 1); }

        public CompoundTag save() {
            CompoundTag nbt = new CompoundTag();
            nbt.putString("entityType", BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString());
            nbt.putInt("relationshipToTheHorde", relationshipToTheHorde);
            nbt.putInt("sculkHordeKills", sculkHordeKills);
            nbt.putLong("timeofLastGhastDeployment", timeofLastGhastDeployment);
            nbt.putLong("timeOfLastHit", timeOfLastHit);
            nbt.putInt("difficultyOfNextHit", difficultyOfNextHit);
            return nbt;
        }

        public static MobProfileEntry load(CompoundTag nbt) {
            ResourceLocation id = ResourceLocation.tryParse(nbt.getString("entityType"));
            EntityType<?> type = id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type == null) {
                DebuggerSystem.eventDebuggerModule.logError("Failed to load MobProfileEntry. EntityType was null for id: " + id);
                type = EntityType.PIG;
            }
            MobProfileEntry entry = new MobProfileEntry(type);
            if (nbt.contains("relationshipToTheHorde")) entry.setRelationshipToTheHorde(nbt.getInt("relationshipToTheHorde"));
            if (nbt.contains("sculkHordeKills")) entry.setSculkHordeKills(nbt.getInt("sculkHordeKills"));
            if (nbt.contains("timeofLastGhastDeployment")) entry.setTimeofLastGhastDeployment(nbt.getLong("timeofLastGhastDeployment"));
            if (nbt.contains("timeOfLastHit")) entry.setTimeOfLastHit(nbt.getLong("timeOfLastHit"));
            if (nbt.contains("difficultyOfNextHit")) entry.difficultyOfNextHit = nbt.getInt("difficultyOfNextHit");
            return entry;
        }

        @Override
        public String toString() {
            return "MobProfileEntry{" + "EntityType=" + entityType + ", relationshipToTheHorde=" + relationshipToTheHorde
                    + ", timeOfLastHit=" + timeOfLastHit + ", difficultyOfNextHit=" + difficultyOfNextHit
                    + ", timeofLastGhastDeployment=" + timeofLastGhastDeployment + ", sculkHordeKills=" + sculkHordeKills + '}';
        }
    }
}
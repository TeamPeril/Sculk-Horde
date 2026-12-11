package com.github.sculkhorde.core.savedata;

import com.github.sculkhorde.core.ModConfig;
import com.github.sculkhorde.core.SculkHorde;
import com.github.sculkhorde.util.TickUnits;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public class PlayerProfileSavedData extends SavedData {
    private static final String DATA_ID = SculkHorde.MOD_ID + "_player_profiles";
    private final ArrayList<PlayerProfileEntry> playerProfileEntries = new ArrayList<>();

    public static PlayerProfileSavedData getSaveData() {
        PlayerProfileSavedData data = ServerLifecycleHooks.getCurrentServer().overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(PlayerProfileSavedData::new, PlayerProfileSavedData::load), DATA_ID);
        data.setDirty();
        return data;
    }


    public ArrayList<PlayerProfileEntry> getPlayerProfileEntries() {
        return playerProfileEntries;
    }

    public static PlayerProfileSavedData load(CompoundTag nbt, HolderLookup.Provider registries) {
        PlayerProfileSavedData data = new PlayerProfileSavedData();
        ListTag entries = nbt.getList("player_profile_entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            data.playerProfileEntries.add(PlayerProfileEntry.load(entries.getCompound(i)));
        }
        return data;
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        for (PlayerProfileEntry entry : playerProfileEntries) {
            entries.add(entry.save());
        }
        nbt.put("player_profile_entries", entries);
        return nbt;
    }

    public static class PlayerProfileEntry {
        private final UUID playerUUID;
        private int relationshipToTheHorde;

        private boolean isVessel = false;
        private boolean isActiveVessel = false;
        private int nodesDestroyed = 0;
        private long timeOfLastHit = 0;

        private int difficultyOfNextHit = 1;

        protected long timeUntilNextAmbientSound = 0;
        protected long timeOfLastAmbientSound = 0;

        private static final int MAX_RELATIONSHIP_VALUE = 1000;
        private static final int MIN_RELATIONSHIP_VALUE = -1000;

        protected long timeofLastGhastDeployment = 0;

        public PlayerProfileEntry(Player playerIn) {
            this.playerUUID = playerIn.getUUID();
        }

        public PlayerProfileEntry(UUID uuid) {
            this.playerUUID = uuid;
        }

        public PlayerProfileEntry(UUID playerIn, int relationshipToTheHordeIn, boolean isVesselIn, boolean isActiveVesselIn, int nodesDestroyed, long timeOfLastHit, int difficultyOfNextHit, long timeOfLastAmbientSound, long timeUntilNextAmbientSound) {
            this.playerUUID = playerIn;
            this.relationshipToTheHorde = relationshipToTheHordeIn;
            this.isVessel = isVesselIn;
            this.isActiveVessel = isActiveVesselIn;
            this.nodesDestroyed = nodesDestroyed;
            this.timeOfLastHit = timeOfLastHit;
            this.difficultyOfNextHit = difficultyOfNextHit;
            this.timeOfLastAmbientSound = timeOfLastAmbientSound;
            this.timeUntilNextAmbientSound = timeUntilNextAmbientSound;
        }

        public Optional<Player> getPlayer() {
            return Optional.ofNullable(ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayer(playerUUID));
        }

        public UUID getPlayerUUID() {
            return playerUUID;
        }

        public boolean isPlayerOnline() {
            return ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayer(playerUUID) != null;
        }

        public void setTimeOfLastHit(long value) {
            timeOfLastHit = value;
        }

        public long getTimeOfLastHit() {
            return timeOfLastHit;
        }

        public boolean isHitCooldownOver() {
            return TickUnits.hasTicksPassed(getTimeOfLastHit(), ServerLifecycleHooks.getCurrentServer().overworld(), TickUnits.convertMinutesToTicks(ModConfig.SERVER.sculk_node_spawn_cooldown_minutes.get() * 2));
        }

        public int getRelationshipToTheHorde() {
            return relationshipToTheHorde;
        }

        public void setRelationshipToTheHorde(int value) {
            if (value < 0) {
                relationshipToTheHorde = Math.max(MIN_RELATIONSHIP_VALUE, value);
            } else {
                relationshipToTheHorde = Math.min(MAX_RELATIONSHIP_VALUE, value);
            }
        }

        public void increaseOrDecreaseRelationshipToHorde(int value) {
            setRelationshipToTheHorde(getRelationshipToTheHorde() + value);
        }

        public void setVessel(boolean value) {
            isVessel = value;
        }

        public boolean isVessel() {
            return isVessel;
        }

        public void setActiveVessel(boolean value) {
            isActiveVessel = value;
        }

        public boolean isActiveVessel() {
            return isVessel && isActiveVessel;
        }

        public int getNodesDestroyed() {
            return nodesDestroyed;
        }

        public void setNodesDestroyed(int value) {
            nodesDestroyed = value;
        }

        public void incrementNodesDestroyed() {
            setNodesDestroyed(getNodesDestroyed() + 1);
        }

        public int getDifficultyOfNextHit() {
            return difficultyOfNextHit;
        }

        public void increaseDifficultyOfNextHit() {
            difficultyOfNextHit = Math.min(254, difficultyOfNextHit + 1);
        }

        public void decreaseDifficultyOfNextHit() {
            difficultyOfNextHit = Math.max(1, difficultyOfNextHit - 1);
        }

        public long getTimeOfLastAmbientSound() {
            return timeOfLastAmbientSound;
        }

        public void setTimeOfLastAmbientSound(long time) {
            timeOfLastAmbientSound = time;
        }

        public long getTimeUntilNextAmbientSound() {
            return timeUntilNextAmbientSound;
        }

        public void setTimeUntilNextAmbientSound(long time) {
            timeUntilNextAmbientSound = time;
        }

        public long getTimeofLastGhastDeployment() {
            return timeofLastGhastDeployment;
        }

        public void setTimeofLastGhastDeployment(long value) {
            timeofLastGhastDeployment = value;
        }

        public CompoundTag save() {
            CompoundTag nbt = new CompoundTag();
            nbt.putUUID("playerUUID", playerUUID);
            nbt.putInt("relationshipToTheHorde", relationshipToTheHorde);
            nbt.putBoolean("isVessel", isVessel);
            nbt.putBoolean("isActiveVessel", isActiveVessel);
            nbt.putInt("nodesDestroyed", nodesDestroyed);
            nbt.putLong("timeOfLastHit", timeOfLastHit);
            nbt.putInt("difficultyOfNextHit", difficultyOfNextHit);
            nbt.putLong("timeOfLastAmbientSound", timeOfLastAmbientSound);
            nbt.putLong("timeUntilNextAmbientSound", timeUntilNextAmbientSound);
            nbt.putLong("timeofLastGhastDeployment", timeofLastGhastDeployment);
            return nbt;
        }

        public static PlayerProfileEntry load(CompoundTag nbt) {
            PlayerProfileEntry profile = new PlayerProfileEntry(
                    nbt.getUUID("playerUUID"),
                    nbt.getInt("relationshipToTheHorde"),
                    nbt.getBoolean("isVessel"),
                    nbt.getBoolean("isActiveVessel"),
                    nbt.getInt("nodesDestroyed"),
                    nbt.getLong("timeOfLastHit"),
                    nbt.getInt("difficultyOfNextHit"),
                    nbt.getLong("timeOfLastAmbientSound"),
                    nbt.getLong("timeUntilNextAmbientSound")
            );

            if (nbt.contains("timeofLastGhastDeployment")) {
                profile.setTimeofLastGhastDeployment(nbt.getLong("timeofLastGhastDeployment"));
            }

            return profile;
        }

        @Override
        public String toString() {
            return "PlayerProfileEntry{" +
                    "playerUUID=" + playerUUID +
                    ", relationshipToTheHorde=" + relationshipToTheHorde +
                    ", isVessel=" + isVessel +
                    ", isActiveVessel=" + isActiveVessel +
                    ", nodesDestroyed=" + nodesDestroyed +
                    ", timeOfLastHit=" + timeOfLastHit +
                    ", difficultyOfNextHit=" + difficultyOfNextHit +
                    ", timeofLastGhastDeployment=" + timeofLastGhastDeployment +
                    ", timeOfLastAmbientSound=" + timeOfLastAmbientSound +
                    ", timeUntilNextAmbientSound=" + timeUntilNextAmbientSound +
                    '}';
        }
    }
}

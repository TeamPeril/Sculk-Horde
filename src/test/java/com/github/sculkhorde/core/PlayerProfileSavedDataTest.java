package com.github.sculkhorde.core;

import com.github.sculkhorde.core.savedata.ModSavedData;
import com.github.sculkhorde.core.savedata.PlayerProfileSavedData;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;
import net.neoforged.fml.loading.LoadingModList;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerProfileSavedDataTest {
    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        Bootstrap.bootStrap();

        UUID uuid = UUID.fromString("12345678-1234-1234-1234-1234567890ab");
        PlayerProfileSavedData.PlayerProfileEntry original = new PlayerProfileSavedData.PlayerProfileEntry(
                uuid,
                -345,
                true,
                true,
                12,
                456L,
                7,
                9876L,
                5432L
        );
        original.setTimeofLastGhastDeployment(789L);

        CompoundTag entry = original.save();
        PlayerProfileSavedData.PlayerProfileEntry loaded = PlayerProfileSavedData.PlayerProfileEntry.load(entry);
        check(entry.equals(loaded.save()), "profile fields roundtrip");
        check(loaded.getPlayerUUID().equals(uuid), "playerUUID roundtrip");
        check(loaded.getRelationshipToTheHorde() == -345, "relationshipToTheHorde roundtrip");
        check(loaded.isVessel(), "isVessel roundtrip");
        check(loaded.isActiveVessel(), "isActiveVessel roundtrip");
        check(loaded.getNodesDestroyed() == 12, "nodesDestroyed roundtrip");
        check(loaded.getTimeOfLastHit() == 456L, "timeOfLastHit roundtrip");
        check(loaded.getDifficultyOfNextHit() == 7, "difficultyOfNextHit roundtrip");
        check(loaded.getTimeOfLastAmbientSound() == 9876L, "timeOfLastAmbientSound roundtrip");
        check(loaded.getTimeUntilNextAmbientSound() == 5432L, "timeUntilNextAmbientSound roundtrip");
        check(loaded.getTimeofLastGhastDeployment() == 789L, "timeofLastGhastDeployment roundtrip");

        ListTag list = new ListTag();
        list.add(entry.copy());
        CompoundTag listLegacy = new CompoundTag();
        listLegacy.put("player_profile_entries", list);
        CompoundTag numberedLegacy = new CompoundTag();
        numberedLegacy.put("player_profile_entry0", entry.copy());
        numberedLegacy.put("player_profile_entry1", entry.copy());
        verifyMigration(listLegacy, 1, entry);
        verifyMigration(numberedLegacy, 2, entry);

        PlayerProfileSavedData empty = PlayerProfileSavedData.load(new PlayerProfileSavedData().save(new CompoundTag(), null), null);
        empty.migrateIfNeeded(() -> { throw new AssertionError("existing empty data must take precedence"); });
        check(empty.getPlayerProfileEntries().isEmpty(), "empty save roundtrip");

        PlayerProfileSavedData existing = new PlayerProfileSavedData();
        existing.getPlayerProfileEntries().add(original);
        existing = PlayerProfileSavedData.load(existing.save(new CompoundTag(), null), null);
        existing.migrateIfNeeded(() -> { throw new AssertionError("existing data must take precedence"); });
        check(existing.getPlayerProfileEntries().size() == 1, "existing profile retained");
        check(entry.equals(existing.getPlayerProfileEntries().get(0).save()), "existing profile unchanged");

        listLegacy.put("player_profile_entry0", entry.copy());
        check(ModSavedData.readLegacyPlayerProfiles(listLegacy).size() == 1, "legacy list takes precedence");
        check(ModSavedData.readLegacyPlayerProfiles(new CompoundTag()) == null, "absent legacy data");

        ListTag readBeforeSave = ModSavedData.readLegacyPlayerProfiles(numberedLegacy);
        CompoundTag savedBeforeMigration = new CompoundTag();
        ModSavedData.writeLegacyPlayerProfiles(savedBeforeMigration, readBeforeSave);
        check(savedBeforeMigration.getList("player_profile_entries", Tag.TAG_COMPOUND).size() == 2, "save before migration preserves legacy entries");
        verifyMigration(savedBeforeMigration, 2, entry);

        PlayerProfileSavedData reentrant = new PlayerProfileSavedData();
        reentrant.migrateIfNeeded(() -> {
            reentrant.migrateIfNeeded(() -> { throw new AssertionError("recursive migration"); });
            return ModSavedData.readLegacyPlayerProfiles(listLegacy);
        });
        check(reentrant.getPlayerProfileEntries().size() == 1, "reentrant migration completes once");

        PlayerProfileSavedData retry = new PlayerProfileSavedData();
        try {
            retry.migrateIfNeeded(() -> { throw new IllegalStateException("expected failure"); });
            throw new AssertionError("migration failure was swallowed");
        } catch (IllegalStateException expected) {
            retry.migrateIfNeeded(() -> ModSavedData.readLegacyPlayerProfiles(listLegacy));
        }
        check(retry.getPlayerProfileEntries().size() == 1, "migration retries after failure");

        System.out.println("PlayerProfileSavedData tests passed");
    }

    private static void verifyMigration(CompoundTag legacy, int count, CompoundTag entry) {
        PlayerProfileSavedData data = new PlayerProfileSavedData();
        data.migrateIfNeeded(() -> ModSavedData.readLegacyPlayerProfiles(legacy));
        data.migrateIfNeeded(() -> { throw new AssertionError("migration must run once"); });
        check(data.getPlayerProfileEntries().size() == count, "legacy count");
        check(data.getPlayerProfileEntries().get(0).save().equals(entry), "legacy profile fields");
        CompoundTag saved = data.save(new CompoundTag(), null);
        check(saved.getList("player_profile_entries", Tag.TAG_COMPOUND).size() == count, "migrated save");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

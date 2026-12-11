package com.github.sculkhorde.core;

import com.github.sculkhorde.core.savedata.MobProfileSavedData;
import com.github.sculkhorde.core.savedata.ModSavedData;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.loading.LoadingModList;

import java.util.List;
import java.util.Map;

public class MobProfileSavedDataTest {
    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        Bootstrap.bootStrap();

        MobProfileSavedData.MobProfileEntry original = new MobProfileSavedData.MobProfileEntry(EntityType.ZOMBIE);
        original.setRelationshipToTheHorde(-345);
        original.setSculkHordeKills(123);
        original.setTimeOfLastHit(456L);
        original.setTimeofLastGhastDeployment(789L);
        original.difficultyOfNextHit = 7;
        CompoundTag entry = original.save();
        check(entry.equals(MobProfileSavedData.MobProfileEntry.load(entry).save()), "profile fields roundtrip");

        ListTag list = new ListTag();
        list.add(entry.copy());
        CompoundTag listLegacy = new CompoundTag();
        listLegacy.put("mob_profile_entries", list);
        CompoundTag numberedLegacy = new CompoundTag();
        numberedLegacy.put("mob_profile_entry0", entry.copy());
        numberedLegacy.put("mob_profile_entry1", entry.copy());
        verifyMigration(listLegacy, 1, entry);
        verifyMigration(numberedLegacy, 2, entry);

        MobProfileSavedData empty = MobProfileSavedData.load(new MobProfileSavedData().save(new CompoundTag(), null), null);
        empty.migrateIfNeeded(() -> { throw new AssertionError("existing empty data must take precedence"); });
        check(empty.getMobProfileEntries().isEmpty(), "empty save roundtrip");

        MobProfileSavedData existing = new MobProfileSavedData();
        existing.getMobProfileEntries().add(original);
        existing = MobProfileSavedData.load(existing.save(new CompoundTag(), null), null);
        existing.migrateIfNeeded(() -> { throw new AssertionError("existing data must take precedence"); });
        check(existing.getMobProfileEntries().size() == 1, "existing profile retained");
        check(entry.equals(existing.getMobProfileEntries().get(0).save()), "existing profile unchanged");

        listLegacy.put("mob_profile_entry0", entry.copy());
        check(ModSavedData.readLegacyMobProfiles(listLegacy).size() == 1, "legacy list takes precedence");
        check(ModSavedData.readLegacyMobProfiles(new CompoundTag()) == null, "absent legacy data");
        MobProfileSavedData reentrant = new MobProfileSavedData();
        reentrant.migrateIfNeeded(() -> {
            reentrant.migrateIfNeeded(() -> { throw new AssertionError("recursive migration"); });
            return ModSavedData.readLegacyMobProfiles(listLegacy);
        });
        check(reentrant.getMobProfileEntries().size() == 1, "reentrant migration completes once");
        MobProfileSavedData retry = new MobProfileSavedData();
        try {
            retry.migrateIfNeeded(() -> { throw new IllegalStateException("expected failure"); });
            throw new AssertionError("migration failure was swallowed");
        } catch (IllegalStateException expected) {
            retry.migrateIfNeeded(() -> ModSavedData.readLegacyMobProfiles(listLegacy));
        }
        check(retry.getMobProfileEntries().size() == 1, "migration retries after failure");
        System.out.println("MobProfileSavedData tests passed");
    }

    private static void verifyMigration(CompoundTag legacy, int count, CompoundTag entry) {
        MobProfileSavedData data = new MobProfileSavedData();
        data.migrateIfNeeded(() -> ModSavedData.readLegacyMobProfiles(legacy));
        data.migrateIfNeeded(() -> { throw new AssertionError("migration must run once"); });
        check(data.getMobProfileEntries().size() == count, "legacy count");
        check(data.getMobProfileEntries().get(0).save().equals(entry), "legacy profile fields");
        CompoundTag saved = data.save(new CompoundTag(), null);
        check(saved.getList("mob_profile_entries", Tag.TAG_COMPOUND).size() == count, "migrated save");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
package com.github.sculkhorde.util;

import com.github.sculkhorde.core.savedata.MobProfileSavedData;
import net.minecraft.world.entity.Mob;

import java.util.Optional;

public class MobProfileUtil {

    private static Optional<MobProfileSavedData.MobProfileEntry> getMobProfile(Mob mob)
    {
        for(MobProfileSavedData.MobProfileEntry entry: MobProfileSavedData.getSaveData().getMobProfileEntries())
        {
            if(entry.getEntityType().equals(mob.getType()))
            {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }


    public static MobProfileSavedData.MobProfileEntry getOrCreateMobProfile(Mob mob)
    {
        Optional<MobProfileSavedData.MobProfileEntry> profile =  getMobProfile(mob);

        if(profile.isPresent())
        {
            return profile.get();
        }
        else
        {
            MobProfileSavedData.MobProfileEntry newEntry = new MobProfileSavedData.MobProfileEntry(mob);
            MobProfileSavedData.getSaveData().getMobProfileEntries().add(newEntry);
            return newEntry;

        }
    }

    public static void updateGhastDeploymentTime(Mob mob)
    {
        getOrCreateMobProfile(mob).setTimeofLastGhastDeployment(mob.level().getGameTime());
    }

    public static void cleanUpInvalidMobProfiles()
    {
        MobProfileSavedData.getSaveData().getMobProfileEntries().removeIf(entry -> !entry.isValid());
    }
}

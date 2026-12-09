package com.github.sculkhorde.modding_api;

import com.github.sculkhorde.util.TeamUtil;
import net.minecraft.world.entity.LivingEntity;

public class EntityAPI {

    public static void addLivingEntityToSculkHordeTeam(LivingEntity e)
    {
        TeamUtil.joinSculkHordeTeam(e);
    }

    public static void removeLivingEntityToSculkHordeTeam(LivingEntity e)
    {
        TeamUtil.leaveSculkHordeTeam(e);
    }
}

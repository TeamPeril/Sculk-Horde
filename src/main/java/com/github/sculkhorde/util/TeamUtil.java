package com.github.sculkhorde.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;

public final class TeamUtil {
    public static final String SCULK_HORDE_TEAM_ID = "sculkhorde";

    private TeamUtil() {} // Prevent instantiation

    /**
     * Fetches the Sculk Horde team from the entity's level, creating it if it doesn't exist yet.
     */
    public static PlayerTeam getOrCreateSculkHordeTeam(Level level) {
        Scoreboard scoreboard = level.getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam(SCULK_HORDE_TEAM_ID);

        if (team == null) {
            team = scoreboard.addPlayerTeam(SCULK_HORDE_TEAM_ID);
            team.setDisplayName(Component.literal(SCULK_HORDE_TEAM_ID));
            team.setColor(ChatFormatting.AQUA);
        }
        return team;
    }

    public static void joinSculkHordeTeam(LivingEntity entity) {
        if (entity.level().isClientSide()) return;

        PlayerTeam team = getOrCreateSculkHordeTeam(entity.level());
        entity.level().getScoreboard().addPlayerToTeam(entity.getStringUUID(), team);
    }

    public static void leaveSculkHordeTeam(LivingEntity entity) {
        if (entity.level().isClientSide()) return;

        Scoreboard scoreboard = entity.level().getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam(SCULK_HORDE_TEAM_ID);
        if (team != null) {
            scoreboard.removePlayerFromTeam(entity.getStringUUID(), team);
        }
    }

    public static boolean isOnSculkHordeTeam(LivingEntity entity) {
        return entity.getTeam() != null && entity.getTeam().getName().equals(SCULK_HORDE_TEAM_ID);
    }

    public static boolean areTheseEntitiesOnSameTeam(LivingEntity entity1, LivingEntity entity2)
    {
        if(entity1.getTeam() == null || entity2.getTeam() == null) return false;
        return entity1.getTeam().equals(entity2.getTeam());
    }

    public static boolean areTheseEntitiesOnSameTeamOrAllies(LivingEntity entity1, LivingEntity entity2)
    {
        if(entity1 == null || entity2 == null) return false;
        if(entity1.getTeam() == null || entity2.getTeam() == null) return false;
        return entity1.getTeam().equals(entity2.getTeam()) || entity1.getTeam().isAlliedTo(entity2.getTeam());
    }
}

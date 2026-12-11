package com.github.sculkhorde.util;

import com.github.sculkhorde.core.SculkHorde;
import com.github.sculkhorde.systems.debugger_system.DebuggerSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerLevel;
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
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            SculkHorde.LOGGER.error("TeamUtil | getOrCreateSculkHordeTeam | ERROR: TRIED TO GET OR CREATE SCULK HORDE TEAM ON CLIENT.");
            return null;
        }

        ServerScoreboard scoreboard = serverLevel.getServer().getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam(SCULK_HORDE_TEAM_ID);

        if (team == null) {
            team = scoreboard.addPlayerTeam(SCULK_HORDE_TEAM_ID);
            team.setDisplayName(Component.literal(SCULK_HORDE_TEAM_ID));
            team.setColor(ChatFormatting.AQUA);
            team.setAllowFriendlyFire(false);
        }

        return team;
    }

    public static void joinSculkHordeTeam(LivingEntity entity) {
        if (entity.level().isClientSide()) return;

        PlayerTeam team = getOrCreateSculkHordeTeam(entity.level());
        if(isOnSculkHordeTeam(entity))
        {
            return;
        }

        entity.level().getScoreboard().addPlayerToTeam(entity.getScoreboardName(), team);

        if(entity.getTeam() == null || !entity.getTeam().equals(team))
        {
            SculkHorde.LOGGER.error(entity.getScoreboardName() + " was unable to join Sculk Horde team.");
        }
    }

    public static void leaveSculkHordeTeam(LivingEntity entity) {
        if (entity.level().isClientSide()) return;

        Scoreboard scoreboard = entity.level().getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam(SCULK_HORDE_TEAM_ID);
        if (team != null) {
            scoreboard.removePlayerFromTeam(entity.getScoreboardName(), team);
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

        PlayerTeam team1 = entity1.getTeam();
        PlayerTeam team2 = entity2.getTeam();

        if(team1 == null || team2 == null) return false;

        if(team1.equals(team2) || team1.isAlliedTo(team2))
        {
            return true;
        }
        return false;
    }
}

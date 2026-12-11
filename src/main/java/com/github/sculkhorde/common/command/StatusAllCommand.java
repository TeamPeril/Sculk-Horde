package com.github.sculkhorde.common.command;

import com.github.sculkhorde.core.savedata.ModSavedData;
import com.github.sculkhorde.core.savedata.MobProfileSavedData;
import com.github.sculkhorde.core.savedata.PlayerProfileSavedData;
import com.github.sculkhorde.core.SculkHorde;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class StatusAllCommand implements Command<CommandSourceStack> {

    public static ArgumentBuilder<CommandSourceStack, ?> register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext) {

        return Commands.literal("statusall")
                .executes(new StatusAllCommand());

    }

    @Override
    public int run(CommandContext<CommandSourceStack> context)
    {
        context.getSource().sendSuccess(()->Component.literal(
                "Horde State: " + ModSavedData.getSaveData().getHordeState().toString()
                        + "\n"
                        + "Gravemind State: " + SculkHorde.gravemind.getEvolutionState().toString()
                        + "\n"
                        + "Sculk Mass Accumulated: " + ModSavedData.getSaveData().getSculkAccumulatedMass()
                        + "\n"
                        + "Sculk Nodes Present: " + ModSavedData.getSaveData().getNodeEntries().size()
                        + "\n"
                        + "Nests Count: " + ModSavedData.getSaveData().getBeeNestEntriesAsList().size()
                        + "\n"
                        + "Mob Types Considered Hostile Count: " + ModSavedData.getSaveData().getHostileEntries().size()
                        + "\n"
                        + "Death Area Reports Count: " + ModSavedData.getSaveData().getDeathAreaEntries().size()
                        + "\n"
                        + "Areas of Interest Count: " + ModSavedData.getSaveData().getAreasOfInterestEntries().size()
                        + "\n"
                        + "No Raid Zone Entries Count: " + ModSavedData.getSaveData().getNoRaidZoneEntries().size()
                        + "\n"
                        + "Entity Chunk Load Requests: " + SculkHorde.entityChunkLoaderHelper.getEntityChunkLoadRequests().size()
                        + "\n"
                        + "BlockEntity Chunk load Requests: " + SculkHorde.blockEntityChunkLoaderHelper.getBlockChunkLoadRequests().size()
                        + "\n"
                        + "Events in Queue: " + SculkHorde.eventSystem.getEvents().size()
                        + "\n"
                        + "Performance Mode: " + SculkHorde.autoPerformanceSystem.getPerformanceMode().toString()
                        + "\n"
                        + "Performance Mode Cursor Threshold?: " + SculkHorde.autoPerformanceSystem.getInfectorCursorPopulationThreshold()
                        + "\n"
                        + "Performance Mode Cursors to Tick Per Tick: " + SculkHorde.autoPerformanceSystem.getCursorsToTickPerTick()
                        + "\n"
                        + "Performance Mode Delay Between Cursor Ticks: " + SculkHorde.autoPerformanceSystem.getDelayBetweenCursorTicks()
                        + "\n"
                        + "Performance Mode Max Nodes Active: " + SculkHorde.autoPerformanceSystem.getMaxNodesActive()
                        + "\n"
                        + "Cursors being Ticked: " + SculkHorde.cursorSystem.getSizeOfCursorList() + " / " + SculkHorde.autoPerformanceSystem.getMaxInfectorCursorPopulation()
                        + "\n"
                        + "Virtual Cursors being Ticked: " + SculkHorde.cursorSystem.getSizeOfVirtualCursorList() + " / " + SculkHorde.autoPerformanceSystem.getMaxInfectorCursorPopulation()
                        + "\n"
                        + "Sculk Unit Population: " + SculkHorde.populationHandler.getPopulationSize() + " / " + SculkHorde.populationHandler.getMaxPopulation()
                        + "\n"
                        + "Scouting Phantom Population: " + SculkHorde.populationHandler.getScoutingPhantomsPopulation() + " / " + SculkHorde.populationHandler.getMaxScoutingPhantomsPopulation()
                        + "\n"
                        + "Player Profiles: " + PlayerProfileSavedData.getSaveData().getPlayerProfileEntries().size()
                        + "\n"
                        + "Mob Profiles: " + MobProfileSavedData.getSaveData().getMobProfileEntries().size()
                ), false);
        return 0;
    }

}

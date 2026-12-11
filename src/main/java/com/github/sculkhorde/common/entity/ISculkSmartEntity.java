package com.github.sculkhorde.common.entity;

import com.github.sculkhorde.common.entity.components.TargetParameters;
import com.github.sculkhorde.core.savedata.ModSavedData;
import com.github.sculkhorde.systems.event_system.EventSystem;
import com.github.sculkhorde.util.NodeUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;

import java.util.Optional;

public interface ISculkSmartEntity {

    default boolean canParticipatingInRaid() {
        return EventSystem.howManyActiveRaids() > 0 && isParticipatingInRaid();
    }

    default Optional<ModSavedData.NodeEntry> getClosestNode() {
        return NodeUtil.getClosestNode((ServerLevel) ((Mob) this).level(), ((Mob) this).blockPosition());
    }

    boolean isParticipatingInRaid();

    void setParticipatingInRaid(boolean isParticipatingInRaidIn);

    TargetParameters getTargetParameters();

    boolean isIdle();
}


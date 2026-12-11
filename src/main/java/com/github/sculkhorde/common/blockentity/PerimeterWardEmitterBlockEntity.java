package com.github.sculkhorde.common.blockentity;

import com.github.sculkhorde.core.ModBlockEntities;
import com.github.sculkhorde.core.savedata.ModSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

import static com.github.sculkhorde.util.WardZoneUtil.*;
import static com.github.sculkhorde.util.WardZoneUtil.setParentRelay;

public class PerimeterWardEmitterBlockEntity extends PerimeterWardRelayBlockEntity {
    /**
     * The Constructor that takes in properties
     *
     * @param pos
     * @param state
     */
    public PerimeterWardEmitterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PERIMETER_WARD_EMITTER_BLOCK_ENTITY.get(), pos, state);
        parentRelayPos = Optional.of(getBlockPos());
    }


    @Override
    public boolean isRelayingWard()
    {
        return true;
    }

    @Override
    public void getSignalFromPreviousRelay()
    {

    }
    @Override
    public void setRelayingWard(boolean value)
    {

    }

    @Override
    public void updateConnections() {
        ModSavedData.PerimeterWardZoneEntry zone = getOrCreatePerimeterWardZone(getLevel(), getBlockPos());
        parentRelayPos = Optional.of(getBlockPos());

        if(!isNextRelayValid())
        {
            nextRelayPos = Optional.empty();
            nextRelayPos = findNextRelay(level, getBlockPos());
            nextRelayPos.ifPresent(pos -> setPrevRelay((ServerLevel) level, pos, getBlockPos()));
            parentRelayPos.ifPresent(pos -> setParentRelay((ServerLevel) level, pos, parentRelayPos.get()));
        }
        zone.updateRelayPositions();

    }
}

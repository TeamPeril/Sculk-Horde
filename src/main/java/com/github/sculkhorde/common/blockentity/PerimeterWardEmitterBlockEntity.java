package com.github.sculkhorde.common.blockentity;

import com.github.sculkhorde.common.block.PerimeterWardEmitterBlock;
import com.github.sculkhorde.common.screen.PerimeterWardEmitterMenu;
import com.github.sculkhorde.core.ModBlockEntities;
import com.github.sculkhorde.core.ModItems;
import com.github.sculkhorde.core.ModSavedData;
import com.github.sculkhorde.util.TickUnits;
import com.github.sculkhorde.util.WardZoneUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;

import static com.github.sculkhorde.util.WardZoneUtil.*;

public class PerimeterWardEmitterBlockEntity extends PerimeterWardRelayBlockEntity implements MenuProvider {

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.is(ModItems.SOULITE_SHARD.get());
        }
    };
    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    protected final ContainerData data;
    private int powerDurationTicks = 0;
    private final int MAX_POWER_DURATION_TICKS = TickUnits.convertHoursToTicks(1);

    public PerimeterWardEmitterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PERIMETER_WARD_EMITTER_BLOCK_ENTITY.get(), pos, state);
        parentRelayPos = Optional.of(getBlockPos());

        this.data = new ContainerData() {
            @Override
            public int get(int pIndex) {
                return switch (pIndex) {
                    case 0 -> PerimeterWardEmitterBlockEntity.this.powerDurationTicks;
                    case 1 -> PerimeterWardEmitterBlockEntity.this.MAX_POWER_DURATION_TICKS;
                    default -> 0;
                };
            }

            @Override
            public void set(int pIndex, int pValue) {
                switch (pIndex) {
                    case 0 -> PerimeterWardEmitterBlockEntity.this.powerDurationTicks = pValue;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, PerimeterWardEmitterBlockEntity blockEntity) {
        if (level.isClientSide) {
            return;
        }

        boolean wasRelaying = blockEntity.isRelayingWard();

        if (blockEntity.powerDurationTicks > 0) {
            blockEntity.powerDurationTicks--;
        }

        if (blockEntity.powerDurationTicks <= 0 && blockEntity.itemHandler.getStackInSlot(0).is(ModItems.SOULITE_SHARD.get())) {
            blockEntity.itemHandler.extractItem(0, 1, false);
            blockEntity.powerDurationTicks = blockEntity.MAX_POWER_DURATION_TICKS;
        }

        boolean isRelaying = blockEntity.isRelayingWard();

        if (wasRelaying != isRelaying) {
            level.setBlock(blockPos, blockState.setValue(WardZoneUtil.IS_RELAYING_WARD, isRelaying), 3);
            blockEntity.updateConnections();
        }

        if (isRelaying) {
            blockEntity.spawnPurityParticlesIfRelayingWard();
        }
    }


    @Override
    public boolean isRelayingWard() {
        return powerDurationTicks > 0;
    }

    @Override
    public void getSignalFromPreviousRelay() {
    }

    @Override
    public void setRelayingWard(boolean value) {
    }

    @Override
    public void updateConnections() {
        ModSavedData.PerimeterWardZoneEntry zone = getOrCreatePerimeterWardZone(getLevel(), getBlockPos());
        parentRelayPos = Optional.of(getBlockPos());

        if (!isNextRelayValid()) {
            nextRelayPos = Optional.empty();
            nextRelayPos = findNextRelay(level, getBlockPos());
            nextRelayPos.ifPresent(pos -> setPrevRelay((ServerLevel) level, pos, getBlockPos()));
            parentRelayPos.ifPresent(pos -> setParentRelay((ServerLevel) level, pos, parentRelayPos.get()));
        }
        zone.updateRelayPositions();

    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.sculkhorde.perimeter_ward_emitter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new PerimeterWardEmitterMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        itemHandler.deserializeNBT(nbt.getCompound("Inventory"));
        powerDurationTicks = nbt.getInt("PowerDurationTicks");
    }

    @Override
    public void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.put("Inventory", itemHandler.serializeNBT());
        nbt.putInt("PowerDurationTicks", powerDurationTicks);
    }
}

package com.github.sculkhorde.datagen;

import com.github.sculkhorde.core.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import com.github.sculkhorde.core.DatagenBlockEntry;

public class ModBlockModelsProvider extends BlockModelProvider {

    public ModBlockModelsProvider(PackOutput output, String modid, ExistingFileHelper existingFileHelper) {
        super(output, modid, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        for (DatagenBlockEntry entry : ModBlocks.BLOCKS_TO_DATAGEN) {
            if (entry.block().get() instanceof StairBlock) {
                stairsAll(entry.block().getId().getPath(), entry.textureId().withPrefix("block/"));
            } else if (entry.block().get() instanceof SlabBlock) {
                slabAll(entry.block().getId().getPath(), entry.textureId().withPrefix("block/"));
            } else if (entry.block().get() instanceof WallBlock) {
                wallAll(entry.block().getId().getPath(), entry.textureId().withPrefix("block/"));
            } else if (entry.block().get() instanceof FenceBlock) {
                fenceAll(entry.block().getId().getPath(), entry.textureId().withPrefix("block/"));
            } else if (entry.block().get() instanceof FenceGateBlock) {
                fenceGateAll(entry.block().getId().getPath(), entry.textureId().withPrefix("block/"));
            } else {
                cubeAll(entry.block().getId().getPath(), entry.textureId().withPrefix("block/"));
            }
        }
    }

    private void fenceGateAll(String name, ResourceLocation texture) {
        fenceGate(name, texture);
        fenceGateOpen(name, texture);
        fenceGateWall(name, texture);
        fenceGateWallOpen(name, texture);
    }

    private void fenceAll(String name, ResourceLocation texture) {
        fencePost(name, texture);
        fenceSide(name, texture);
        fenceInventory(name, texture);
    }

    private void stairsAll(String name, ResourceLocation texture) {
        stairs(name, texture, texture, texture);
        stairsInner(name, texture, texture, texture);
        stairsOuter(name, texture, texture, texture);
    }

    private void slabAll(String name, ResourceLocation texture) {
        slab(name, texture, texture, texture);
        slabTop(name, texture, texture, texture);
    }

    private void wallAll(String name, ResourceLocation texture) {
        wallPost(name, texture);
        wallSide(name, texture);
        wallSideTall(name, texture);
        wallInventory(name, texture);
    }
}

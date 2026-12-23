package com.github.sculkhorde.datagen;

import com.github.sculkhorde.core.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import com.github.sculkhorde.core.DatagenBlockEntry;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, String modid, ExistingFileHelper exFileHelper) {
        super(output, modid, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (DatagenBlockEntry entry : ModBlocks.BLOCKS_TO_DATAGEN) {
            Block block = entry.block().get();
            String name = entry.block().getId().getPath();
            ResourceLocation texture = entry.textureId().withPrefix("block/");

            if (block instanceof StairBlock stairs) {
                stairsBlock(stairs, texture);
                simpleBlockItem(stairs, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof SlabBlock slab) {
                // Uses the double-slab model if existing, otherwise uses texture for the slab models
                slabBlock(slab, texture, texture);
                simpleBlockItem(slab, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof WallBlock wall) {
                wallBlock(wall, texture);
                itemModels().wallInventory(name, texture);
            } else if (block instanceof FenceBlock fence) {
                fenceBlock(fence, texture);
                itemModels().fenceInventory(name, texture);
            } else if (block instanceof FenceGateBlock fenceGate) {
                fenceGateBlock(fenceGate, texture);
                simpleBlockItem(fenceGate, models().getExistingFile(modLoc("block/" + name)));
            } else {
                ModelFile model = models().cubeAll(name, texture);
                simpleBlock(block, model);
                simpleBlockItem(block, model);
            }
        }
    }
}

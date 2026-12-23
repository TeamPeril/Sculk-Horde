package com.github.sculkhorde.core;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.level.block.Block;

/**
 * A strongly typed entry for block data generation.
 * 
 * @param block      The deferred holder for the block.
 * @param textureId  The texture resource location used by block state and model providers,
 *                   which also conventionally corresponds to the item/block drop identifier.
 */
public record DatagenBlockEntry(DeferredHolder<Block, ? extends Block> block, ResourceLocation textureId) {
}

package com.realisticseasons.block;

import com.realisticseasons.RealisticSeasons;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    public static Block FALLEN_LEAVES;

    private ModBlocks() {}

    public static void register() {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, RealisticSeasons.id("fallen_leaves"));
        FALLEN_LEAVES = Registry.register(BuiltInRegistries.BLOCK, blockKey, new FallenLeavesBlock(
                BlockBehaviour.Properties.of()
                        .setId(blockKey)
                        .replaceable()
                        .noOcclusion()
                        .strength(0.1F)
                        .sound(SoundType.GRASS)
                        .pushReaction(PushReaction.DESTROY)));

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, RealisticSeasons.id("fallen_leaves"));
        Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(FALLEN_LEAVES, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> entries.accept(item));
    }
}

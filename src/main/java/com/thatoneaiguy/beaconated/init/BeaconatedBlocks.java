package com.thatoneaiguy.beaconated.init;

import com.thatoneaiguy.beaconated.Beaconated;
import com.thatoneaiguy.beaconated.blocks.VibraniumBlock;
import com.thatoneaiguy.beaconated.blocks.VibraniumIlluminator;
import com.thatoneaiguy.beaconated.blocks.VibraniumChomper;
import com.thatoneaiguy.beaconated.blocks.VibraniumPhilter;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Rarity;

import java.util.function.Function;


public class BeaconatedBlocks {

    public static final Block VIBRANIUM_BLOCK = registerBlock("vibranium_block",VibraniumBlock::new,
            AbstractBlock.Settings.create().requiresTool().strength(10, 180).sounds(Beaconated.VIBRANIUM));

    public static final Block VIBRANIUM_ILLUMINATOR = registerBlock("vibranium_illuminator",VibraniumIlluminator::new,
            AbstractBlock.Settings.create().requiresTool().strength(5, 120)
                    .sounds(Beaconated.VIBRANIUM).luminance(ignored->10));

    public static final Block VIBRANIUM_CHOMPER = registerBlock("vibranium_chomper",VibraniumChomper::new,
            AbstractBlock.Settings.create().requiresTool().strength(5, 120).sounds(Beaconated.VIBRANIUM));

    public static final Block VIBRANIUM_PHILTER = registerBlock("vibranium_philter",VibraniumPhilter::new,
            AbstractBlock.Settings.create().requiresTool().strength(5, 120).sounds(Beaconated.VIBRANIUM));

    @SuppressWarnings("unused")
    private static Block registerBlock(String name, AbstractBlock.Settings settings) {
        return registerBlock(name,Block::new,settings);
    }

    private static Block registerBlock(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        var block = factory.apply(settings.registryKey(RegistryKey.of(RegistryKeys.BLOCK,Beaconated.id(name))));
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Beaconated.id(name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        var key = RegistryKey.of(RegistryKeys.ITEM, Beaconated.id(name));
        Registry.register(Registries.ITEM, key,
                new BlockItem(block, new Item.Settings().useBlockPrefixedTranslationKey().rarity(Rarity.UNCOMMON).fireproof().registryKey(key)));
    }

    public static void register() {
    }
}


package com.heavenmod;

import com.heavenmod.world.HeavenPortalBlock;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModBlocks {
    public static final Block CLOUD_STONE = block("cloud_stone", new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.WHITE).strength(1.0f, 3.0f).sounds(BlockSoundGroup.STONE)));
    public static final Block CLOUD_TURF = block("cloud_turf", new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.WHITE).strength(0.6f).sounds(BlockSoundGroup.WOOL)));
    public static final Block MARBLE = block("marble", new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.WHITE).strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE)));
    public static final Block MARBLE_BRICKS = block("marble_bricks", new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.WHITE).strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE)));
    public static final Block GOLDEN_PILLAR = block("golden_pillar", new PillarBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.GOLD).strength(2.0f, 6.0f).sounds(BlockSoundGroup.METAL)));
    public static final Block HALO_LIGHT = block("halo_light", new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.YELLOW).strength(0.5f).luminance(s -> 15).sounds(BlockSoundGroup.GLASS)));

    // Портал в Рай (предмета нет)
    public static final Block HEAVEN_PORTAL = Registry.register(Registries.BLOCK,
            Identifier.of(HeavenMod.MOD_ID, "heaven_portal"),
            new HeavenPortalBlock(AbstractBlock.Settings.create().noCollision().strength(-1.0f)
                    .luminance(s -> 12).sounds(BlockSoundGroup.GLASS).nonOpaque().dropsNothing()
                    .pistonBehavior(PistonBehavior.BLOCK)));

    private static Block block(String name, Block block) {
        Identifier id = Identifier.of(HeavenMod.MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void register() {
        Registry.register(Registries.ITEM_GROUP, Identifier.of(HeavenMod.MOD_ID, "main"),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(HALO_LIGHT))
                        .displayName(Text.translatable("itemGroup.heaven.main"))
                        .entries((ctx, entries) -> {
                            entries.add(CLOUD_STONE);
                            entries.add(CLOUD_TURF);
                            entries.add(MARBLE);
                            entries.add(MARBLE_BRICKS);
                            entries.add(GOLDEN_PILLAR);
                            entries.add(HALO_LIGHT);
                        }).build());
    }
}

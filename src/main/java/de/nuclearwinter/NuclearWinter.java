package de.nuclearwinter;

import de.nuclearwinter.conduit.CarrierBlock;
import de.nuclearwinter.conduit.ConduitType;
import de.nuclearwinter.conduit.PipeBlock;
import de.nuclearwinter.item.AnalyzerItem;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class NuclearWinter implements ModInitializer {
    public static final String MOD_ID = "nuclearwinter";
    private static final List<Item> TAB_ITEMS = new ArrayList<>();

    @Override
    public void onInitialize() {
        block("bunker_white", Block::new, 4.0F);
        block("bunker", Block::new, 4.0F);
        block("bunker_black", Block::new, 4.0F);
        block("bunker_metal", Block::new, 4.0F);
        block("bunker_warning", Block::new, 4.0F);
        block("conduit_power", p -> new CarrierBlock(p, EnumSet.of(ConduitType.POWER)), 4.0F);
        block("conduit_fluid", p -> new CarrierBlock(p, EnumSet.of(ConduitType.FLUID)), 4.0F);
        block("conduit_oxygen", p -> new CarrierBlock(p, EnumSet.of(ConduitType.OXYGEN)), 4.0F);
        block("conduit_water", p -> new CarrierBlock(p, EnumSet.of(ConduitType.WATER)), 4.0F);
        block("conduit_exhaust", p -> new CarrierBlock(p, EnumSet.of(ConduitType.EXHAUST)), 4.0F);
        block("conduit_combined", p -> new CarrierBlock(p, EnumSet.of(ConduitType.POWER,ConduitType.OXYGEN,ConduitType.WATER,ConduitType.EXHAUST,ConduitType.FLUID)), 4.0F);
        block("connector_block", p -> new CarrierBlock(p, EnumSet.of(ConduitType.POWER,ConduitType.OXYGEN,ConduitType.WATER,ConduitType.EXHAUST,ConduitType.FLUID)), 4.0F);
        block("maintenance_block", p -> new CarrierBlock(p, EnumSet.of(ConduitType.POWER,ConduitType.OXYGEN,ConduitType.WATER,ConduitType.EXHAUST,ConduitType.FLUID)), 4.0F);
        block("power_pipe", p -> new PipeBlock(p, ConduitType.POWER), 1.5F);
        block("oxygen_pipe", p -> new PipeBlock(p, ConduitType.OXYGEN), 1.5F);
        block("water_pipe", p -> new PipeBlock(p, ConduitType.WATER), 1.5F);
        block("exhaust_pipe", p -> new PipeBlock(p, ConduitType.EXHAUST), 1.5F);
        block("fluid_pipe", p -> new PipeBlock(p, ConduitType.FLUID), 1.5F);

        ResourceKey<Item> analyzerKey = ResourceKey.create(Registries.ITEM, id("analyzer"));
        TAB_ITEMS.add(Registry.register(BuiltInRegistries.ITEM, analyzerKey,
                new AnalyzerItem(new Item.Properties().setId(analyzerKey).stacksTo(1))));

        ResourceKey<CreativeModeTab> tab = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("main"));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, tab, FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.nuclearwinter"))
                .icon(() -> new ItemStack(TAB_ITEMS.get(0)))
                .displayItems((params, output) -> TAB_ITEMS.forEach(output::accept))
                .build());
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void block(String name, Function<BlockBehaviour.Properties, Block> factory, float strength) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .setId(blockKey).strength(strength, strength * 3).requiresCorrectToolForDrops();
        Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
        TAB_ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix())));
    }
}

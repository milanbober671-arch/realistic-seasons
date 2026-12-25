package pl.realisticseasons.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Block;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import pl.realisticseasons.RealisticSeasons;

public final class ModItems {
	private static final List<Item> ALL = new ArrayList<>();

	public static final Item STRAW_HAT = create("straw_hat", Item::new,
			new Item.Settings().maxCount(1).equippable(EquipmentSlot.HEAD));
	public static final Item FUR_HAT = create("fur_hat", Item::new,
			new Item.Settings().maxCount(1).equippable(EquipmentSlot.HEAD));

	private ModItems() {
	}

	private static Item create(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
		RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, RealisticSeasons.id(name));
		Item item = Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
		ALL.add(item);
		return item;
	}

	public static void register() {
		for (Block block : ModBlocks.ALL) {
			String name = Registries.BLOCK.getId(block).getPath();
			create(name, settings -> new BlockItem(block, settings), new Item.Settings().useBlockPrefixedTranslationKey());
		}
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> ALL.forEach(entries::add));
	}
}

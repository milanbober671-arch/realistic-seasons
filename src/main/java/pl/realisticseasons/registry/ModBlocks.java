package pl.realisticseasons.registry;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Function;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import pl.realisticseasons.RealisticSeasons;
import pl.realisticseasons.block.FallenLeavesBlock;
import pl.realisticseasons.block.IceGlazeBlock;
import pl.realisticseasons.block.PuddleBlock;
import pl.realisticseasons.block.SeasonalFlowerBlock;
import pl.realisticseasons.core.Season;

public final class ModBlocks {
	private static final BlockSoundGroup RUSTLE = new BlockSoundGroup(0.7f, 1.0f, ModSounds.LEAVES_RUSTLE,
			ModSounds.LEAVES_RUSTLE, ModSounds.LEAVES_RUSTLE, ModSounds.LEAVES_RUSTLE, ModSounds.LEAVES_RUSTLE);

	public static final List<Block> ALL = new ArrayList<>();
	public static final List<SeasonalFlowerBlock> FLOWERS = new ArrayList<>();

	public static final Block FALLEN_LEAVES = create("fallen_leaves", FallenLeavesBlock::new,
			cover().sounds(RUSTLE).ticksRandomly().burnable());
	public static final Block ICE_GLAZE = create("ice_glaze", IceGlazeBlock::new,
			cover().slipperiness(0.98f).sounds(BlockSoundGroup.GLASS).ticksRandomly().nonOpaque());
	public static final Block PUDDLE = create("puddle", PuddleBlock::new,
			cover().sounds(BlockSoundGroup.WET_GRASS).ticksRandomly().nonOpaque());

	public static final Block SNOWDROP = flower("snowdrop", EnumSet.of(Season.SPRING));
	public static final Block CROCUS = flower("crocus", EnumSet.of(Season.SPRING));
	public static final Block LUPINE = flower("lupine", EnumSet.of(Season.SUMMER));
	public static final Block ASTER = flower("aster", EnumSet.of(Season.AUTUMN));

	private ModBlocks() {
	}

	private static AbstractBlock.Settings cover() {
		return AbstractBlock.Settings.create().noCollision().replaceable().breakInstantly()
				.pistonBehavior(PistonBehavior.DESTROY);
	}

	private static Block create(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
		RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, RealisticSeasons.id(name));
		Block block = Registry.register(Registries.BLOCK, key, factory.apply(settings.registryKey(key)));
		ALL.add(block);
		return block;
	}

	private static Block flower(String name, EnumSet<Season> seasons) {
		Block block = create(name, settings -> new SeasonalFlowerBlock(seasons, settings),
				AbstractBlock.Settings.create().noCollision().breakInstantly().sounds(BlockSoundGroup.GRASS)
						.offset(AbstractBlock.OffsetType.XZ).pistonBehavior(PistonBehavior.DESTROY));
		FLOWERS.add((SeasonalFlowerBlock) block);
		return block;
	}

	public static void register() {
		// Loading this class performs the registration.
	}
}

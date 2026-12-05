package ganymedes01.ganysnether.world;

import java.util.Locale;
import java.util.Random;

import cpw.mods.fml.common.IWorldGenerator;
import ganymedes01.ganysnether.GanysNether;
import ganymedes01.ganysnether.ModBlocks;
import ganymedes01.ganysnether.ModItems;
import ganymedes01.ganysnether.core.utils.NetherSoil;
import ganymedes01.ganysnether.core.utils.Utils;
import ganymedes01.ganysnether.lib.Reference;
import ganymedes01.ganysnether.lib.Strings;
import ganymedes01.ganysnether.tileentities.TileEntityUndertaker;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Gany's Nether
 *
 * @author ganymedes01
 *
 */

public class NetherWorldGen implements IWorldGenerator {

	public static void initChestGenHook() {
		String key = Reference.MOD_ID + "." + Strings.Blocks.UNDERTAKER_NAME;
		ChestGenHooks info = ChestGenHooks.getInfo(key);
		info.setMin(2);
		info.setMax(8);

		if (GanysNether.shouldGenerateCrops) {
			if (GanysNether.shouldGenerateWitherShrub)
				info.addItem(new WeightedRandomChestContent(new ItemStack(ModItems.witherShrubSeeds), 1, 2, 1));
			if (GanysNether.shouldGenerateQuarzBerryBush)
				info.addItem(new WeightedRandomChestContent(new ItemStack(ModItems.quarzBerrySeeds), 0, 12, 10));
			if (GanysNether.shouldGenerateSpectreWheat) {
				info.addItem(new WeightedRandomChestContent(new ItemStack(ModItems.ghostSeeds), 0, 16, 8));
				info.addItem(new WeightedRandomChestContent(new ItemStack(ModItems.dimensionalBread), 0, 18, 15));
			}
		}

		info.addItem(new WeightedRandomChestContent(new ItemStack(ModItems.skeletonSpawner), 0, 1, 8));
		info.addItem(new WeightedRandomChestContent(new ItemStack(ModItems.skeletonSpawner, 1, 1), 0, 1, 9));

		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.torch), 0, 32, 13));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.coal), 0, 32, 20));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.stick), 0, 32, 22));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.beef), 0, 10, 12));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.baked_potato), 0, 20, 21));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.gold_nugget), 0, 14, 15));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.rotten_flesh), 0, 64, 25));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.nether_brick), 0, 64, 15));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.end_stone), 0, 40, 10));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.log), 0, 32, 15));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.log2), 0, 16, 15));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.dirt), 0, 64, 20));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.sand), 0, 64, 19));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.wheat_seeds), 0, 20, 11));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.leather), 0, 10, 10));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Blocks.cobblestone), 0, 64, 30));
		info.addItem(new WeightedRandomChestContent(new ItemStack(Items.redstone), 0, 24, 15));
	}

	@Override
	public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
		if (!world.provider.isHellWorld)
			return;

		for (int x = 0; x < 16; x++)
			for (int y = 20; y < 84; y++)
				for (int z = 0; z < 16; z++) {
					int blockX = chunkX * 16 + x;
					int blockY = y + 1;
					int blockZ = chunkZ * 16 + z;

					if (GanysNether.shouldGenerateCrops)
						if (rand.nextInt(GanysNether.netherCropRate) == 0)
							if (shouldGenerate(world, blockX, blockY, blockZ)) {
								Block soil = world.getBlock(blockX, blockY - 1, blockZ);

								// Plants stay on the block they generate on: no netherrack / tilled
								// netherrack is placed underneath any more. Spectre wheat follows
								// Netherlicious' Abyssal Oat soils (nylium, soul farmland, overgrown
								// netherrack), the bushes (quarz berry, hell bush, wither shrub) only
								// on vanilla netherrack in the Hell biome, the blazing cactoid only on
								// netherrack next to lava in the Hell biome, and the glowing reed uses
								// Netherlicious' Infernal Reed soil list but still needs lava next to
								// its root (it is a reed).
								switch (rand.nextInt(6)) {
									case 0:
										// Netherlicious' soil list plus Gany's original lava-adjacent root rule.
										if (GanysNether.shouldGenerateGlowingReed && hasLavaNearby(world, blockX, blockY - 1, blockZ) && ModBlocks.glowingReed.canPlaceBlockAt(world, blockX, blockY, blockZ)) {
											world.setBlock(blockX, blockY, blockZ, ModBlocks.glowingReed);
											if (rand.nextInt(10) == 5)
												world.setBlock(blockX, blockY + 1, blockZ, ModBlocks.glowingReed);
										}
										return;
									case 1:
										// In the Hell biome the floor is netherrack, so allow that there as
										// well; the soul biomes use soul sand / soul soil / their soils.
										// Generated mature (meta 7) so it can be harvested right away,
										// like Netherlicious' Abyssal Oat patch.
										if (GanysNether.shouldGenerateSpectreWheat && isOatBiome(world, blockX, blockZ) && (NetherSoil.isOatSoil(soil) || soil == Blocks.netherrack && isHellBiome(world, blockX, blockZ)))
											world.setBlock(blockX, blockY, blockZ, ModBlocks.spectreWheat, 7, 2);
										return;
									case 2:
										if (GanysNether.shouldGenerateQuarzBerryBush && soil == Blocks.netherrack && isHellBiome(world, blockX, blockZ))
											world.setBlock(blockX, blockY, blockZ, ModBlocks.quarzBerryBush, rand.nextInt(7), 2);
										return;
									case 3:
										if (GanysNether.shouldGenerateWitherShrub && soil == Blocks.netherrack && isHellBiome(world, blockX, blockZ))
											if (rand.nextInt(GanysNether.witherShrubRate) == 0) {
												world.setBlock(blockX, blockY, blockZ, ModBlocks.witherShrub, rand.nextInt(6), 2);
												world.setBlock(blockX, blockY + 1, blockZ, Blocks.glowstone);
											}
										return;
									case 4:
										// Blazing cactoid keeps its original rule: it grows directly on
										// netherrack and only next to lava, in the Hell biome.
										if (GanysNether.shouldGenerateBlazingCactoid && soil == Blocks.netherrack && isHellBiome(world, blockX, blockZ) && hasLavaNearby(world, blockX, blockY - 1, blockZ)) {
											world.setBlock(blockX, blockY, blockZ, ModBlocks.blazingCactoid);
											if (rand.nextInt(10) == 5)
												world.setBlock(blockX, blockY + 1, blockZ, ModBlocks.blazingCactoid);
										}
										return;
									case 5:
										if (GanysNether.shouldGenerateHellBush && soil == Blocks.netherrack && isHellBiome(world, blockX, blockZ))
											world.setBlock(blockX, blockY, blockZ, ModBlocks.hellBush, rand.nextInt(7), 2);
										return;
								}
							}

					if (GanysNether.shouldGenerateUndertakers)
						if (rand.nextInt(GanysNether.undertakerRate) == 0)
							// The coffin has to stand on a real block. shouldGenerate only rejects air
							// and lava, so fire (and plants) used to count as "ground" and left the
							// coffin hovering one block above the netherrack.
							if (shouldGenerate(world, blockX, blockY, blockZ) && world.isSideSolid(blockX, blockY - 1, blockZ, ForgeDirection.UP))
								generateUndertakerWithRandomContents(world, blockX, blockY, blockZ, rand);
				}
	}

	private boolean shouldGenerate(World world, int x, int y, int z) {
		if (y >= 25)
			if (!world.isAirBlock(x, y - 1, z) && world.getBlock(x, y - 1, z).getMaterial() != Material.lava)
				if (world.isAirBlock(x, y, z) && world.isAirBlock(x, y + 1, z) && world.isAirBlock(x, y + 2, z))
					return true;
		return false;
	}

	private boolean hasLavaNearby(World world, int x, int y, int z) {
		return world.getBlock(x + 1, y, z).getMaterial() == Material.lava || world.getBlock(x - 1, y, z).getMaterial() == Material.lava || world.getBlock(x, y, z + 1).getMaterial() == Material.lava || world.getBlock(x, y, z - 1).getMaterial() == Material.lava;
	}

	static boolean isHellBiome(BiomeGenBase biome) {
		return biome == BiomeGenBase.hell || biome != null && "Hell".equals(biome.biomeName);
	}

	/**
	 * Soul-themed nether biomes (Soul Sand Valley from Et Futurum / Netherlicious, and any other
	 * mod that names its biome after soul sand/soil).
	 */
	static boolean isSoulBiome(BiomeGenBase biome) {
		if (biome == null)
			return false;
		String name = biome.biomeName == null ? "" : biome.biomeName.toLowerCase(Locale.ROOT);
		String className = biome.getClass().getName().toLowerCase(Locale.ROOT);
		return name.contains("soul") || className.contains("soul");
	}

	private boolean isHellBiome(World world, int x, int z) {
		return isHellBiome(world.getBiomeGenForCoords(x, z));
	}

	private boolean isOatBiome(World world, int x, int z) {
		BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
		return isHellBiome(biome) || isSoulBiome(biome);
	}

	private void generateUndertakerWithRandomContents(World world, int x, int y, int z, Random rand) {
		world.setBlock(x, y, z, ModBlocks.undertaker);
		TileEntityUndertaker undertaker = Utils.getTileEntity(world, x, y, z, TileEntityUndertaker.class);
		if (undertaker != null) {
			ChestGenHooks info = ChestGenHooks.getInfo(Reference.MOD_ID + "." + Strings.Blocks.UNDERTAKER_NAME);
			WeightedRandomChestContent.generateChestContents(world.rand, info.getItems(world.rand), undertaker, info.getCount(world.rand));
		}
	}
}
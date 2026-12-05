package ganymedes01.ganysnether.core.utils;

import java.util.Locale;

import ganymedes01.ganysnether.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGravel;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

/**
 * Gany's Nether
 *
 * Soil rules shared by the nether plants.
 *
 * In a GTNH setup the nether floor is not only vanilla netherrack: Et Futurum Requiem and
 * Netherlicious both add nylium blocks (crimson / warped / foxfire / bubbling). Those are the
 * 1.16 equivalent of "nether grass" and the plants are supposed to grow straight on them, so
 * they count as natural soil together with plain netherrack.
 *
 * Both mods are optional and are not compile-time dependencies, therefore the nylium check is
 * name based instead of a hard reference: Et Futurum registers a single "nylium" block with
 * crimson/warped metadata, Netherlicious registers "CrimsonNylium", "WarpedNylium",
 * "FoxfireNylium" and "BubblingNylium". All of them contain "nylium" in the registry name,
 * the unlocalised name or the class name.
 *
 * @author ganymedes01
 */
public final class NetherSoil {

	private NetherSoil() {
	}

	public static boolean isNylium(Block block) {
		if (block == null)
			return false;

		return containsNylium(Block.blockRegistry.getNameForObject(block)) || containsNylium(block.getUnlocalizedName()) || containsNylium(block.getClass().getName());
	}

	/**
	 * Netherrack or nylium: soil the plants can generate and keep growing on without any
	 * help from the player.
	 */
	public static boolean isNaturalNetherSoil(Block block) {
		return block == Blocks.netherrack || isNylium(block);
	}

	/**
	 * Everything a nether crop can be placed on. Tilled netherrack is still the farmland
	 * equivalent the hoe creates, the natural soils were added for world generation.
	 */
	public static boolean isPlantableSoil(Block block) {
		return block == ModBlocks.tilledNetherrack || isNaturalNetherSoil(block);
	}

	/**
	 * Soil of the bushes (quarz berry bush, hell bush, wither shrub): they only generate on
	 * vanilla netherrack and can still be farmed on tilled netherrack. Nylium is reserved for
	 * the spectre wheat and the reed.
	 */
	public static boolean isBushSoil(Block block) {
		return block == ModBlocks.tilledNetherrack || block == Blocks.netherrack;
	}

	/**
	 * Generation soil of the spectre wheat: Netherlicious' Abyssal Oat soils (nylium, soul
	 * farmland, overgrown netherrack) plus soul sand and soul soil. Plain netherrack is accepted
	 * by the world generator separately. Basalt / blackstone are deliberately not included.
	 */
	public static boolean isOatSoil(Block block) {
		if (block == null)
			return false;
		if (block == Blocks.soul_sand || isNylium(block))
			return true;

		return contains(block, "soulsoil") || contains(block, "soul_soil") || contains(block, "soulfarmland") || contains(block, "soul_farmland") || contains(block, "overgrownnetherrack") || contains(block, "overgrown_netherrack");
	}

	/**
	 * Soil the spectre wheat can survive on: the Abyssal Oat soils plus vanilla netherrack (Hell
	 * biome generation) and Gany's tilled netherrack, which is what the player uses for farming.
	 */
	public static boolean isSpectreWheatSoil(Block block) {
		return block == ModBlocks.tilledNetherrack || block == Blocks.netherrack || isOatSoil(block);
	}

	private static boolean containsNylium(String value) {
		return value != null && value.toLowerCase(Locale.ROOT).contains("nylium");
	}

	/**
	 * Soil of the glowing reed, mirroring Netherlicious' Infernal Reed: netherrack, soul sand,
	 * soul soil, nylium, gravel and anything with the rock material (blackstone, magma, nether
	 * brick, plain stone, ...). The block itself still requires lava next to its root.
	 */
	public static boolean isReedSoil(Block block) {
		if (block == null)
			return false;
		if (block == Blocks.netherrack || block == Blocks.soul_sand || block instanceof BlockGravel)
			return true;
		if (block.getMaterial() == Material.rock)
			return true;
		if (isNylium(block))
			return true;

		return contains(block, "soulsoil") || contains(block, "soul_soil") || contains(block, "blackstone") || contains(block, "magma");
	}

	/**
	 * Netherlicious' SpectralDew: the glowing reed accepts it next to its root as an alternative
	 * to lava (matches Infernal Reed's canPlaceBlockAt). Matched by name, no compile dependency.
	 */
	public static boolean isSpectralDew(Block block) {
		return block != null && (contains(block, "spectraldew") || contains(block, "spectral_dew"));
	}

	private static boolean contains(Block block, String needle) {
		return containsValue(Block.blockRegistry.getNameForObject(block), needle) || containsValue(block.getUnlocalizedName(), needle) || containsValue(block.getClass().getName(), needle);
	}

	private static boolean containsValue(String value, String needle) {
		return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
	}
}

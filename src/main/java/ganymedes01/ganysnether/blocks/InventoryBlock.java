package ganymedes01.ganysnether.blocks;

import ganymedes01.ganysnether.core.utils.InventoryUtils;
import ganymedes01.ganysnether.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;

/**
 * Gany's Nether
 * 
 * @author ganymedes01
 * 
 */

public abstract class InventoryBlock extends BlockContainer {

	protected InventoryBlock(Material material) {
		super(material);
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		IInventory inventory = Utils.getTileEntity(world, x, y, z, IInventory.class);
		// A block without its tile entity (chunk corruption, /setblock, another mod replacing the
		// block) used to be fed straight into Container.calcRedstoneFromInventory and NPE'd.
		return inventory == null ? 0 : Container.calcRedstoneFromInventory(inventory);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		InventoryUtils.dropInventoryContents(world.getTileEntity(x, y, z));
		super.breakBlock(world, x, y, z, block, meta);
	}
}
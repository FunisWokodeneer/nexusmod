package com.nexus.server.blocks;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Nexus custom blocks.
 *
 * These are REAL new blocks, so every Java player needs the mod installed.
 * Bedrock players see them through Geyser + Hydraulic (which turns the block
 * models in assets/nexus into a Bedrock resource pack).
 */
public class NexusBlocks {
	public static final Identifier TRACK_ID = Identifier.fromNamespaceAndPath("nexus", "track");

	public static Block TRACK;
	public static Item TRACK_ITEM;

	/**
	 * Direction of the rails in steps of 22.5 degrees, clockwise from north-south:
	 * 0 = north-south, 2 = north-east, 4 = east-west, 6 = south-east, and the odd numbers in between.
	 * Players place straight pieces (0 or 4). The others are laid by the track tool along curves.
	 */
	public static final IntegerProperty ANGLE = IntegerProperty.create("angle", 0, 7);

	/** Railway track: gravel bed, wooden ties and two iron rails, 3/16 of a block high. */
	public static class TrackBlock extends Block {
		private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 3, 16);

		public TrackBlock(BlockBehaviour.Properties properties) {
			super(properties);
			registerDefaultState(stateDefinition.any().setValue(ANGLE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(ANGLE);
		}

		/** A placed track lines up with the way the player is facing (north-south or east-west). */
		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			Direction.Axis axis = context.getHorizontalDirection().getAxis();
			return defaultBlockState().setValue(ANGLE, axis == Direction.Axis.X ? 4 : 0);
		}

		@Override
		public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return SHAPE;
		}
	}

	public static void register() {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, TRACK_ID);
		TRACK = Registry.register(BuiltInRegistries.BLOCK, blockKey,
			new TrackBlock(BlockBehaviour.Properties.of()
				.strength(2.0f)
				.sound(BlockSoundSets.METAL)
				.noOcclusion()
				.setId(blockKey)));

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, TRACK_ID);
		TRACK_ITEM = Registry.register(BuiltInRegistries.ITEM, itemKey,
			new BlockItem(TRACK, new Item.Properties().setId(itemKey)));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
			.register(content -> content.accept(TRACK_ITEM));
	}
}

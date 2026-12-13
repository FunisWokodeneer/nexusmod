package com.nexus.server.phone;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/**
 * The Nexus Phone item: a renamed clock. Right-click it to open the phone.
 * Works on Java and (through Geyser) Bedrock, and needs no resource pack.
 */
public class PhoneItem {
	private static final String TAG = "nexus_phone";

	public static ItemStack create() {
		ItemStack stack = new ItemStack(Items.CLOCK);
		stack.set(DataComponents.CUSTOM_NAME, Component.literal("§bNexus Phone"));
		CompoundTag tag = new CompoundTag();
		tag.putBoolean(TAG, true);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		return stack;
	}

	public static boolean isPhone(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().contains(TAG);
	}

	public static void give(ServerPlayer player) {
		ItemStack phone = create();
		if (!player.getInventory().add(phone)) {
			// Inventory full: drop the phone at the player's feet
			ServerLevel level = (ServerLevel) player.level();
			level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY(), player.getZ(), phone));
		}
		PhoneService.tell(player, "§aHere's your Nexus Phone. Right-click it to open it.");
	}

	public static void register() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (isPhone(stack)) {
				if (player instanceof ServerPlayer sp) {
					PhoneUI.open(sp);
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}
}

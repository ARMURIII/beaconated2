package com.thatoneaiguy.beaconated;

import com.thatoneaiguy.beaconated.init.*;
import com.thatoneaiguy.beaconated.network.ItemJugglingTargetPayload;
import com.thatoneaiguy.beaconated.network.ReapingTargetPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Beaconated implements ModInitializer {

	public static final String MOD_ID = "beaconated";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final SoundEvent ITEM_SCYTHE_SLASH = registerSound("item.scythe_slash");
	public static final SoundEvent ITEM_FAST_SLASH = registerSound("item.fast_slash");

	public static final SoundEvent VIBRANIUM_BLOCK_BREAK = registerSound("block.vibranium_block.break");
	public static final SoundEvent VIBRANIUM_BLOCK_PLACE = registerSound("block.vibranium_block.place");
	public static final SoundEvent VIBRANIUM_BLOCK_STEP = registerSound("block.vibranium_block.step");

	public static final BlockSoundGroup VIBRANIUM =
			new BlockSoundGroup(1f, 1f,
					VIBRANIUM_BLOCK_BREAK,
					VIBRANIUM_BLOCK_STEP,
					VIBRANIUM_BLOCK_PLACE,
					VIBRANIUM_BLOCK_BREAK,
					VIBRANIUM_BLOCK_PLACE
			);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(
				ItemJugglingTargetPayload.ID,
				ItemJugglingTargetPayload.CODEC
		);
		PayloadTypeRegistry.playC2S().register(
				ReapingTargetPayload.ID,
				ReapingTargetPayload.CODEC
		);

		ServerPlayNetworking.registerGlobalReceiver(
				ReapingTargetPayload.ID, (payload, context) ->
					BeaconatedItems.VIBRANIUM_SCYTHE.useServer(context.player().getEntityWorld(),context.player(),payload.hand(),payload.entities())
		);

		BeaconatedEnchantments.register();
		BeaconatedItems.register();
		BeaconatedItemGroup.register();
		BeaconatedBlocks.register();
		BeaconatedEffects.register();

		LOGGER.info("Building the machinery");
	}

	private static SoundEvent registerSound(String id) {
		return Registry.register(Registries.SOUND_EVENT, id(id), SoundEvent.of(id(id)));
	}

	public static Identifier id(String id) {
		return Identifier.of(MOD_ID,id);
	}
}
package dev.voidguillotine;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;

public class VoidGuillotine implements ModInitializer {
	public static final String MOD_ID = "voidguillotine";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.init();
		FabricDefaultAttributeRegistry.register(ModContent.EXECUTIONER, VoidExecutionerEntity.attributes());
		PayloadTypeRegistry.serverboundPlay().register(ThrowPayload.TYPE, ThrowPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ThrowPayload.TYPE,
				(payload, context) -> VoidGuillotineItem.throwBlade(context.player()));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(output -> {
					output.accept(ModContent.GUILLOTINE);
					output.accept(ModContent.SIGIL);
				});
	}
}

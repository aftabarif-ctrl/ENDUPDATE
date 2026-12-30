package dev.voidguillotine.client;

import dev.voidguillotine.ModContent;
import dev.voidguillotine.ThrowPayload;
import dev.voidguillotine.VoidGuillotine;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;

public class VoidGuillotineClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		RangeSelectItemModelProperties.ID_MAPPER.put(VoidGuillotine.id("blade_spin"), BladeSpinProperty.MAP_CODEC);
		EntityRenderers.register(ModContent.BLADE_ENTITY, context -> new ThrownItemRenderer<>(context, 1.6F, true));

		// The boss reuses the vanilla wither skeleton look, scaled up by its attributes.
		EntityRenderers.register(ModContent.EXECUTIONER, WitherSkeletonRenderer::new);

		// Replace the normal swing (and block breaking) with a blade throw.
		ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
			if (player.isSpectator() || !player.getMainHandItem().is(ModContent.GUILLOTINE)) return false;
			if (clickCount != 0 && ClientPlayNetworking.canSend(ThrowPayload.TYPE)) {
				ClientPlayNetworking.send(new ThrowPayload());
			}
			return true;
		});
	}
}

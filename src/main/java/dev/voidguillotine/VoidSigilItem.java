package dev.voidguillotine;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class VoidSigilItem extends Item {
	public VoidSigilItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		if (level.dimension() != Level.END) {
			serverPlayer.sendSystemMessage(Component.translatable("voidguillotine.sigil.wrong_dimension"));
			return InteractionResult.FAIL;
		}
		if (!server.getEntitiesOfClass(VoidExecutionerEntity.class, player.getBoundingBox().inflate(128.0)).isEmpty()) {
			serverPlayer.sendSystemMessage(Component.translatable("voidguillotine.sigil.exists"));
			return InteractionResult.FAIL;
		}

		// Spawn a few blocks ahead, or on the player if that spot is over the void.
		double x = player.getX() + player.getLookAngle().x * 6.0;
		double z = player.getZ() + player.getLookAngle().z * 6.0;
		int ground = server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
		if (ground <= server.getMinY() || Math.abs(ground - player.getY()) > 12) {
			x = player.getX();
			z = player.getZ();
			ground = (int) Math.ceil(player.getY());
		}

		VoidExecutionerEntity boss = new VoidExecutionerEntity(ModContent.EXECUTIONER, server);
		boss.setPos(x, ground, z);
		server.addFreshEntity(boss);
		server.playSound(null, x, ground, z, ModContent.OVERLOAD, boss.getSoundSource(), 3.0F, 0.6F);

		ItemStack stack = player.getItemInHand(hand);
		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}
}

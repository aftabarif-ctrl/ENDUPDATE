package dev.voidguillotine;

import java.util.List;
import java.util.function.Function;

import com.mojang.serialization.Codec;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ModContent {
	public static final DataComponentType<Long> OVERLOAD_UNTIL = time("overload_until");
	public static final DataComponentType<Long> AWAY_UNTIL = time("away_until");
	public static final DataComponentType<Long> RETURNED_AT = time("returned_at");

	public static final Item GUILLOTINE = item("void_guillotine", VoidGuillotineItem::new, new Item.Properties()
			.stacksTo(1).fireResistant().rarity(Rarity.EPIC).enchantable(15)
			.component(DataComponents.LORE, new ItemLore(List.of(
					Component.translatable("item.voidguillotine.lore1"),
					Component.translatable("item.voidguillotine.lore2")))));
	public static final Item BLADE = item("void_blade", Item::new, new Item.Properties().stacksTo(1));

	public static final ResourceKey<EntityType<?>> BLADE_KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, VoidGuillotine.id("void_blade"));
	public static final EntityType<VoidBladeEntity> BLADE_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, BLADE_KEY,
			EntityType.Builder.<VoidBladeEntity>of(VoidBladeEntity::new, MobCategory.MISC)
					.sized(1.4F, 0.5F).clientTrackingRange(8).updateInterval(1).noSave().noSummon().build(BLADE_KEY));

	public static final SoundEvent THROW = sound("throw");
	public static final SoundEvent IMPACT = sound("impact");
	public static final SoundEvent CATCH = sound("catch");
	public static final SoundEvent OVERLOAD = sound("overload");
	public static final SoundEvent POWERDOWN = sound("powerdown");
	public static final SoundEvent HUM = sound("hum");

	public static final Item SIGIL = item("void_sigil", VoidSigilItem::new,
			new Item.Properties().stacksTo(16).rarity(Rarity.RARE));

	public static final ResourceKey<Enchantment> EVENT_HORIZON =
			ResourceKey.create(Registries.ENCHANTMENT, VoidGuillotine.id("event_horizon"));

	public static final ResourceKey<EntityType<?>> EXECUTIONER_KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, VoidGuillotine.id("void_executioner"));
	public static final EntityType<VoidExecutionerEntity> EXECUTIONER = Registry.register(BuiltInRegistries.ENTITY_TYPE, EXECUTIONER_KEY,
			EntityType.Builder.<VoidExecutionerEntity>of(VoidExecutionerEntity::new, MobCategory.MONSTER)
					.sized(0.7F, 2.4F).fireImmune().clientTrackingRange(10).build(EXECUTIONER_KEY));

	private static DataComponentType<Long> time(String name) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, VoidGuillotine.id(name),
				DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, VoidGuillotine.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	private static SoundEvent sound(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, VoidGuillotine.id(name),
				SoundEvent.createVariableRangeEvent(VoidGuillotine.id(name)));
	}

	public static void init() {
		// Loading this class performs the registrations above.
	}
}

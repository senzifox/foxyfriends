package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class FoxInventory {
	public static final Supplier<MenuType<FoxMenu>> MENU = LoaderPlatform.INSTANCE.register(
		BuiltInRegistries.MENU,
		FoxyFriends.id("fox"),
		() -> new ExtendedMenuType<>(FoxInventory::createClientMenu, ByteBufCodecs.VAR_INT)
	);
	private static final double REACH_TOLERANCE = 3.0;

	private FoxInventory() {
	}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(OpenFoxInventoryPayload.TYPE, OpenFoxInventoryPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(OpenFoxInventoryPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			if (player.level().getEntity(payload.entityId()) instanceof Fox fox) {
				open(player, fox);
			}
		});
	}

	public static void open(ServerPlayer player, Fox fox) {
		if (canOpen(player, fox)) {
			player.openMenu(new Provider(fox));
		}
	}

	public static boolean canOpen(Player player, Fox fox) {
		return !player.isSpectator()
			&& fox.isAlive()
			&& FoxOwnership.isOwnedBy(fox, player)
			&& player.isWithinEntityInteractionRange(fox, REACH_TOLERANCE);
	}

	public static Component title(Fox fox) {
		Component name = fox.getCustomName();
		return name != null ? name : Component.translatable("container.foxyfriends.fox");
	}

	private static FoxMenu createClientMenu(int containerId, Inventory inventory, Integer foxId) {
		Fox fox = inventory.player.level().getEntity(foxId) instanceof Fox found ? found : new Fox(EntityTypes.FOX, inventory.player.level());
		return new FoxMenu(containerId, inventory, fox, new SimpleContainer(FoxSaddlebags.SLOTS));
	}

	private record Provider(Fox fox) implements ExtendedMenuProvider<Integer> {
		@Override
		public Integer getScreenOpeningData(ServerPlayer player) {
			return fox.getId();
		}

		@Override
		public Component getDisplayName() {
			return title(fox);
		}

		@Override
		public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
			return new FoxMenu(containerId, inventory, fox);
		}
	}
}

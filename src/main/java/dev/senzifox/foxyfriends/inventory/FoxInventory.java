package dev.senzifox.foxyfriends.inventory;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import dev.senzifox.foxyfriends.taming.FoxOwnership;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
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
		() -> LoaderPlatform.INSTANCE.createEntityMenuType(FoxInventory::createClientMenu)
	);
	private static final double REACH_TOLERANCE = 3.0;

	private FoxInventory() {
	}

	public static void init() {
		LoaderPlatform.INSTANCE.registerServerboundPayload(OpenFoxInventoryPayload.TYPE, OpenFoxInventoryPayload.STREAM_CODEC, (payload, player) -> {
			if (player.level().getEntity(payload.entityId()) instanceof Fox fox) {
				open(player, fox);
			}
		});
	}

	public static void open(ServerPlayer player, Fox fox) {
		if (canOpen(player, fox)) {
			LoaderPlatform.INSTANCE.openEntityMenu(player, new Provider(fox), fox);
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

	private static FoxMenu createClientMenu(int containerId, Inventory inventory, int foxId) {
		Fox fox = inventory.player.level().getEntity(foxId) instanceof Fox found ? found : new Fox(EntityTypes.FOX, inventory.player.level());
		return new FoxMenu(containerId, inventory, fox, new SimpleContainer(FoxSaddlebags.SLOTS));
	}

	private record Provider(Fox fox) implements MenuProvider {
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

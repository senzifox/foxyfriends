package dev.senzifox.foxyfriends.client.platform;

import dev.senzifox.foxyfriends.client.platform.fabric.FabricClientLoaderPlatform;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.animal.fox.FoxModel;
import net.minecraft.client.renderer.entity.FoxRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public interface ClientLoaderPlatform {
	ClientLoaderPlatform INSTANCE = new FabricClientLoaderPlatform();

	void onClientTickStart(Consumer<Minecraft> listener);

	void onClientTickEnd(Consumer<Minecraft> listener);

	void onDisconnect(Runnable listener);

	<P extends CustomPacketPayload> void onPayload(CustomPacketPayload.Type<P> type, Consumer<P> handler);

	void sendToServer(CustomPacketPayload payload);

	void answerVersionCheck(Identifier channel, String version);

	void addFoxRenderLayer(Function<FoxRenderer, RenderLayer<FoxRenderState, FoxModel>> factory);

	<M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerMenuScreen(Supplier<MenuType<M>> menu, MenuScreenFactory<M, S> factory);

	void addBuiltinResourcePack(Identifier id, Component title);

	@FunctionalInterface
	interface MenuScreenFactory<M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> {
		S create(M menu, Inventory inventory, Component title);
	}
}

package dev.senzifox.foxyfriends.client.platform.fabric;

import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.client.platform.ClientLoaderPlatform;
import dev.senzifox.foxyfriends.platform.fabric.FabricVersionQuery;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
*///?}
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.animal.fox.FoxModel;
import net.minecraft.client.renderer.entity.FoxRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
//? if >=26.4 {
/*import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if >=26.4 {
/*import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class FabricClientLoaderPlatform implements ClientLoaderPlatform {
	@Override
	public void onClientTickStart(Consumer<Minecraft> listener) {
		ClientTickEvents.START_CLIENT_TICK.register(listener::accept);
	}

	@Override
	public void onClientTickEnd(Consumer<Minecraft> listener) {
		ClientTickEvents.END_CLIENT_TICK.register(listener::accept);
	}

	@Override
	public void onDisconnect(Runnable listener) {
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> listener.run());
	}

	@Override
	public <P extends CustomPacketPayload> void onPayload(CustomPacketPayload.Type<P> type, Consumer<P> handler) {
		ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload));
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload);
	}

	@Override
	public void answerVersionCheck(Identifier channel, String version) {
		ClientLoginNetworking.registerGlobalReceiver(channel, (client, listener, buf, callbacks) -> CompletableFuture.completedFuture(FabricVersionQuery.write(version)));
	}

	@Override
	public void addFoxRenderLayer(Function<FoxRenderer, RenderLayer<FoxRenderState, FoxModel>> factory) {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof FoxRenderer foxRenderer) {
				registrationHelper.register(factory.apply(foxRenderer));
			}
		});
	}

	@Override
	public <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerMenuScreen(Supplier<MenuType<M>> menu, MenuScreenFactory<M, S> factory) {
		//? if >=26.4 {
		/*MenuScreens.ScreenConstructor<M, S> constructor = factory::create;
		Registry.register(BuiltInClientRegistries.MENU_SCREEN, ResourceKey.create(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(menu.get())), constructor);
		*///?} else {
		MenuScreens.register(menu.get(), factory::create);
		//?}
	}

	@Override
	public void addBuiltinResourcePack(Identifier id, Component title) {
		ResourceLoader.registerBuiltinPack(id, FabricLoader.getInstance().getModContainer(FoxyFriends.MOD_ID).orElseThrow(), title, PackActivationType.DEFAULT_ENABLED);
	}
}

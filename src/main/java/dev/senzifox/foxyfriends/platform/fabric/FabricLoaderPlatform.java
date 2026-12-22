package dev.senzifox.foxyfriends.platform.fabric;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.platform.FoxAttachment;
import dev.senzifox.foxyfriends.platform.LoaderPlatform;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
//? if <26.3 {
/*import net.minecraft.world.level.biome.MobSpawnSettings;
*///?}
import org.jspecify.annotations.Nullable;

public final class FabricLoaderPlatform implements LoaderPlatform {
	@Override
	public String modVersion() {
		return modContainer().getMetadata().getVersion().getFriendlyString();
	}

	@Override
	public Path configDirectory() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public <T, V extends T> Supplier<V> register(Registry<T> registry, Identifier id, Supplier<V> factory) {
		V value = Registry.register(registry, id, factory.get());
		return () -> value;
	}

	@Override
	public void runAfterRegistration(Runnable action) {
		action.run();
	}

	@Override
	public <T> FoxAttachment<T> createAttachment(Identifier id, @Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
		AttachmentType<T> type = AttachmentRegistry.create(id, builder -> {
			if (codec != null) {
				builder.persistent(codec);
			}
			if (streamCodec != null) {
				builder.syncWith(streamCodec, AttachmentSyncPredicate.all());
			}
		});
		return new FabricFoxAttachment<>(type);
	}

	@Override
	public <P extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<P> type, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, BiConsumer<P, ServerPlayer> handler) {
		PayloadTypeRegistry.serverboundPlay().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload, context.player()));
	}

	@Override
	public <P extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<P> type, StreamCodec<? super RegistryFriendlyByteBuf, P> codec) {
		PayloadTypeRegistry.clientboundPlay().register(type, codec);
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
	}

	@Override
	public void sendToPlayersTracking(Entity entity, CustomPacketPayload payload) {
		PlayerLookup.tracking(entity).forEach(player -> ServerPlayNetworking.send(player, payload));
	}

	@Override
	public void requireMatchingClientVersion(Identifier channel, String version, Function<@Nullable String, Component> mismatchMessage) {
		ServerLoginConnectionEvents.QUERY_START.register((listener, server, sender, synchronizer) -> sender.sendPacket(channel, FabricVersionQuery.write(version)));
		ServerLoginNetworking.registerGlobalReceiver(channel, (server, listener, understood, buf, synchronizer, responseSender) -> {
			String clientVersion = understood ? buf.readUtf() : null;
			if (!version.equals(clientVersion)) {
				listener.disconnect(mismatchMessage.apply(clientVersion));
			}
		});
	}

	@Override
	public <M extends AbstractContainerMenu> MenuType<M> createEntityMenuType(EntityMenuFactory<M> factory) {
		return new ExtendedMenuType<>(factory::create, ByteBufCodecs.VAR_INT);
	}

	@Override
	public void openEntityMenu(ServerPlayer player, MenuProvider provider, Entity entity) {
		player.openMenu(new EntityMenuProvider(provider, entity.getId()));
	}

	@Override
	public void onServerStarting(Runnable listener) {
		ServerLifecycleEvents.SERVER_STARTING.register(server -> listener.run());
	}

	@Override
	public void onRegisterCommands(Consumer<CommandDispatcher<CommandSourceStack>> listener) {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> listener.accept(dispatcher));
	}

	@Override
	public void onEntityLoaded(Consumer<Entity> listener) {
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> listener.accept(entity));
	}

	@Override
	public void onEntityChangedLevel(BiConsumer<Entity, ServerLevel> listener) {
		ServerEntityLevelChangeEvents.AFTER_ENTITY_CHANGE_LEVEL.register((original, copy, origin, destination) -> listener.accept(copy, destination));
	}

	@Override
	public void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener) {
		ServerLivingEntityEvents.AFTER_DEATH.register(listener::accept);
	}

	@Override
	public void onPlayerInteractWithEntity(EntityInteractionListener listener) {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> listener.interact(player, entity, hand));
	}

	@Override
	public void onLootGenerated(LootListener listener) {
		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> table.unwrapKey()
			.ifPresent(key -> listener.modify(key.identifier(), context, drops)));
	}

	@Override
	public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Item anchor, List<Supplier<Item>> items) {
		CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.insertAfter(
			anchor,
			items.stream().map(Supplier::get).toArray(ItemLike[]::new)
		));
	}

	@Override
	public void addBuiltinDataPack(Identifier id, Component title) {
		ResourceLoader.registerBuiltinPack(id, modContainer(), title, PackActivationType.DEFAULT_ENABLED);
	}

	@Override
	public void addSpawns(Identifier id, Predicate<Holder<Biome>> biomes, EntityType<?> type, int weight, int minGroup, int maxGroup) {
		BiomeModifications.create(id).add(
			ModificationPhase.ADDITIONS,
			context -> biomes.test(context.getBiomeHolder()),
			//? if >=26.3 {
			context -> context.getMobSpawnSettings().addSpawn(type, weight, minGroup, maxGroup)
			//?} else {
			/*context -> context.getMobSpawnSettings().addSpawn(type.getCategory(), new MobSpawnSettings.SpawnerData(type, minGroup, maxGroup), weight)
			*///?}
		);
	}

	private static ModContainer modContainer() {
		return FabricLoader.getInstance().getModContainer(FoxyFriends.MOD_ID).orElseThrow();
	}

	private record EntityMenuProvider(MenuProvider delegate, int entityId) implements ExtendedMenuProvider<Integer> {
		@Override
		public Integer getScreenOpeningData(ServerPlayer player) {
			return entityId;
		}

		@Override
		public Component getDisplayName() {
			return delegate.getDisplayName();
		}

		@Override
		public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
			return delegate.createMenu(containerId, inventory, player);
		}
	}
}

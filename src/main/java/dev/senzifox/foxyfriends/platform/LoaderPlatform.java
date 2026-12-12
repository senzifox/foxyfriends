package dev.senzifox.foxyfriends.platform;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.Codec;
import dev.senzifox.foxyfriends.platform.fabric.FabricLoaderPlatform;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jspecify.annotations.Nullable;

public interface LoaderPlatform {
	LoaderPlatform INSTANCE = new FabricLoaderPlatform();

	String modVersion();

	Path configDirectory();

	<T, V extends T> Supplier<V> register(Registry<T> registry, Identifier id, Supplier<V> factory);

	void runAfterRegistration(Runnable action);

	<T> FoxAttachment<T> createAttachment(Identifier id, @Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec);

	<P extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<P> type, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, BiConsumer<P, ServerPlayer> handler);

	<P extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<P> type, StreamCodec<? super RegistryFriendlyByteBuf, P> codec);

	void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

	void sendToPlayersTracking(Entity entity, CustomPacketPayload payload);

	void requireMatchingClientVersion(Identifier channel, String version, Function<@Nullable String, Component> mismatchMessage);

	<M extends AbstractContainerMenu> MenuType<M> createEntityMenuType(EntityMenuFactory<M> factory);

	void openEntityMenu(ServerPlayer player, MenuProvider provider, Entity entity);

	void onServerStarting(Runnable listener);

	void onRegisterCommands(Consumer<CommandDispatcher<CommandSourceStack>> listener);

	void onEntityLoaded(Consumer<Entity> listener);

	void onEntityChangedLevel(BiConsumer<Entity, ServerLevel> listener);

	void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener);

	void onPlayerInteractWithEntity(EntityInteractionListener listener);

	void onLootGenerated(LootListener listener);

	void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Item anchor, List<Supplier<Item>> items);

	void addBuiltinDataPack(Identifier id, Component title);

	void addSpawns(Identifier id, Predicate<Holder<Biome>> biomes, EntityType<?> type, int weight, int minGroup, int maxGroup);

	@FunctionalInterface
	interface EntityMenuFactory<M extends AbstractContainerMenu> {
		M create(int containerId, Inventory inventory, int entityId);
	}

	@FunctionalInterface
	interface EntityInteractionListener {
		InteractionResult interact(Player player, Entity entity, InteractionHand hand);
	}

	@FunctionalInterface
	interface LootListener {
		void modify(Identifier tableId, LootContext context, List<ItemStack> drops);
	}
}

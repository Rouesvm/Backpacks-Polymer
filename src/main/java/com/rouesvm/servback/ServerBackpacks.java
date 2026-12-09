package com.rouesvm.servback;

import com.mojang.authlib.GameProfile;
import com.rouesvm.servback.compat.geyser.BackpackGeyser;
import com.rouesvm.servback.compat.trinkets.BackpackTrinket;
import com.rouesvm.servback.content.commands.BackpackCommands;
import com.rouesvm.servback.registry.BackpackDataComponentTypes;
import com.rouesvm.servback.registry.BackpackPersistentDataAttachmentRegistry;
import com.rouesvm.servback.registry.BackpackRecipeRegistry;
import com.rouesvm.servback.registry.BackpackUpgradeRegistry;
import com.rouesvm.servback.registry.block.BackpackBlockEntityRegistry;
import com.rouesvm.servback.registry.block.BackpackBlockRegistry;
import com.rouesvm.servback.registry.item.BackpackItemGroup;
import com.rouesvm.servback.registry.item.BackpackItemJsonRegistry;
import com.rouesvm.servback.registry.item.BackpackItemRegistry;
import com.rouesvm.servback.technical.config.BackpackItemConfiguration;
import com.rouesvm.servback.technical.config.Configuration;
import com.rouesvm.servback.technical.manager.BackpackManager;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.Enchantment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.UUID;

public class ServerBackpacks implements ModInitializer {
	public static final String MOD_ID = "serverbackpacks";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceKey<Enchantment> CAPACITY = ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(MOD_ID, "capacity"));

	private static final Set<UUID> BEDROCK_PLAYERS = new ObjectOpenHashSet<>();
	public static final GameProfile NIL = new GameProfile(UUIDUtil.createOfflinePlayerUUID("nil"), "nil");

	public static boolean hasGeyserLoaded;
	public static boolean hasTrinketLoaded;
	public static boolean isDevEnvironment;

	@Override
	public void onInitialize() {
		isDevEnvironment = FabricLoader.getInstance().isDevelopmentEnvironment();

		hasTrinketLoaded = FabricLoader.getInstance().isModLoaded("trinkets");
		hasGeyserLoaded = FabricLoader.getInstance().isModLoaded("geyser-fabric");

		PolymerResourcePackUtils.addModAssets(MOD_ID);
		PolymerResourcePackUtils.markAsRequired();

		Configuration.initialize();
        BackpackItemConfiguration.initialize();

		BackpackDataComponentTypes.initialize();

		BackpackBlockEntityRegistry.initialize();
		BackpackBlockRegistry.initialize();

		BackpackItemJsonRegistry.initialize();
		BackpackItemRegistry.initialize();
		BackpackItemGroup.initialize();

		BackpackCommands.initialize();
		BackpackPersistentDataAttachmentRegistry.initialize();

		BackpackRecipeRegistry.initialize();
		BackpackUpgradeRegistry.initialize();

		if (hasGeyserLoaded) BackpackGeyser.initialize();
		if (hasTrinketLoaded) BackpackTrinket.initialize();

		serverEvents();
	}

	private static void serverEvents() {
		ServerPlayConnectionEvents.JOIN.register((serverPlayNetworkHandler, a, b) -> {
			ServerPlayer player = serverPlayNetworkHandler.getPlayer();
			if (!BEDROCK_PLAYERS.contains(player.getUUID()) && isBedrock(player)) BEDROCK_PLAYERS.add(player.getUUID());
		});

		ServerPlayConnectionEvents.DISCONNECT.register((serverPlayNetworkHandler, a) ->
				BEDROCK_PLAYERS.remove(serverPlayNetworkHandler.getPlayer().getUUID()));

		ServerLifecycleEvents.SERVER_STARTING.register(BackpackManager::initialize);
		ServerLifecycleEvents.SERVER_STARTED.register(_ -> BackpackManager.loadOnServerStarted());

		ServerLifecycleEvents.SERVER_STOPPING.register((_) -> BackpackManager.backupSaveLog());
		ServerLifecycleEvents.SERVER_STOPPED.register(BackpackManager::destroy);

		ServerLifecycleEvents.BEFORE_SAVE.register((_, _, _) -> BackpackManager.createBackupAndSave());

		backupEvents();
	}

	private static void backupEvents() {
		ServerPlayerEvents.LEAVE.register((p0) -> BackpackManager.createBackupAndSave());
	}

	public static boolean isBedrock(ServerPlayer player) {
		return hasGeyserLoaded && BackpackGeyser.isPlayerOnBedrock(player);
	}

	public static boolean isBedrock(UUID player) {
		return hasGeyserLoaded && player != null && ServerBackpacks.BEDROCK_PLAYERS.contains(player);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}

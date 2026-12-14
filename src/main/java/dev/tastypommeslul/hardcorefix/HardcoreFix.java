package dev.tastypommeslul.hardcorefix;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.tastypommeslul.hardcorefix.mixin.DedicatedServerAccessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class HardcoreFix implements ModInitializer {
	public static final String MOD_ID = "hardcorefix";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static HardcoreFixConfig config;

	@Override
	public void onInitialize() {
		config = new HardcoreFixConfig();
		loadConfig();
		ServerPlayerEvents.AFTER_RESPAWN.register((_, newPlayer, alive) -> {
			if (config.hardcoreAction != HardcoreFixConfig.HardcoreAction.SPECTATOR) return;
			MinecraftServer server = newPlayer.level().getServer();
			if (server instanceof DedicatedServer dedicatedServer) {
				boolean hardcore = ((DedicatedServerAccessor) dedicatedServer).settings().getProperties().hardcore;
				if (!alive && hardcore) {
					newPlayer.setGameMode(GameType.SPECTATOR);
				}
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, _) -> {
			if (!(entity instanceof ServerPlayer player)) return;
			MinecraftServer server = player.level().getServer();
			if (server instanceof DedicatedServer dedicatedServer) {
				if (config.hardcoreAction == HardcoreFixConfig.HardcoreAction.BAN && ((DedicatedServerAccessor) dedicatedServer).settings().getProperties().hardcore) {
					UserBanList bans = dedicatedServer.getPlayerList().getBans();
					NameAndId id = player.nameAndId();
					if (!bans.isBanned(id)) {
						bans.add(new UserBanListEntry(id, null, "HardcoreFix", null, "Died in Hardcore"));
					}
					player.connection.disconnect(Component.literal(config.deathBanMessage));
				}
			}
		});
	}
	private static final Path FILE = Paths.get("config", "hardcorefix.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static void loadConfig() {
		try {
			if (Files.notExists(FILE)) {
				saveConfig();
				return;
			}
			try (Reader r = Files.newBufferedReader(FILE)) {
				config = GSON.fromJson(r, HardcoreFixConfig.class);
			}
		} catch (Exception e) {
			LOGGER.error("Failed to load config: {}", e.getMessage());
		}
	}

	public static void saveConfig() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer w = Files.newBufferedWriter(FILE)) {
				GSON.toJson(config, w);
			}
		} catch (Exception e) {
			LOGGER.error("Failed to save config: {}", e.getMessage());
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}

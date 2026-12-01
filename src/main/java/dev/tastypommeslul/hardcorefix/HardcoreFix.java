package dev.tastypommeslul.hardcorefix;

import dev.tastypommeslul.hardcorefix.mixin.DedicatedServerAccessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HardcoreFix implements ModInitializer {
	public static final String MOD_ID = "hardcorefix";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			MinecraftServer server = newPlayer.level().getServer();
			if (server instanceof DedicatedServer dedicatedServer) {
				boolean hardcore = ((DedicatedServerAccessor) dedicatedServer).settings().getProperties().hardcore;
				if (!alive && hardcore) {
					newPlayer.setGameMode(GameType.SPECTATOR);
				}
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}

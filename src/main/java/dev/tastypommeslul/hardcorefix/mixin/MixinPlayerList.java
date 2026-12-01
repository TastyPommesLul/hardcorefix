package dev.tastypommeslul.hardcorefix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerList.class)
public abstract class MixinPlayerList {
    @Shadow @Final private MinecraftServer server;

    @ModifyExpressionValue(
            method = "placeNewPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelData;isHardcore()Z")
    )
    public boolean hardcorefix$hardcoreHearts(boolean original) {
        if (server instanceof DedicatedServer dedicatedServer) {
            return ((DedicatedServerAccessor) dedicatedServer).settings().getProperties().hardcore;
        }
        return original;
    }
}

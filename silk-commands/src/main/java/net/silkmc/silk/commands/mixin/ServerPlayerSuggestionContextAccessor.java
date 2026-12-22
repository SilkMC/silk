package net.silkmc.silk.commands.mixin;

import net.minecraft.commands.ServerPlayerSuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerPlayerSuggestionContext.class)
public interface ServerPlayerSuggestionContextAccessor {

    @Accessor("serverPlayer")
    ServerPlayer silk$getServerPlayer();
}

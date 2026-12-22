package net.silkmc.silk.commands.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CommandBox.class)
public interface CommandBoxAccessor<C extends ParseContext> {

    @Accessor("dispatcher")
    CommandDispatcher<C> silk$getDispatcher();

    @Invoker("runWithParseContext")
    static void silk$runWithParseContext(Runnable action, ParseContext context) {
        throw new AssertionError("mixin");
    }
}

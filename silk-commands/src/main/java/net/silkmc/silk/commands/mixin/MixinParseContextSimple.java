package net.silkmc.silk.commands.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.silkmc.silk.commands.internal.ParseContextSourceHolder;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ParseContext.Simple.class)
public class MixinParseContextSimple implements ParseContextSourceHolder {

    @Unique
    private @Nullable CommandSourceStack silk$source;

    @Override
    public @Nullable CommandSourceStack silk$getSource() {
        return silk$source;
    }

    @Override
    public void silk$setSource(@Nullable CommandSourceStack source) {
        this.silk$source = source;
    }
}

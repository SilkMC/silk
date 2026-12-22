package net.silkmc.silk.commands.mixin;

import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandBox;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.silkmc.silk.commands.internal.SilkCommandRequirement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

/**
 * Since 26.4, Minecraft only accepts permission checks as requirements of
 * command nodes. Allow the requirements of silk commands as well.
 */
@Mixin(CommandBox.class)
public class MixinCommandBox {

    @Inject(
        method = "canNodeRun",
        at = @At(value = "INVOKE", target = "Ljava/lang/UnsupportedOperationException;<init>(Ljava/lang/String;)V"),
        cancellable = true
    )
    private static void onCanNodeRun(CommandNode<? extends PermissionSetSupplier> node, PermissionSetSupplier context, CallbackInfoReturnable<Boolean> cir) {
        if (node.getRequirement() instanceof SilkCommandRequirement<?> requirement) {
            cir.setReturnValue(requirement.<PermissionSetSupplier>cast().test(context));
        }
    }

    @Inject(
        method = "convertNodePermissionCheck",
        at = @At(value = "INVOKE", target = "Ljava/lang/UnsupportedOperationException;<init>(Ljava/lang/String;)V"),
        cancellable = true
    )
    private static void onConvertNodePermissionCheck(Predicate<? extends PermissionSetSupplier> original, CallbackInfoReturnable<Predicate<?>> cir) {
        if (original instanceof SilkCommandRequirement<?> requirement) {
            cir.setReturnValue(requirement.cast());
        }
    }
}

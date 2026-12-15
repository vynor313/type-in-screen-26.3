package com.typeinscreen.mod.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.typeinscreen.mod.TypeInScreenMod;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class CommandsMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void onInit(Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo ci) {
        Commands self = (Commands) (Object) this;
        CommandDispatcher<CommandSourceStack> dispatcher = self.getDispatcher();
        TypeInScreenMod.registerCommand(dispatcher);
    }
}

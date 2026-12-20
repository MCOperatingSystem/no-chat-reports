package net.kinggregv.ncr.mixin;

import net.kinggregv.ncr.Config;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Players who don't sign their chat aren't kicked, whatever enforce-secure-profile says. */
@Mixin(DedicatedServer.class)
abstract class DedicatedServerMixin {
	@Inject(method = "enforceSecureProfile", at = @At("HEAD"), cancellable = true)
	private void ncr$dontEnforce(CallbackInfoReturnable<Boolean> cir) {
		if (Config.get().serverStripsChat) cir.setReturnValue(false);
	}
}

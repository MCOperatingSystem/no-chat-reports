package net.kinggregv.ncr.client.mixin;

import net.kinggregv.ncr.Config;
import net.kinggregv.ncr.client.NcrClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.world.entity.player.ProfileKeyPair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * No chat session is set up with the server (setKeyPair is skipped), so the message encoder stays
 * UNSIGNED and chat and commands go out without signatures. On a server that demands signed chat,
 * the message is held back and the player is asked first instead of being kicked.
 */
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
	@Inject(method = "handleLogin", at = @At("HEAD"))
	private void ncr$login(ClientboundLoginPacket packet, CallbackInfo ci) {
		NcrClient.heldKeyPair = null;
		if (Config.get().hideInsecureToast) ((ClientCommonPacketListenerAccessor) this).ncr$setSeenInsecureChatWarning(true);
	}

	@Inject(method = "setKeyPair", at = @At("HEAD"), cancellable = true)
	private void ncr$dontSign(ProfileKeyPair keyPair, CallbackInfo ci) {
		if (!NcrClient.signing((ClientPacketListener) (Object) this)) {
			NcrClient.heldKeyPair = keyPair;
			ci.cancel();
		}
	}

	@Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
	private void ncr$chat(String content, CallbackInfo ci) {
		ClientPacketListener self = (ClientPacketListener) (Object) this;
		if (NcrClient.holdBack(self, () -> self.sendChat(content))) ci.cancel();
	}

	@Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
	private void ncr$command(String command, CallbackInfo ci) {
		ClientPacketListener self = (ClientPacketListener) (Object) this;
		if (!NcrClient.needsSignature(self, command)) return;
		if (NcrClient.holdBack(self, () -> self.sendCommand(command))) ci.cancel();
	}
}

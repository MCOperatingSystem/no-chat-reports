package net.kinggregv.ncr.mixin;

import net.kinggregv.ncr.Config;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Player chat goes out as a system message with the same look (the chat type's decoration,
 * e.g. "<name> message"), so it carries no signature and can't be reported.
 */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
	@Shadow
	private boolean acceptsChatMessages() {
		throw new AssertionError();
	}

	@Shadow
	public abstract void sendSystemMessage(Component message, boolean overlay);

	@Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
	private void ncr$sendUnsigned(OutgoingChatMessage message, boolean filtered, ChatType.Bound chatType, CallbackInfo ci) {
		if (!(message instanceof OutgoingChatMessage.Player player) || !Config.get().serverStripsChat) return;
		ci.cancel();
		if (!acceptsChatMessages()) return;
		PlayerChatMessage shown = player.message().filter(filtered);
		if (shown.isFullyFiltered()) return;
		sendSystemMessage(chatType.decorate(shown.decoratedContent()), false);
	}
}

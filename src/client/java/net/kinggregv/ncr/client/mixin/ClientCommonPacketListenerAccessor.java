package net.kinggregv.ncr.client.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientCommonPacketListenerImpl.class)
public interface ClientCommonPacketListenerAccessor {
	@Accessor("seenInsecureChatWarning")
	void ncr$setSeenInsecureChatWarning(boolean seen);
}

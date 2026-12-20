package net.kinggregv.ncr.client.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.ProfileKeyPair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientPacketListener.class)
public interface ClientPacketListenerAccessor {
	@Invoker("enforcesSecureChat")
	boolean ncr$enforcesSecureChat();

	@Invoker("setKeyPair")
	void ncr$setKeyPair(ProfileKeyPair keyPair);
}

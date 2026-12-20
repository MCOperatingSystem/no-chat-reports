package net.kinggregv.ncr.client;

import net.fabricmc.api.ClientModInitializer;
import net.kinggregv.ncr.Config;
import net.kinggregv.ncr.client.mixin.ClientPacketListenerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.ProfileKeyPair;

/** No Chat Reports, client side: see ClientPacketListenerMixin. */
public final class NcrClient implements ClientModInitializer {
	/** The chat key Mojang gave us for this connection, kept unused until signing is allowed. */
	public static volatile ProfileKeyPair heldKeyPair;

	@Override
	public void onInitializeClient() {
		Config.get();
		if (Boolean.getBoolean("ncr.smoketest")) SmokeTest.register();
	}

	public static String serverKey(ClientPacketListener listener) {
		ServerData data = listener.getServerData();
		return data == null ? "" : Config.key(data.ip);
	}

	/** Whether chat is signed on this connection. */
	public static boolean signing(ClientPacketListener listener) {
		Config c = Config.get();
		return !c.stripSignatures || c.signOnServers.contains(serverKey(listener));
	}

	/**
	 * True when the message must not go out now: the server only takes signed chat and the player
	 * hasn't allowed signing there. Asks them; if they say yes, signing starts and {@code resend} runs.
	 */
	public static boolean holdBack(ClientPacketListener listener, Runnable resend) {
		if (signing(listener) || !((ClientPacketListenerAccessor) listener).ncr$enforcesSecureChat()) return false;
		Minecraft mc = Minecraft.getInstance();
		String key = serverKey(listener);
		mc.execute(() -> {
			Screen before = screen(mc);
			setScreen(mc, new ConfirmScreen(yes -> {
				setScreen(mc, before instanceof net.minecraft.client.gui.screens.ChatScreen ? null : before);
				if (!yes) return;
				Config c = Config.get();
				c.signOnServers.add(key);
				c.save();
				ProfileKeyPair key2 = heldKeyPair;
				if (key2 != null) {
					((ClientPacketListenerAccessor) listener).ncr$setKeyPair(key2);
					resend.run();
				} else {
					listener.prepareKeyPair();
					if (mc.player != null) {
						//? if >=26.1 {
						mc.player.sendSystemMessage(Component.translatable("ncr.wait"));
						//?} else {
						/*mc.player.displayClientMessage(Component.translatable("ncr.wait"), false);
						*///?}
					}
				}
			}, Component.translatable("ncr.warn.title"), Component.translatable("ncr.warn.message", key.isEmpty() ? "This server" : key),
				Component.translatable("ncr.warn.yes"), Component.translatable("ncr.warn.no")));
		});
		return true;
	}

	/** Whether the command has arguments that get signed (/msg, /say, /me, /teammsg). */
	public static boolean needsSignature(ClientPacketListener listener, String command) {
		//? if >=26.4 {
		/*return !listener.commandSuggestions().parse(command, listener.getSuggestionsProvider()).signables().arguments().isEmpty();
		*///?} else {
		return !net.minecraft.network.chat.SignableCommand.of(listener.getCommands().parse(command, listener.getSuggestionsProvider())).arguments().isEmpty();
		//?}
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		//? if >=26.2 {
		mc.gui.setScreen(screen);
		//?} else {
		/*mc.setScreen(screen);
		*///?}
	}

	public static Screen screen(Minecraft mc) {
		//? if >=26.2 {
		return mc.gui.screen();
		//?} else {
		/*return mc.screen;
		*///?}
	}
}

package net.kinggregv.ncr.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.kinggregv.ncr.client.mixin.ClientPacketListenerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Automated in-game check, run with ./gradlew :VERSION:runClient -Psmoketest: opens the settings
 * screen and checks every hook landed in Minecraft's classes, then prints
 * "[ncr smoke test] OK" (or FAILED) and quits.
 */
final class SmokeTest {
	private SmokeTest() {}

	private static int ticks;

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			ticks++;
			if (ticks == 300) {
				NcrClient.setScreen(mc, new NcrScreen(NcrClient.screen(mc)));
			} else if (ticks == 360) {
				String problem;
				try {
					problem = run(mc);
				} catch (Throwable t) {
					t.printStackTrace();
					problem = t.toString();
				}
				System.out.println(problem == null ? "[ncr smoke test] OK" : "[ncr smoke test] FAILED: " + problem);
				System.out.flush();
				Runtime.getRuntime().halt(problem == null ? 0 : 1);
			}
		});
	}

	private static String run(Minecraft mc) throws Exception {
		if (!(NcrClient.screen(mc) instanceof NcrScreen s)) return "settings screen not open";
		s.onClose();
		if (!ClientPacketListenerAccessor.class.isAssignableFrom(ClientPacketListener.class)) return "accessor not applied";
		String[][] hooks = {
			{"net.minecraft.client.multiplayer.ClientPacketListener", "ncr$dontSign", "ncr$chat", "ncr$command", "ncr$login"},
			{"net.minecraft.server.level.ServerPlayer", "ncr$sendUnsigned"},
			{"net.minecraft.server.dedicated.DedicatedServer", "ncr$dontEnforce"},
		};
		for (String[] h : hooks) {
			Method[] methods = Class.forName(h[0]).getDeclaredMethods();
			for (int i = 1; i < h.length; i++) {
				String name = h[i];
				if (Arrays.stream(methods).noneMatch(m -> m.getName().contains(name))) return name + " missing in " + h[0];
			}
		}
		return null;
	}
}

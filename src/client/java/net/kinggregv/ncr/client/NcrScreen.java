package net.kinggregv.ncr.client;

import net.kinggregv.ncr.Config;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** No Chat Reports' settings, from Mod Menu. */
public final class NcrScreen extends Screen {
	private final Screen parent;

	public NcrScreen(Screen parent) {
		super(Component.translatable("ncr.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		Config c = Config.get();
		int w = 310;
		int left = (width - w) / 2;
		int y = Math.max(6, height / 2 - 95);
		int titleWidth = font.width(getTitle());
		addRenderableWidget(new StringWidget((width - titleWidth) / 2, y, titleWidth, 12, getTitle(), font));
		y += 18;
		y = toggle(left, y, w, "stripSignatures", c.stripSignatures, v -> c.stripSignatures = v);
		y = toggle(left, y, w, "hideInsecureToast", c.hideInsecureToast, v -> c.hideInsecureToast = v);
		y = toggle(left, y, w, "serverStripsChat", c.serverStripsChat, v -> c.serverStripsChat = v);

		Component servers = Component.translatable("ncr.signedServers",
			c.signOnServers.isEmpty() ? "-" : String.join(", ", c.signOnServers));
		addRenderableWidget(new StringWidget(left, y + 4, w, 12, servers, font));
		y += 18;
		Button forget = Button.builder(Component.translatable("ncr.forgetServers"), b -> {
			c.signOnServers.clear();
			c.save();
			rebuildWidgets();
		}).bounds(left, y, w, 20).build();
		forget.active = !c.signOnServers.isEmpty();
		addRenderableWidget(forget);
		y += 26;

		MultiLineTextWidget explain = new MultiLineTextWidget(Component.translatable("ncr.explain"), font);
		explain.setMaxWidth(w);
		explain.setPosition(left, y);
		addRenderableWidget(explain);
		y += 50;
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(left, y, w, 20).build());
	}

	private int toggle(int left, int y, int w, String name, boolean value, Consumer<Boolean> set) {
		addRenderableWidget(CycleButton.onOffBuilder(value)
			.create(left, y, w, 20, Component.translatable("ncr.option." + name), (b, v) -> {
				set.accept(v);
				Config.get().save();
			}));
		return y + 22;
	}

	@Override
	public void onClose() {
		if (minecraft != null) NcrClient.setScreen(minecraft, parent);
	}
}

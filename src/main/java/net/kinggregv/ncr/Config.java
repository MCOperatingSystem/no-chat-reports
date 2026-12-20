package net.kinggregv.ncr;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.TreeSet;

/** config/no-chat-reports.json, shared by the client and server sides. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("no-chat-reports.json");

	/** Client: send chat and commands unsigned (no chat session is set up with the server). */
	public boolean stripSignatures = true;
	/** Client: no "Chat messages can't be verified" toast on servers that don't enforce signing. */
	public boolean hideInsecureToast = true;
	/** Client: servers (address) where the player chose to sign anyway, because they require it. */
	public TreeSet<String> signOnServers = new TreeSet<>();
	/** Server: relay player chat as plain system messages (no signatures) and don't require signed chat. */
	public boolean serverStripsChat = true;

	private static Config instance;

	public static synchronized Config get() {
		if (instance == null) {
			instance = new Config();
			try {
				if (Files.exists(FILE)) {
					Config c = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Config.class);
					if (c != null) instance = c;
				}
			} catch (Exception e) {
				Ncr.LOG.warn("Couldn't read {}, using defaults", FILE, e);
			}
			if (instance.signOnServers == null) instance.signOnServers = new TreeSet<>();
			if (!Files.exists(FILE)) instance.save();
		}
		return instance;
	}

	public synchronized void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
		} catch (Exception e) {
			Ncr.LOG.warn("Couldn't save {}", FILE, e);
		}
	}

	public static String key(String address) {
		return address == null ? "" : address.strip().toLowerCase(Locale.ROOT);
	}
}

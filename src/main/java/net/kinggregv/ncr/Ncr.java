package net.kinggregv.ncr;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** No Chat Reports, server side: see ServerPlayerMixin and DedicatedServerMixin. */
public final class Ncr implements ModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("no-chat-reports");

	@Override
	public void onInitialize() {
		if (Config.get().serverStripsChat) LOG.info("Player chat is relayed unsigned, so it can't be reported");
	}
}

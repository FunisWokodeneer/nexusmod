package com.nexus.server.geyser;

import com.nexus.server.NexusServer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/**
 * Geyser Integration for Nexus Server.
 * Handles cross-platform support between Java and Bedrock Edition.
 * 
 * Note: This is optional. Geyser can also be installed as a separate mod/plugin.
 * This class allows integration if Geyser-Fabric is available.
 */
public class GeyserIntegration {

	public static void initializeGeyser() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			NexusServer.LOGGER.info("🌍 Checking for Geyser availability...");
			
			try {
				// Try to load Geyser if available
				checkGeyserStatus();
				NexusServer.LOGGER.info("✅ Geyser cross-platform support is available!");
				NexusServer.LOGGER.info("   📱 Bedrock players connect to the port set in Geyser's config.yml");
			} catch (ClassNotFoundException e) {
				NexusServer.LOGGER.info("ℹ️  Geyser not found. Cross-platform support disabled.");
				NexusServer.LOGGER.info("   💡 To enable: install Geyser (Fabric) and Floodgate (Fabric)");
			}
		});
	}

	private static void checkGeyserStatus() throws ClassNotFoundException {
		// Try to find Geyser on the classpath
		Class.forName("org.geysermc.geyser.api.GeyserApi");
	}

	/**
	 * Get Geyser configuration details
	 */
	public static String getGeyserInfo() {
		try {
			checkGeyserStatus();
			return "✅ Geyser is installed\n" +
				   "📱 Bedrock Edition: port is set in Geyser's config.yml\n" +
				   "🌍 Cross-platform: ENABLED";
		} catch (ClassNotFoundException e) {
			return "❌ Geyser not installed\n" +
				   "💡 Install from: https://geysermc.org/";
		}
	}

	/**
	 * Check if Geyser is available
	 */
	public static boolean isGeyserAvailable() {
		try {
			checkGeyserStatus();
			return true;
		} catch (ClassNotFoundException e) {
			return false;
		}
	}
}

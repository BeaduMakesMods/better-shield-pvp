package beadu.mm.client;

import com.google.gson.Gson;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BetterShieldPvPClient implements ClientModInitializer {

	public static KeyBinding toggleKey;
	public static boolean featureEnabled = true;
	public static boolean rightSuppressed = false;

	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("better-shield-pvp.json");
	private static final Gson GSON = new Gson();

	@Override
	public void onInitializeClient() {
		loadConfig();

		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.better-shield-pvp.toggle",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_R,
			new KeyBinding.Category(Identifier.of("better-shield-pvp", "category"))
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.wasPressed()) {
				featureEnabled = !featureEnabled;
				if (!featureEnabled) {
					// Clear suppression so disabled state is fully inert
					rightSuppressed = false;
				}
				saveConfig();
			}
		});

		HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			String text = featureEnabled ? "Shield Drop: ON" : "Shield Drop: OFF";
			int color = featureEnabled ? 0x55FF55 : 0xFF5555;
			int x = (client.getWindow().getScaledWidth() - client.textRenderer.getWidth(text)) / 2;
			drawContext.drawTextWithShadow(client.textRenderer, Text.literal(text), x, 5, color);
		});
	}

	private static void loadConfig() {
		try {
			if (Files.exists(CONFIG_PATH)) {
				Config cfg = GSON.fromJson(Files.readString(CONFIG_PATH), Config.class);
				if (cfg != null) featureEnabled = cfg.enabled;
			}
		} catch (IOException ignored) {}
	}

	public static void saveConfig() {
		try {
			Files.writeString(CONFIG_PATH, GSON.toJson(new Config(featureEnabled)));
		} catch (IOException ignored) {}
	}

	private record Config(boolean enabled) {}
}

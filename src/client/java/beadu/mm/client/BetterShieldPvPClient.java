package beadu.mm.client;

import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BetterShieldPvPClient implements ClientModInitializer {

	public static KeyBinding toggleKey;
	public static KeyBinding configKey;
	public static boolean rightSuppressed = false;

	public static final InputUtil.Key USE_KEY = InputUtil.Type.MOUSE.createFromCode(GLFW.GLFW_MOUSE_BUTTON_RIGHT);

	private static final Text TEXT_ON  = Text.literal("Shield Drop: ON");
	private static final Text TEXT_OFF = Text.literal("Shield Drop: OFF");

	@Override
	public void onInitializeClient() {
		MidnightConfig.init("better-shield-pvp", ModConfig.class);

		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.better-shield-pvp.toggle",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_R,
			new KeyBinding.Category(Identifier.of("better-shield-pvp", "category"))
		));

		configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.better-shield-pvp.config",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_Y,
			new KeyBinding.Category(Identifier.of("better-shield-pvp", "category"))
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.wasPressed()) {
				ModConfig.featureEnabled = !ModConfig.featureEnabled;
				if (!ModConfig.featureEnabled && rightSuppressed) {
					rightSuppressed = false;
					boolean useStillHeld = GLFW.glfwGetMouseButton(
						client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT
					) == GLFW.GLFW_PRESS;
					KeyBinding.setKeyPressed(USE_KEY, useStillHeld);
				}
				MidnightConfig.write("better-shield-pvp");
			}
			while (configKey.wasPressed()) {
				client.setScreen(MidnightConfig.getScreen(client.currentScreen, "better-shield-pvp"));
			}
		});

		HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			drawContext.drawTextWithShadow(
				client.textRenderer,
				ModConfig.featureEnabled ? TEXT_ON : TEXT_OFF,
				5, 5,
				ModConfig.featureEnabled ? 0x55FF55 : 0xFF5555
			);
		});
	}
}

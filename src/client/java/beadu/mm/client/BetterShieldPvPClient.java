package beadu.mm.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BetterShieldPvPClient implements ClientModInitializer {

	public static KeyBinding toggleKey;
	public static boolean featureEnabled = true;
	public static boolean rightPhysicallyHeld = false;
	public static boolean rightSuppressed = false;

	@Override
	public void onInitializeClient() {
		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.better-shield-pvp.toggle",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_R,
			new KeyBinding.Category(Identifier.of("better-shield-pvp", "category"))
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.wasPressed()) {
				featureEnabled = !featureEnabled;
			}
		});
	}
}

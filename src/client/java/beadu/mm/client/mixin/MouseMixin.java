package beadu.mm.client.mixin;

import beadu.mm.client.BetterShieldPvPClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {

	@Inject(method = "onMouseButton", at = @At("HEAD"))
	private void onMouseButton(long window, MouseInput mouseInput, int action, CallbackInfo ci) {
		if (!BetterShieldPvPClient.featureEnabled) return;

		int button = mouseInput.button();

		if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			if (action == GLFW.GLFW_PRESS) {
				BetterShieldPvPClient.rightPhysicallyHeld = true;
			} else if (action == GLFW.GLFW_RELEASE) {
				BetterShieldPvPClient.rightPhysicallyHeld = false;
				BetterShieldPvPClient.rightSuppressed = false;
			}
		} else if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			if (action == GLFW.GLFW_PRESS && BetterShieldPvPClient.rightPhysicallyHeld) {
				BetterShieldPvPClient.rightSuppressed = true;
				KeyBinding.setKeyPressed(InputUtil.Type.MOUSE.createFromCode(GLFW.GLFW_MOUSE_BUTTON_RIGHT), false);
				// Stop using item immediately so the blocking state is cleared before the attack packet is sent
				MinecraftClient client = MinecraftClient.getInstance();
				if (client.player != null && client.player.isUsingItem()) {
					client.player.stopUsingItem();
				}
			} else if (action == GLFW.GLFW_RELEASE && BetterShieldPvPClient.rightSuppressed) {
				BetterShieldPvPClient.rightSuppressed = false;
				if (BetterShieldPvPClient.rightPhysicallyHeld) {
					KeyBinding.setKeyPressed(InputUtil.Type.MOUSE.createFromCode(GLFW.GLFW_MOUSE_BUTTON_RIGHT), true);
				}
			}
		}
	}
}

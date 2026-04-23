package beadu.mm.client.mixin;

import beadu.mm.client.BetterShieldPvPClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class HandleInputEventsMixin {

	@Inject(method = "handleInputEvents", at = @At("HEAD"))
	private void beforeHandleInputEvents(CallbackInfo ci) {
		if (!BetterShieldPvPClient.featureEnabled) return;

		MinecraftClient client = (MinecraftClient) (Object) this;
		if (client.player == null || client.currentScreen != null) return;

		boolean attackHeld = client.options.attackKey.isPressed();
		// Read the physical hardware state of the right mouse button directly so we
		// know whether the player intends to hold the shield regardless of our key suppression
		boolean usePhysicallyHeld = GLFW.glfwGetMouseButton(
			client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT
		) == GLFW.GLFW_PRESS;

		InputUtil.Key useKeyInput = InputUtil.fromTranslationKey(
			client.options.useKey.getBoundKeyTranslationKey()
		);

		if (attackHeld && usePhysicallyHeld && !BetterShieldPvPClient.rightSuppressed) {
			// First tick of left+right held: stop the shield NOW, before the attack runs below
			BetterShieldPvPClient.rightSuppressed = true;
			if (client.player.isUsingItem()) {
				client.player.stopUsingItem(); // clears client-side active item
			}
			// Send RELEASE_USE_ITEM so the server drops the block state before the attack packet arrives
			if (client.getNetworkHandler() != null) {
				client.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
					PlayerActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN
				));
			}
			KeyBinding.setKeyPressed(useKeyInput, false); // prevent handleInputEvents from restarting it
		} else if (BetterShieldPvPClient.rightSuppressed && attackHeld) {
			// Continue suppressing every tick attack is held
			KeyBinding.setKeyPressed(useKeyInput, false);
		} else if (BetterShieldPvPClient.rightSuppressed && !attackHeld) {
			// Attack released: restore shield if right is still physically held
			BetterShieldPvPClient.rightSuppressed = false;
			if (usePhysicallyHeld) {
				KeyBinding.setKeyPressed(useKeyInput, true);
			}
		}
	}
}

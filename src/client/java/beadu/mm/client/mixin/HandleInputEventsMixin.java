package beadu.mm.client.mixin;

import beadu.mm.client.BetterShieldPvPClient;
import beadu.mm.client.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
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
		if (!ModConfig.featureEnabled) return;

		MinecraftClient client = (MinecraftClient) (Object) this;
		if (client.player == null || client.currentScreen != null) return;

		boolean attackHeld = client.options.attackKey.isPressed();
		// Query the raw GLFW state so we know the player's physical intent
		// regardless of what our key suppression has done to the KeyBinding state
		boolean usePhysicallyHeld = GLFW.glfwGetMouseButton(
			client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT
		) == GLFW.GLFW_PRESS;

		if (attackHeld && usePhysicallyHeld && !BetterShieldPvPClient.rightSuppressed) {
			// First tick of left+right held: stop the shield NOW, before the attack runs below
			BetterShieldPvPClient.rightSuppressed = true;
			if (client.player.isUsingItem()) {
				client.player.stopUsingItem();
			}
			// Send RELEASE_USE_ITEM so the server drops the blocking state before the attack packet arrives
			if (client.getNetworkHandler() != null) {
				client.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
					PlayerActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN
				));
			}
			KeyBinding.setKeyPressed(BetterShieldPvPClient.USE_KEY, false);
		} else if (BetterShieldPvPClient.rightSuppressed && attackHeld) {
			KeyBinding.setKeyPressed(BetterShieldPvPClient.USE_KEY, false);
		} else if (BetterShieldPvPClient.rightSuppressed && !attackHeld) {
			BetterShieldPvPClient.rightSuppressed = false;
			if (usePhysicallyHeld) {
				KeyBinding.setKeyPressed(BetterShieldPvPClient.USE_KEY, true);
			}
		}
	}
}

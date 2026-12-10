package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ToggleKeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.gui.screen.radial.RadialScreen;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID, value = Dist.CLIENT)
public final class InvMove {
    private static final Map<ToggleKeyMapping, Boolean> previousPresses = new HashMap<>();
    private static boolean wasSneaking;

    private InvMove() {
    }

    @SubscribeEvent
    public static void onInputUpdate(MovementInputUpdateEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientInput input = event.getInput();
        if (minecraft.player == null || input != minecraft.player.input || input.getClass() != KeyboardInput.class) {
            return;
        }

        if (minecraft.gui.screen() == null) {
            wasSneaking = input.keyPresses.shift();
            previousPresses.clear();
            return;
        }

        Options options = minecraft.options;
        if (allowMovementInScreen(minecraft.gui.screen())) {
            for (KeyMapping mapping : options.keyMappings) {
                if (mapping.isUnbound() || mapping.getKey().getType() != InputConstants.Type.KEYBOARD) {
                    continue;
                }
                boolean pressed = InputConstants.isKeyDown(mapping.getKey().getValue());
                if (mapping instanceof ToggleKeyMapping toggle && toggle.needsToggle.getAsBoolean()) {
                    if (Boolean.FALSE.equals(previousPresses.put(toggle, pressed)) && pressed) {
                        toggle.setDown(true);
                    }
                } else {
                    mapping.setDown(pressed);
                }
            }

            options.keyDrop.setDown(false);
            if (!options.toggleCrouch().get() && !minecraft.player.isPassenger()) {
                wasSneaking = options.keyShift.isDown;
            }

            Input presses = new Input(options.keyUp.isDown, options.keyDown.isDown, options.keyLeft.isDown,
                    options.keyRight.isDown, options.keyJump.isDown, options.keyShift.isDown, options.keySprint.isDown);
            input.keyPresses = presses;
            input.moveVector = new Vec2(impulse(presses.left(), presses.right()),
                    impulse(presses.forward(), presses.backward())).normalized();
            return;
        }

        KeyMapping.releaseAll();
        if (!options.toggleCrouch().get() && !minecraft.player.isPassenger()) {
            options.keyShift.setDown(wasSneaking);
            Input presses = input.keyPresses;
            input.keyPresses = new Input(presses.forward(), presses.backward(), presses.left(), presses.right(),
                    presses.jump(), wasSneaking, presses.sprint());
        }
    }

    public static boolean allowMovementInScreen(Screen screen) {
        return screen instanceof RadialScreen;
    }

    private static float impulse(boolean positive, boolean negative) {
        return (positive ? 1.0F : 0.0F) - (negative ? 1.0F : 0.0F);
    }
}

// Java 21, Fabric client entrypoint: Right Shift opens the GUI, F9 is a silent kill switch
package ttb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class TriggerbotMod implements ClientModInitializer {

    private TriggerbotConfig config;
    private FriendsStore friends;
    private TriggerbotLogic logic;

    private boolean wasGuiKeyDown = false;
    private boolean wasUnhookKeyDown = false;

    @Override
    public void onInitializeClient() {
        config = TriggerbotConfig.load();
        friends = FriendsStore.load();
        logic = new TriggerbotLogic(config, friends);

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        long window = GLFW.glfwGetCurrentContext();
        if (window == 0L) return;

        boolean guiDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (guiDown && !wasGuiKeyDown && mc.screen == null) {
            mc.setScreen(new TriggerbotScreen(config, friends));
        }
        wasGuiKeyDown = guiDown;

        // F9: silent on purpose, no chat line, no HUD text — that's the point of an unhook key
        boolean unhookDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_F9) == GLFW.GLFW_PRESS;
        if (unhookDown && !wasUnhookKeyDown) {
            config.enabled = !config.enabled;
            config.save();
        }
        wasUnhookKeyDown = unhookDown;

        logic.tick(mc);
    }
}

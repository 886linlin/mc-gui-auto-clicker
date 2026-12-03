package com.yourname.guiautoclicker.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "guiautoclicker", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class KeyBindHandler {
    private static final String CATEGORY = "category.guiautoclicker";

    public static final KeyMapping KEY_RECORD = new KeyMapping(
        "key.guiautoclicker.record",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY
    );
    public static final KeyMapping KEY_PLAY_ONCE = new KeyMapping(
        "key.guiautoclicker.play_once",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, CATEGORY
    );
    public static final KeyMapping KEY_LOOP = new KeyMapping(
        "key.guiautoclicker.loop",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY
    );
    public static final KeyMapping KEY_PAUSE = new KeyMapping(
        "key.guiautoclicker.pause",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, CATEGORY
    );
    public static final KeyMapping KEY_STOP = new KeyMapping(
        "key.guiautoclicker.stop",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_S, CATEGORY
    );
    public static final KeyMapping KEY_INSERT_WAIT = new KeyMapping(
        "key.guiautoclicker.insert_wait",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_T, CATEGORY
    );
    public static final KeyMapping KEY_OPEN_MENU = new KeyMapping(
        "key.guiautoclicker.open_menu",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, CATEGORY
    );

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(KEY_RECORD);
        event.register(KEY_PLAY_ONCE);
        event.register(KEY_LOOP);
        event.register(KEY_PAUSE);
        event.register(KEY_STOP);
        event.register(KEY_INSERT_WAIT);
        event.register(KEY_OPEN_MENU);
    }
}

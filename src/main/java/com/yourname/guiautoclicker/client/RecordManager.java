package com.yourname.guiautoclicker.client;

import com.yourname.guiautoclicker.config.ModConfig;
import com.yourname.guiautoclicker.data.ClickTemplate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.screen.ScreenMousePressedEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class RecordManager {
    public static boolean isRecording = false;
    private static ClickTemplate currentTemplate;
    private static long startTime;
    private static int templateCounter = 1;

    public static void toggleRecording() {
        Minecraft mc = Minecraft.getInstance();
        if (isRecording) {
            // 停止录制
            isRecording = false;
            if (currentTemplate != null && !currentTemplate.actions.isEmpty()) {
                String guiName = currentTemplate.guiClassName;
                String tplName = "方案" + templateCounter++;
                currentTemplate.templateName = tplName;
                ModConfig.saveTemplate(guiName, tplName, currentTemplate);
                mc.player.displayClientMessage(Component.literal("§a录制完成！已保存为：" + tplName), false);
            } else {
                mc.player.displayClientMessage(Component.literal("§c录制取消：未记录有效操作"), false);
            }
            currentTemplate = null;
        } else {
            // 开始录制
            Screen currentScreen = mc.screen;
            if (currentScreen == null) {
                mc.player.displayClientMessage(Component.literal("§c请先打开目标GUI再开始录制"), false);
                return;
            }
            isRecording = true;
            startTime = System.currentTimeMillis();
            currentTemplate = new ClickTemplate();
            currentTemplate.guiClassName = currentScreen.getClass().getName();
            mc.player.displayClientMessage(Component.literal("§e开始录制... 按R结束，按T插入等待"), false);
        }
    }

    // 插入等待节点
    public static void insertWait() {
        if (!isRecording || currentTemplate == null) return;
        long timestamp = System.currentTimeMillis() - startTime;
        currentTemplate.actions.add(new ClickTemplate.WaitAction(ModConfig.insertWaitDuration, timestamp));
        Minecraft.getInstance().player.displayClientMessage(
                Component.literal(String.format("§e已插入等待节点：%d秒", ModConfig.insertWaitDuration / 1000)), false
        );
    }

    @SubscribeEvent
    public static void onMouseClick(ScreenMousePressedEvent.Pre event) {
        if (!isRecording || currentTemplate == null) return;
        Screen screen = event.getScreen();
        if (!screen.getClass().getName().equals(currentTemplate.guiClassName)) return;

        // 计算相对GUI左上角的坐标
        double relX = event.getMouseX() - screen.x;
        double relY = event.getMouseY() - screen.y;
        long timestamp = System.currentTimeMillis() - startTime;

        currentTemplate.actions.add(new ClickTemplate.ClickAction(relX, relY, event.getButton(), timestamp));
    }
}

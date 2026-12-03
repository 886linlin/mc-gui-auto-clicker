package com.yourname.guiautoclicker.client;

import com.yourname.guiautoclicker.config.ModConfig;
import com.yourname.guiautoclicker.data.ClickTemplate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PlaybackManager {
    public static boolean isPlaying = false;
    public static boolean isPaused = false;
    private static ClickTemplate currentTemplate;
    private static long playbackStartTime;
    private static long pauseOffset = 0;
    private static Iterator<ClickTemplate.BaseAction> actionIterator;
    private static ClickTemplate.BaseAction nextAction;
    private static boolean waitingInternal = false;
    private static long waitEndTime;

    public static boolean startPlayback(String guiClassName) {
        Minecraft mc = Minecraft.getInstance();
        Screen currentScreen = mc.screen;

        if (currentScreen == null) {
            mc.player.displayClientMessage(Component.literal("§c请先打开目标GUI"), false);
            return false;
        }
        if (!currentScreen.getClass().getName().equals(guiClassName)) {
            mc.player.displayClientMessage(Component.literal("§c当前GUI与模板不匹配"), false);
            return false;
        }
        ClickTemplate template = ModConfig.getDefaultTemplate(guiClassName);
        if (template == null || template.actions.isEmpty()) {
            mc.player.displayClientMessage(Component.literal("§c未找到对应GUI的录制模板"), false);
            return false;
        }

        // 预处理：强制最小点击间隔
        List<ClickTemplate.BaseAction> processed = new ArrayList<>();
        long lastTime = 0;
        for (ClickTemplate.BaseAction action : template.actions) {
            if (action instanceof ClickTemplate.ClickAction && ModConfig.safetyMinInterval) {
                long newTime = Math.max(action.timestamp, lastTime + ModConfig.minClickInterval);
                action.timestamp = newTime;
                lastTime = newTime;
            }
            processed.add(action);
            if (action instanceof ClickTemplate.WaitAction) {
                lastTime = action.timestamp + ((ClickTemplate.WaitAction) action).waitDuration;
            }
        }
        template.actions = processed;

        isPlaying = true;
        isPaused = false;
        currentTemplate = template;
        playbackStartTime = System.currentTimeMillis();
        pauseOffset = 0;
        actionIterator = template.actions.iterator();
        if (actionIterator.hasNext()) nextAction = actionIterator.next();
        waitingInternal = false;

        mc.player.displayClientMessage(Component.literal("§a开始回放..."), false);
        return true;
    }

    public static void stopPlayback() {
        isPlaying = false;
        isPaused = false;
        currentTemplate = null;
        actionIterator = null;
        nextAction = null;
        waitingInternal = false;
    }

    public static void togglePause() {
        if (!isPlaying) return;
        isPaused = !isPaused;
        if (isPaused) {
            pauseOffset = System.currentTimeMillis() - playbackStartTime;
        } else {
            playbackStartTime = System.currentTimeMillis() - pauseOffset;
        }
    }

    // 客户端Tick中调用
    public static void tick() {
        if (!isPlaying || isPaused) return;
        Minecraft mc = Minecraft.getInstance();
        Screen screen = mc.screen;

        // 保全：GUI存活校验
        if (ModConfig.safetyGuiCheck) {
            if (screen == null || !screen.getClass().getName().equals(currentTemplate.guiClassName)) {
                // 等待节点中允许GUI暂时关闭
                if (!waitingInternal) {
                    stopPlayback();
                    mc.player.displayClientMessage(Component.literal("§eGUI已关闭，回放终止"), false);
                    return;
                }
            }
        }

        long elapsed = System.currentTimeMillis() - playbackStartTime;

        // 内部等待中
        if (waitingInternal) {
            if (System.currentTimeMillis() >= waitEndTime) {
                waitingInternal = false;
            }
            return;
        }

        // 执行所有到期的操作
        while (nextAction != null && elapsed >= nextAction.timestamp) {
            if (nextAction instanceof ClickTemplate.ClickAction click) {
                if (screen != null) {
                    double absX = screen.leftPos + click.relX;
                    double absY = screen.topPos + click.relY;

                    // 保全：坐标越界校验
                    if (!ModConfig.safetyCoordCheck ||
                            (absX >= screen.leftPos && absX <= screen.leftPos + screen.width
                                    && absY >= screen.topPos && absY <= screen.topPos + screen.height)) {
                        screen.mouseClicked(absX, absY, click.button);
                    }
                }
            } else if (nextAction instanceof ClickTemplate.WaitAction wait) {
                waitingInternal = true;
                waitEndTime = System.currentTimeMillis() + wait.waitDuration;
                if (actionIterator.hasNext()) {
                    nextAction = actionIterator.next();
                } else {
                    nextAction = null;
                }
                return;
            }

            if (actionIterator.hasNext()) {
                nextAction = actionIterator.next();
            } else {
                stopPlayback();
                break;
            }
        }
    }

    public static boolean isFinished() {
        return !isPlaying && nextAction == null && !waitingInternal;
    }
}

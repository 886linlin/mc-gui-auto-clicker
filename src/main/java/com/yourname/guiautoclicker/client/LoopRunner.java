package com.yourname.guiautoclicker.client;

import com.yourname.guiautoclicker.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class LoopRunner {
    public static boolean isLooping = false;
    private static int targetCount;
    private static int currentRound;
    private static String targetGuiName;
    private static long roundEndTime;
    private static boolean waitingForNextRound;

    public static void startLoop(String guiName, int count) {
        if (!PlaybackManager.startPlayback(guiName)) return;

        isLooping = true;
        targetGuiName = guiName;
        targetCount = count;
        currentRound = 1;
        waitingForNextRound = false;

        Minecraft.getInstance().player.displayClientMessage(
                Component.literal(String.format("§a开始循环跑刷，第 %d / %d 轮", currentRound, targetCount)), false
        );
    }

    public static void startInfiniteLoop(String guiName) {
        if (!PlaybackManager.startPlayback(guiName)) return;

        isLooping = true;
        targetGuiName = guiName;
        targetCount = -1;
        currentRound = 1;
        waitingForNextRound = false;

        Minecraft.getInstance().player.displayClientMessage(
                Component.literal("§a开始无限循环跑刷，第 1 / ∞ 轮"), false
        );
    }

    public static void stopLoop() {
        isLooping = false;
        waitingForNextRound = false;
        PlaybackManager.stopPlayback();
        Minecraft.getInstance().player.displayClientMessage(Component.literal("§c循环已停止"), false);
    }

    // 客户端Tick中调用
    public static void tick() {
        if (!isLooping || PlaybackManager.isPaused) return;

        if (waitingForNextRound) {
            if (System.currentTimeMillis() >= roundEndTime) {
                waitingForNextRound = false;
                if (targetCount > 0 && currentRound >= targetCount) {
                    stopLoop();
                    Minecraft.getInstance().player.displayClientMessage(Component.literal("§a所有轮次执行完成！"), false);
                    return;
                }
                currentRound++;
                String total = targetCount > 0 ? String.valueOf(targetCount) : "∞";
                Minecraft.getInstance().player.displayClientMessage(
                        Component.literal(String.format("§e第 %d / %s 轮开始", currentRound, total)), false
                );
                PlaybackManager.startPlayback(targetGuiName);
            }
            return;
        }

        if (PlaybackManager.isFinished()) {
            waitingForNextRound = true;
            roundEndTime = System.currentTimeMillis() + ModConfig.roundDelay;
        }
    }
}

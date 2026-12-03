package com.yourname.guiautoclicker.client;

import com.yourname.guiautoclicker.client.screen.TemplateManageScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TickEvent;

@EventBusSubscriber(modid = "guiautoclicker", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public class ClientTickHandler {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // R键：录制启停
        while (KeyBindHandler.KEY_RECORD.consumeClick()) {
            RecordManager.toggleRecording();
        }

        // F键：单次回放
        while (KeyBindHandler.KEY_PLAY_ONCE.consumeClick()) {
            if (mc.screen != null && !LoopRunner.isLooping) {
                String guiName = mc.screen.getClass().getName();
                PlaybackManager.startPlayback(guiName);
            }
        }

        // C键：启动循环
        while (KeyBindHandler.KEY_LOOP.consumeClick()) {
            if (mc.screen != null && !LoopRunner.isLooping) {
                String guiName = mc.screen.getClass().getName();
                LoopRunner.startInfiniteLoop(guiName);
            }
        }

        // P键：暂停/继续
        while (KeyBindHandler.KEY_PAUSE.consumeClick()) {
            if (LoopRunner.isLooping || PlaybackManager.isPlaying) {
                PlaybackManager.togglePause();
            }
        }

        // S键：全局停止
        while (KeyBindHandler.KEY_STOP.consumeClick()) {
            if (LoopRunner.isLooping) {
                LoopRunner.stopLoop();
            } else if (PlaybackManager.isPlaying) {
                PlaybackManager.stopPlayback();
            } else if (RecordManager.isRecording) {
                RecordManager.toggleRecording();
            }
        }

        // T键：插入等待节点
        while (KeyBindHandler.KEY_INSERT_WAIT.consumeClick()) {
            RecordManager.insertWait();
        }

        // M键：打开模板管理GUI
        while (KeyBindHandler.KEY_OPEN_MENU.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new TemplateManageScreen());
            }
        }

        // 驱动回放与循环
        PlaybackManager.tick();
        LoopRunner.tick();
    }
}

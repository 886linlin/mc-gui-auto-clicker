package com.yourname.guiautoclicker;

import com.yourname.guiautoclicker.client.KeyBindHandler;
import com.yourname.guiautoclicker.config.ModConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("guiautoclicker")
public class GuiAutoClicker {
    public GuiAutoClicker(IEventBus modBus) {
        // 注册按键事件到MOD总线
        modBus.register(KeyBindHandler.class);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener(this::clientSetup);
        }
    }

    private void clientSetup(FMLClientSetupEvent event) {
        // 加载配置与录制模板
        ModConfig.load();
    }
}

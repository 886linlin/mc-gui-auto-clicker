package com.yourname.guiautoclicker.client.screen;

import com.yourname.guiautoclicker.config.ModConfig;
import com.yourname.guiautoclicker.data.ClickTemplate;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TemplateManageScreen extends Screen {
    private final int entryHeight = 22;
    private final int btnWidth = 60;
    private int listLeft;
    private int currentY;

    public TemplateManageScreen() {
        super(Component.literal("模板方案管理"));
    }

    @Override
    protected void init() {
        listLeft = this.width / 2 - 180;
        currentY = 45;

        // 遍历所有GUI的模板，生成条目和按钮
        for (String guiClass : ModConfig.templates.keySet()) {
            Map<String, ClickTemplate> tplMap = ModConfig.templates.get(guiClass);
            String defaultName = ModConfig.defaultTemplate.getOrDefault(guiClass, "");

            // GUI类名标题
            currentY += 8;

            for (Map.Entry<String, ClickTemplate> entry : tplMap.entrySet()) {
                String tplName = entry.getKey();
                boolean isDefault = tplName.equals(defaultName);

                // 设为默认按钮
                Button defaultBtn = Button.builder(
                        Component.literal(isDefault ? "✓ 默认" : "设默认"),
                        btn -> {
                            ModConfig.defaultTemplate.put(guiClass, tplName);
                            ModConfig.save();
                            this.rebuild();
                        }
                ).bounds(listLeft, currentY, btnWidth, 20).build();
                defaultBtn.active = !isDefault;
                this.addRenderableWidget(defaultBtn);

                // 删除按钮
                Button deleteBtn = Button.builder(
                        Component.literal("删除"),
                        btn -> {
                            tplMap.remove(tplName);
                            if (tplMap.isEmpty()) {
                                ModConfig.templates.remove(guiClass);
                                ModConfig.defaultTemplate.remove(guiClass);
                            } else if (isDefault) {
                                // 删除了默认模板，自动设第一个为默认
                                ModConfig.defaultTemplate.put(guiClass, tplMap.keySet().iterator().next());
                            }
                            ModConfig.save();
                            this.rebuild();
                        }
                ).bounds(listLeft + btnWidth + 5, currentY, btnWidth, 20).build();
                this.addRenderableWidget(deleteBtn);

                // 模板名称+操作数
                int textX = listLeft + btnWidth * 2 + 15;
                String text = tplName + "  (操作数: " + entry.getValue().actions.size() + ")";
                // 文字在render里绘制，这里只算位置
                currentY += entryHeight;
            }
            currentY += 10;
        }
    }

    // 刷新界面
    private void rebuild() {
        this.clearWidgets();
        this.init();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, "§7按 ESC 关闭", this.width / 2, this.height - 25, 0xCCCCCC);

        // 绘制模板名称文字
        int drawY = 45;
        for (String guiClass : ModConfig.templates.keySet()) {
            Map<String, ClickTemplate> tplMap = ModConfig.templates.get(guiClass);
            drawY += 8;
            for (String tplName : tplMap.keySet()) {
                int textX = listLeft + btnWidth * 2 + 15;
                guiGraphics.drawString(this.font, tplName, textX, drawY + 5, 0xFFFFFF);
                drawY += entryHeight;
            }
            drawY += 10;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

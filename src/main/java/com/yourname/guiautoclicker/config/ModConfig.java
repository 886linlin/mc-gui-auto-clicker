package com.yourname.guiautoclicker.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.yourname.guiautoclicker.data.ClickTemplate;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_DIR = new File(Minecraft.getInstance().gameDirectory, "config");
    private static final File CONFIG_FILE = new File(CONFIG_DIR, "guiautoclicker.json");

    // 模板存储：GUI类名 → (模板名 → 模板对象)
    public static Map<String, Map<String, ClickTemplate>> templates = new HashMap<>();
    // 每个GUI的默认模板名
    public static Map<String, String> defaultTemplate = new HashMap<>();

    // 功能参数
    public static int minClickInterval = 100;    // 全局最小点击间隔(ms)
    public static int roundDelay = 500;          // 轮间冷却(ms)
    public static int insertWaitDuration = 90000;// 插入等待节点默认时长(ms)，默认90秒

    // 保全开关（默认全开）
    public static boolean safetyGuiCheck = true;    // GUI存活校验
    public static boolean safetyCoordCheck = true;  // 坐标越界拦截
    public static boolean safetyMinInterval = true; // 最小点击间隔强制

    public static void load() {
        if (!CONFIG_FILE.exists()) return;
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            ModConfig config = GSON.fromJson(reader, ModConfig.class);
            templates = config.templates != null ? config.templates : new HashMap<>();
            defaultTemplate = config.defaultTemplate != null ? config.defaultTemplate : new HashMap<>();
            minClickInterval = config.minClickInterval;
            roundDelay = config.roundDelay;
            insertWaitDuration = config.insertWaitDuration;
            safetyGuiCheck = config.safetyGuiCheck;
            safetyCoordCheck = config.safetyCoordCheck;
            safetyMinInterval = config.safetyMinInterval;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        CONFIG_DIR.mkdirs();
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(new ModConfig(), writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 快捷获取当前GUI的默认模板
    public static ClickTemplate getDefaultTemplate(String guiClassName) {
        Map<String, ClickTemplate> guiTemplates = templates.get(guiClassName);
        if (guiTemplates == null || guiTemplates.isEmpty()) return null;
        String defName = defaultTemplate.get(guiClassName);
        if (defName != null && guiTemplates.containsKey(defName)) {
            return guiTemplates.get(defName);
        }
        // 没有默认则取第一个
        return guiTemplates.values().iterator().next();
    }

    // 保存模板
    public static void saveTemplate(String guiClassName, String templateName, ClickTemplate template) {
        templates.computeIfAbsent(guiClassName, k -> new HashMap<>()).put(templateName, template);
        // 第一个模板自动设为默认
        if (templates.get(guiClassName).size() == 1) {
            defaultTemplate.put(guiClassName, templateName);
        }
        save();
    }
}

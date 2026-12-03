package com.yourname.guiautoclicker.data;

import java.util.ArrayList;
import java.util.List;

public class ClickTemplate {
    public String templateName;
    public String guiClassName;
    public List<BaseAction> actions = new ArrayList<>();

    public static abstract class BaseAction {
        public long timestamp; // 相对于录制开始的毫秒数
    }

    public static class ClickAction extends BaseAction {
        public double relX;
        public double relY;
        public int button;

        public ClickAction(double relX, double relY, int button, long timestamp) {
            this.relX = relX;
            this.relY = relY;
            this.button = button;
            this.timestamp = timestamp;
        }
    }

    public static class WaitAction extends BaseAction {
        public long waitDuration; // 等待时长(毫秒)

        public WaitAction(long waitDuration, long timestamp) {
            this.waitDuration = waitDuration;
            this.timestamp = timestamp;
        }
    }
}

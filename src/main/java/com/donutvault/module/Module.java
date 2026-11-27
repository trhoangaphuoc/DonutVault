package com.donutvault.module;

import com.donutvault.DonutVault;
import com.donutvault.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

/**
 * Lớp cơ sở cho mọi tính năng (module) của DonutVault.
 * Mỗi module nằm trong file độc lập, kế thừa từ Module, được bật/tắt qua Config.
 */
public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    protected final DonutVault mod = DonutVault.getInstance();

    private final String name;
    private final String description;
    private final Category category;

    private boolean enabled = false;
    private int color = 0xFFFFFFFF;      // 0xAARRGGBB, mặc định trắng
    private float radius = 100.0f;        // bán kính dùng cho các module dò
    private KeyBinding keyBinding;

    public Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    // ---------- Getter ----------
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getColor() {
        return color;
    }

    public float getRadius() {
        return radius;
    }

    public KeyBinding getKeyBinding() {
        return keyBinding;
    }

    // ---------- Setter ----------
    public void setColor(int color) {
        this.color = color;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public void setKeyBinding(KeyBinding keyBinding) {
        this.keyBinding = keyBinding;
    }

    // ---------- Bật / tắt ----------
    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    // ---------- Vòng đời module ----------
    public abstract void onEnable();

    public abstract void onDisable();

    /**
     * Gọi mỗi tick (END_CLIENT_TICK). Các tác vụ quét block diện rộng
     * (Chunk Finder, Sus Finder, Seed X-Ray...) KHÔNG được chạy trực tiếp ở đây,
     * phải đẩy sang worker thread hoặc chia nhỏ theo tick để bảo vệ render thread.
     */
    public abstract void onTick();

    /**
     * Gọi mỗi khung hình vẽ HUD.
     */
    public abstract void onRender(MatrixStack matrices, float tickDelta);

    // ---------- Config ----------
    public void saveConfig(Config config) {
        config.set(name + ".enabled", enabled);
        config.set(name + ".color", color);
        config.set(name + ".radius", radius);
        config.set(name + ".key", keyBinding != null ? keyBinding.getBoundKey() : GLFW.GLFW_KEY_UNKNOWN);
    }

    public void loadConfig(Config config) {
        setEnabled(config.get(name + ".enabled", false));
        setColor(config.get(name + ".color", 0xFFFFFFFF));
        setRadius(config.get(name + ".radius", 100.0f));
        int key = config.get(name + ".key", GLFW.GLFW_KEY_UNKNOWN);
        if (keyBinding != null && key != GLFW.GLFW_KEY_UNKNOWN) {
            keyBinding.setKey(key);
        }
    }
}

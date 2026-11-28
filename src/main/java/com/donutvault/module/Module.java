package com.donutvault.module;

import com.donutvault.DonutVault;
import com.donutvault.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp cơ sở cho mọi tính năng (module) của DonutVault.
 * Mỗi module nằm trong file độc lập, kế thừa từ Module, được bật/tắt qua Config.
 * - Thêm hỗ trợ thông báo (notification), ESP arrow, âm thanh và animation GUI.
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

    // --- Notification / Toast System ---
    // Hiển thị thành tựu/sự kiện phát hiện ra bên phải màn hình
    private static class Notification {
        final String title;
        final String body;
        final long foundAt; // tick khi phát hiện
        final int durationMs; // thời lượng hiển thị (ms)

        Notification(String title, String body, long foundAt, int durationMs) {
            this.title = title;
            this.body = body;
            this.foundAt = foundAt;
            this.durationMs = durationMs;
        }

        boolean isVisible() {
            return System.currentTimeMillis() - foundAt < durationMs;
        }
    }

    private final List<Notification> notifications = new ArrayList<>();

    // Thêm một thông báo mới (gọi từ module khi tìm thấy mục tiêu)
    protected void addNotification(String title, String body) {
        long now = System.currentTimeMillis();
        notifications.add(new Notification(title, body, now, 5000)); // 5 giây
        // Giữ chỉ recent 8 thông báo
        if (notifications.size() > 8) {
            notifications.remove(0);
        }
        // Phát âm thanh finding
        playFindingSound();
    }

    // Lấy danh sách thông báo đang hiển thị (cho onRender sử dụng)
    protected List<Notification> getNotifications() {
        // Lọc bỏ những đã hết hạn
        List<Notification> visible = new ArrayList<>();
        for (Notification n : notifications) {
            if (n.isVisible()) visible.add(n);
        }
        return visible;
    }

    // --- ESP Arrow Tracking ---
    // Lưu trữ các object đã tìm được để render ESP arrow
    private static class FoundTarget {
        final String name;
        final double x, y, z; // thế giới coordinates
        final long foundAt;

        FoundTarget(String name, double x, double y, double z) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.foundAt = System.currentTimeMillis();
        }
    }

    private final List<FoundTarget> foundTargets = new ArrayList<>();

    // Thêm mục tiêu đã tìm được (để render ESP arrow)
    protected void addFoundTarget(String name, double x, double y, double z) {
        foundTargets.add(new FoundTarget(name, x, y, z));
        // Giữ chỉ recent 20 mục tiêu
        if (foundTargets.size() > 20) {
            foundTargets.remove(0);
        }
    }

    // Lấy danh sách mục tiêu đã tìm (cho onRender)
    protected List<FoundTarget> getFoundTargets() {
        // Lọc mục tiêu cũ hơn 30 giây
        long now = System.currentTimeMillis();
        List<FoundTarget> fresh = new ArrayList<>();
        for (FoundTarget t : foundTargets) {
            if (now - t.foundAt < 30000) fresh.add(t);
        }
        return fresh;
    }

    // --- Sound Helper ---
    private void playFindingSound() {
        try {
            // Sử dụng sound system của Minecraft - toast notification sound
            mc.getSoundManager().play(findSound());
        } catch (Exception e) {
            // Bỏ lỗi nếu sound không sẵn sàng
            DonutVault.LOGGER.debug("Could not play finding sound: {}", e.getMessage());
        }
    }

    // Trả về sound event cho finding (mặc định là orphan pillager raiding)
    protected static net.minecraft.sound.SoundEvent findSound() {
        return net.minecraft.sound.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;
    }

    // --- Animation GUI State ---
    // Animation tick khi có event mới (smooth in/out)
    private static class GUIScreenPulse {
        long startTick;
        int duration = 150; // ms
        boolean active = false;

        void trigger() {
            startTick = System.currentTimeMillis();
            active = true;
        }

        boolean isActive() {
            return active && (System.currentTimeMillis() - startTick < duration);
        }
    }

    private final GUIScreenPulse guiPulse = new GUIScreenPulse();

    // Kích hoạt animation pulse khi có finding mới
    protected void pulseGUI() {
        guiPulse.trigger();
    }

    // Check xem animation pulse đang hoạt động
    protected boolean isGUIPulsing() {
        return guiPulse.isActive();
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
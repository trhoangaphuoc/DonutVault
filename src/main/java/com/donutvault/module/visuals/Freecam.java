package com.donutvault.module.visuals;

import com.donutvault.module.Category;
import com.donutvault.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Freecam - Nhóm Visuals & ESP.
 * Cho phép di chuyển camera tự do mà nhân vật đứng yên tại gốc.
 * Chỉ xử lý camera, không quét block → chạy an toàn trên main thread.
 */
public class Freecam extends Module {

    private double baseX, baseY, baseZ;
    private float baseYaw, basePitch;
    private boolean active = false;

    public Freecam() {
        super("Freecam", "Di chuyển camera tự do mà nhân vật đứng yên", Category.VISUALS);
    }

    @Override
    public void onEnable() {
        var mc = MinecraftClient.getInstance();
        var player = mc.player;
        if (player != null) {
            baseX = player.getX();
            baseY = player.getY();
            baseZ = player.getZ();
            baseYaw = player.getYaw();
            basePitch = player.getPitch();
            active = true;
        }
    }

    @Override
    public void onDisable() {
        var mc = MinecraftClient.getInstance();
        var player = mc.player;
        if (player != null) {
            player.updatePosition(baseX, baseY, baseZ);
            player.setYaw(baseYaw);
            player.setPitch(basePitch);
        }
        active = false;
    }

    @Override
    public void onTick() {
        if (!active) return;
        var mc = MinecraftClient.getInstance();
        var player = mc.player;
        if (player == null) return;

        // Giữ nguyên vị trí thực tế của người chơi, chỉ di chuyển camera
        player.updatePosition(baseX, baseY, baseZ);
        player.setYaw(baseYaw);
        player.setPitch(basePitch);
        player.setVelocity(0, 0, 0);
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        // Không vẽ gì lên HUD
    }
}

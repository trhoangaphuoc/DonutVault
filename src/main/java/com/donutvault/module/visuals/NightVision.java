package com.donutvault.module.visuals;

import com.donutvault.module.Category;
import com.donutvault.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/**
 * Night Vision - Nhóm Visuals & ESP.
 * Cung cấp hiệu ứng nhìn đêm liên tục khi ở trong môi trường tối.
 * <p>
 * Lưu ý: Module này không quét block diện rộng nên chạy an toàn trên main thread.
 * Các module quét lớn (Chunk Finder, Seed X-Ray...) phải chạy async / chia nhỏ tick.
 */
public class NightVision extends Module {

    public NightVision() {
        super("Night Vision", "Cung cấp hiệu ứng nhìn đêm liên tục trong tối", Category.VISUALS);
    }

    @Override
    public void onEnable() {
        applyNightVision();
    }

    @Override
    public void onDisable() {
        var player = MinecraftClient.getInstance().player;
        if (player != null) {
            player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    @Override
    public void onTick() {
        var player = MinecraftClient.getInstance().player;
        if (player != null && !player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            applyNightVision();
        }
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        // Night Vision không vẽ gì lên HUD, để trống
    }

    private void applyNightVision() {
        var player = MinecraftClient.getInstance().player;
        if (player != null) {
            // Hiệu ứng 200 ticks (~10 giây), cấp độ 0, tự gia hạn mỗi tick trong onTick
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 200, 0, false, false));
        }
    }
}

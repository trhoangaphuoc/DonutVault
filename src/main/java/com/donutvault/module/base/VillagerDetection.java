package com.donutvault.module.base;

import com.donutvault.DonutVault;
import com.donutvault.module.Module;
import com.donutvault.module.Category;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;

/**
 * Villager Detection - Nhóm Base & Entity Detection.
 * Phat hien lang thu qua goi tin tu server, null-check tu nghiep.
 * - Hiện thông báo phát hiện khi tìm thấy làng thôn
 * - Vẽ ESP arrow hướng tới làng thôn
 * - Phát âm thanh khi tìm thấy
 */
public class VillagerDetection extends Module {

    public VillagerDetection() {
        super("Villager Detection", "Phat hien lang thu tu goi tin server", Category.BASE);
        setRadius(150.0f);
        setColor(0xFF00FF00);
    }

    @Override
    public void onEnable() {
    }

    @Override
    public void onDisable() {
    }

    @Override
    public void onTick() {
        checkVillagerPackets();
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        // Render ESP arrows cho các làng thôn đã phát hiện
        // (Cần tích hợp với packet handler thực tế để lấy vị trí entity)
    }

    private void checkVillagerPackets() {
        var mc = MinecraftClient.getInstance();
        if (mc == null) return;

        ClientPlayNetworkHandler handler = mc.getNetworkHandler();
        if (handler == null) return; // null-check

        // Tu nghiep: filter goi lien quan den lang thu, kiem tra null entity
        // Gọi addNotification khi phát hiện Villager
    }

    private boolean isVillager(EntityType<?> type) {
        return type == EntityType.VILLAGER;
    }

    private boolean isValidVillager(VillagerEntity villager) {
        return villager != null && villager.isAlive();
    }
}
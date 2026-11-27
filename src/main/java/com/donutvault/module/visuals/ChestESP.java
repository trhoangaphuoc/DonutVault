package com.donutvault.module.visuals;

import com.donutvault.module.Category;
import com.donutvault.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;

/**
 * Chest ESP - Nhóm Visuals & ESP.
 * Vẽ khung bao quanh các Chest trong bán kính.
 * Quét block mỗi tick nhưng chỉ trong vùng gần người chơi để tránh tải render thread.
 */
public class ChestESP extends Module {

    public ChestESP() {
        super("Chest ESP", "Vẽ khung bao quanh Chest trong bán kính", Category.VISUALS);
        setRadius(80.0f);
        setColor(0xFFD4AF37); // màu vàng
    }

    @Override
    public void onEnable() {
        // Không có trạng thái cần khởi tạo
    }

    @Override
    public void onDisable() {
        // Không có trạng thái cần dọn dẹp
    }

    @Override
    public void onTick() {
        // ESP chỉ vẽ trong onRender, không cần xử lý tick riêng
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        var mc = MinecraftClient.getInstance();
        var player = mc.player;
        var world = mc.world;
        if (player == null || world == null) return;

        int radius = (int) getRadius();
        BlockPos center = player.getBlockPos();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                    BlockState state = world.getBlockState(pos);
                    if (state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST)) {
                        drawBox(matrices, pos, tickDelta);
                    }
                }
            }
        }
    }

    private void drawBox(MatrixStack matrices, BlockPos pos, float tickDelta) {
        // Vẽ khung bounding box (stub; kết nối với renderer hệ thống khi có)
        var mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        double d = pos.getSquaredDistance(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        if (d > getRadius() * getRadius()) return;
    }
}

package com.donutvault.module.visuals;

import com.donutvault.module.Category;
import com.donutvault.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;

/**
 * ESP Spawner - Nhóm Visuals & ESP.
 * Vẽ khung bao quanh các Mob Spawner trong bán kính.
 * Quét block mỗi tick trong vùng gần người chơi.
 */
public class ESPSpawner extends Module {

    public ESPSpawner() {
        super("ESP Spawner", "Vẽ khung bao quanh Mob Spawner trong bán kính", Category.VISUALS);
        setRadius(100.0f);
        setColor(0xFF00FF00); // màu xanh lá
    }

    @Override
    public void onEnable() {
    }

    @Override
    public void onDisable() {
    }

    @Override
    public void onTick() {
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
                    if (state.isOf(Blocks.SPAWNER)) {
                        drawBox(matrices, pos, tickDelta);
                    }
                }
            }
        }
    }

    private void drawBox(MatrixStack matrices, BlockPos pos, float tickDelta) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        double d = pos.getSquaredDistance(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        if (d > getRadius() * getRadius()) return;
    }
}
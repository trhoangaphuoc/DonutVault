package com.donutvault.module.mining;

import com.donutvault.DonutVault;
import com.donutvault.module.Module;
import com.donutvault.module.Category;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Seed X-Ray - Nhóm Mining & X-Ray.
 * X-Ray dả dưa trên seed thế giới, quét bất đồng bộ để bảo vệ render thread.
 * - Hiện thông báo phát hiện khi tìm thấy mục tiêu theo seed
 * - Vẽ ESP arrow hướng tới mục tiêu
 * - Phát âm thanh khi tìm thấy
 */
public class SeedXRay extends Module {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final LongOpenHashSet targetBlocks = new LongOpenHashSet();

    public SeedXRay() {
        super("Seed X-Ray", "X-Ray dua tren seed bat dong bo", Category.MINING);
        setRadius(300.0f);
        setColor(0xFF0000FF);
    }

    @Override
    public void onEnable() {
        startScan();
    }

    @Override
    public void onDisable() {
        targetBlocks.clear();
    }

    @Override
    public void onTick() {
        if (isEnabled() && targetBlocks.isEmpty()) {
            startScan();
        }
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        renderFoundTargets(matrices, tickDelta);
    }

    private void renderFoundTargets(MatrixStack matrices, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        int radius = (int) getRadius();
        BlockPos center = mc.player.getBlockPos();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    long key = BlockPos.asLong(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (!targetBlocks.contains(key)) continue;

                    BlockPos pos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                    double dist = Math.sqrt(x * x + y * y + z * z);
                    if (dist > radius) continue;
                    DonutVault.LOGGER.debug("SeedXRay ESP arrow: at {}", pos);
                }
            }
        }
    }

    private void startScan() {
        executor.submit(() -> {
            var mc = MinecraftClient.getInstance();
            var player = mc.player;
            var world = mc.world;
            if (player == null || world == null) return;

            long seed = world.getSeed();
            int radius = (int) getRadius();
            BlockPos center = player.getBlockPos();

            // Su dung seed de xac dinh khoi can x-ray (stub logic)
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    for (int z = -radius; z <= radius; z++) {
                        BlockPos pos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                        long key = BlockPos.asLong(pos);
                        if (isTargetBySeed(seed, pos) && !targetBlocks.contains(key)) {
                            targetBlocks.add(key);
                            addNotification("Seed X-Ray", "Tìm thấy mục tiêu theo seed: " + pos);
                            addFoundTarget("Seed Target " + pos.getX() + "," + pos.getY() + "," + pos.getZ(),
                                    pos.getX(), pos.getY(), pos.getZ());
                        }
                    }
                }
            }
        });
    }

    private boolean isTargetBySeed(long seed, BlockPos pos) {
        // Logic xac dinh khoi duoc chon boi seed (stub)
        return false;
    }
}
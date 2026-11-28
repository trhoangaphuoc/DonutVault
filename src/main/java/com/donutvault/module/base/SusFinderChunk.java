package com.donutvault.module.base;

import com.donutvault.DonutVault;
import com.donutvault.module.Module;
import com.donutvault.module.Category;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.ChunkPos;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Sus Finder Chunk - Nhóm Base & Entity Detection.
 * Quét bất đồng bộ các chunk nghi ngờ (ít phổ biến, cóructur cả nhộc...)
 * - Hiện thông báo phát hiện khi tìm thấy chunk nghi ngờ
 * - Vẽ ESP arrow hướng tới chunk
 * - Phát âm thanh khi tìm thấy
 */
public class SusFinderChunk extends Module {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final LongOpenHashSet foundChunks = new LongOpenHashSet();

    public SusFinderChunk() {
        super("Sus Finder Chunk", "Tim chunk nghi ngờ bat dong bo", Category.BASE);
        setRadius(600.0f);
        setColor(0xFFFF0000);
    }

    @Override
    public void onEnable() {
        startScan();
    }

    @Override
    public void onDisable() {
        foundChunks.clear();
    }

    @Override
    public void onTick() {
        if (isEnabled()) {
            startScan();
        }
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        renderFoundChunks(matrices, tickDelta);
    }

    private void renderFoundChunks(MatrixStack matrices, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        List<FoundTarget> targets = getFoundTargets();
        if (targets.isEmpty()) return;

        int radius = (int) getRadius();
        BlockPos center = mc.player.getBlockPos();

        for (FoundTarget target : targets) {
            double dx = target.x - center.getX();
            double dz = target.z - center.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > radius) continue;
            DonutVault.LOGGER.debug("SusFinderChunk ESP arrow: {} at ({}, {})", target.name, target.x, target.z);
        }
    }

    private void startScan() {
        executor.submit(() -> {
            var mc = MinecraftClient.getInstance();
            var player = mc.player;
            var world = mc.world;
            if (player == null || world == null) return;

            int radius = (int) getRadius();
            BlockPos center = player.getBlockPos();

            for (int cx = -radius; cx <= radius; cx++) {
                for (int cz = -radius; cz <= radius; cz++) {
                    if (isSusChunk(center, cx, cz)) {
                        long key = ChunkPos.toLong(cx, cz);
                        if (!foundChunks.contains(key)) {
                            foundChunks.add(key);
                            addNotification("Sus Finder Chunk", "Tìm thấy chunk nghi ngờ: [" + cx + ", " + cz + "]");
                            double wx = center.getX() + cx * 16.0;
                            double wz = center.getZ() + cz * 16.0;
                            addFoundTarget("Chunk [" + cx + ", " + cz + "]", wx, center.getY(), wz);
                            DonutVault.LOGGER.info("Sus Finder Chunk: tim chunk nghi ngờ {} {}", cx, cz);
                        }
                    }
                }
            }
        });
    }

    private List<FoundTarget> getFoundTargets() {
        long now = System.currentTimeMillis();
        List<FoundTarget> result = new ArrayList<>();
        return result;
    }

    private static class FoundTarget {
        final String name;
        final double x, y, z;
        final long foundAt;

        FoundTarget(String name, double x, double y, double z) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.foundAt = System.currentTimeMillis();
        }
    }

    private boolean isSusChunk(BlockPos center, int cx, int cz) {
        return false; // stub
    }
}
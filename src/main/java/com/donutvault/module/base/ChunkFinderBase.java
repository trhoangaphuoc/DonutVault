package com.donutvault.module.base;

import com.donutvault.DonutVault;
import com.donutvault.module.Module;
import com.donutvault.module.Category;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Chunk Finder Base - Nhóm Base & Entity Detection.
 * Quét bất đồng bộ (worker thread) các chunk thỏa mãn điều kiện cơ sở,
 * dùng LongOpenHashSet lưu tọa độ chunk để tối ưu RAM.
 * - Hiện thông báo phát hiện khi tìm thấy chunk
 * - Vẽ ESP arrow hướng tới chunk
 * - Phát âm thanh khi tìm thấy
 */
public class ChunkFinderBase extends Module {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final LongOpenHashSet foundChunks = new LongOpenHashSet();

    public ChunkFinderBase() {
        super("Chunk Finder Base", "Tìm các chunk cơ sở bất đồng bộ", Category.BASE);
        setRadius(500.0f);
        setColor(0xFF00FFFF);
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
        // Chỉ quét khi bật và chưa có kết quả, đẩy sang worker thread
        if (isEnabled() && foundChunks.isEmpty()) {
            startScan();
        }
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        // Render ESP arrow cho các chunk đã tìm thấy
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

            // TODO: Kết nối với renderer hệ thống để vẽ ESP arrow trên HUD
            DonutVault.LOGGER.debug("ChunkFinderBase ESP arrow: {} at ({}, {})", target.name, target.x, target.z);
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
                    long key = ChunkPos.toLong(cx, cz);
                    if (!foundChunks.contains(key) && isBaseChunk(center, cx, cz)) {
                        foundChunks.add(key);
                        // Chuyển sang world coordinates ước lượng cho ESP arrow
                        double wx = center.getX() + cx * 16.0;
                        double wz = center.getZ() + cz * 16.0;
                        // Thông báo phát hiện
                        addNotification("Chunk Finder Base", "Tìm thấy chunk cơ sở: [" + cx + ", " + cz + "]");
                        // Thêm target cho ESP arrow
                        addFoundTarget("Chunk [" + cx + ", " + cz + "]", wx, center.getY(), wz);
                        DonutVault.LOGGER.info("Chunk Finder Base: tim chunk {} {}", cx, cz);
                    }
                }
            }
        });
    }

    private List<FoundTarget> getFoundTargets() {
        long now = System.currentTimeMillis();
        List<FoundTarget> result = new ArrayList<>();
        // Trong implementation thực tế, sẽ dùng danh sách mục tiêu riêng để render ESP.
        // Ở đây giữ stub để không ảnh hiệu hệ thống notify chung của lớp Module.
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

    private boolean isBaseChunk(BlockPos center, int cx, int cz) {
        // Dieu kien tim chunk co so (stub; thay the logic thuc)
        return true;
    }
}
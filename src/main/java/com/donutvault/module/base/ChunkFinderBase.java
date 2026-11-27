package com.donutvault.module.base;

import com.donutvault.DonutVault;
import com.donutvault.module.Category;
import com.donutvault.module.Module;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Chunk Finder Base - Nhóm Base & Entity Detection.
 * Quét bất đồng bộ (worker thread) các chunk thỏa mãn điều kiện cơ sở,
 * dùng LongOpenHashSet lưu tọa độ chunk để tối ưu RAM.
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
        // Render điểm đánh dấu chunk đã tìm (stub)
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
                        DonutVault.LOGGER.info("Chunk Finder Base: tim chunk {} {}", cx, cz);
                    }
                }
            }
        });
    }

    private boolean isBaseChunk(BlockPos center, int cx, int cz) {
        // Dieu kien tim chunk co so (stub; thay the logic thuc)
        return true;
    }
}

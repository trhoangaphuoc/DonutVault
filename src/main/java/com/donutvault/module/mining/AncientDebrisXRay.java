package com.donutvault.module.mining;

import com.donutvault.DonutVault;
import com.donutvault.module.Category;
import com.donutvault.module.Module;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ancient Debris X-Ray - Nhóm Mining & X-Ray.
 * Quét bất đồng bộ các khối Ancient Debris, lưu tọa độ bằng LongOpenHashSet.
 */
public class AncientDebrisXRay extends Module {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final LongOpenHashSet foundDebris = new LongOpenHashSet();

    public AncientDebrisXRay() {
        super("Ancient Debris X-Ray", "X-Ray Ancient Debris bat dong bo", Category.MINING);
        setRadius(200.0f);
        setColor(0xFFFF00FF);
    }

    @Override
    public void onEnable() {
        startScan();
    }

    @Override
    public void onDisable() {
        foundDebris.clear();
    }

    @Override
    public void onTick() {
        if (isEnabled() && foundDebris.isEmpty()) {
            startScan();
        }
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        // Render khung Ancient Debris (stub)
    }

    private void startScan() {
        executor.submit(() -> {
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
                        if (state.isOf(Blocks.ANCIENT_DEBRIS)) {
                            long key = BlockPos.asLong(pos);
                            foundDebris.add(key);
                            DonutVault.LOGGER.info("Ancient Debris X-Ray: tim {} {}", pos.getX(), pos.getZ());
                        }
                    }
                }
            }
        });
    }
}

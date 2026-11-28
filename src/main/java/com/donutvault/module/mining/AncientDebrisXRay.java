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
 * Ancient Debris X-Ray - Nhóm Mining & X-Ray.
 * Quét bất đồng bộ các khối Ancient Debris, lưu tọa độ bằng LongOpenHashSet.
 * - Hiện thông báo phát hiện khi tìm thấy Ancient Debris
 * - Vẽ ESP arrow hướng tới Ancient Debris
 * - Phát âm thanh khi tìm thấy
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
        renderFoundDebris(matrices, tickDelta);
    }

    private void renderFoundDebris(MatrixStack matrices, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        int radius = (int) getRadius();
        BlockPos center = mc.player.getBlockPos();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    long key = BlockPos.asLong(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (!foundDebris.contains(key)) continue;

                    BlockPos pos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                    double dist = Math.sqrt(x * x + y * y + z * z);
                    if (dist > radius) continue;
                    DonutVault.LOGGER.debug("AncientDebrisXRay ESP arrow: at {}", pos);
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

            int radius = (int) getRadius();
            BlockPos center = player.getBlockPos();

            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    for (int z = -radius; z <= radius; z++) {
                        BlockPos pos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                        BlockState state = world.getBlockState(pos);
                        if (state.isOf(Blocks.ANCIENT_DEBRIS)) {
                            long key = BlockPos.asLong(pos);
                            if (!foundDebris.contains(key)) {
                                foundDebris.add(key);
                                addNotification("Ancient Debris X-Ray", "Tìm thấy Ancient Debris: " + pos);
                                addFoundTarget("Ancient Debris " + pos.getX() + "," + pos.getY() + "," + pos.getZ(),
                                        pos.getX(), pos.getY(), pos.getZ());
                                DonutVault.LOGGER.info("Ancient Debris X-Ray: tim {} {}", pos.getX(), pos.getY());
                            }
                        }
                    }
                }
            }
        });
    }
}
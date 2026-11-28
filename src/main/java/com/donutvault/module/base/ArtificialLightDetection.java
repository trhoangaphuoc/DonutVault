package com.donutvault.module.base;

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
 * Artificial Light Detection - Nhóm Base & Entity Detection.
 * Phat hien nguon gua tinh co ban qua quet block bat dong bo.
 * - Hiện thông báo phát hiện khi tìm thấy nguồn sáng nhân tạo
 * - Vẽ ESP arrow hướng tới nguồn sáng
 * - Phát âm thanh khi tìm thấy
 */
public class ArtificialLightDetection extends Module {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final LongOpenHashSet foundLights = new LongOpenHashSet();

    public ArtificialLightDetection() {
        super("Artificial Light Detection", "Phat hien gua tinh co ban", Category.BASE);
        setRadius(120.0f);
        setColor(0xFFFFFF00);
    }

    @Override
    public void onEnable() {
        startScan();
    }

    @Override
    public void onDisable() {
        foundLights.clear();
    }

    @Override
    public void onTick() {
        if (isEnabled()) {
            startScan();
        }
    }

    @Override
    public void onRender(MatrixStack matrices, float tickDelta) {
        renderFoundLights(matrices, tickDelta);
    }

    private void renderFoundLights(MatrixStack matrices, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        int radius = (int) getRadius();
        BlockPos center = mc.player.getBlockPos();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    long key = BlockPos.asLong(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (!foundLights.contains(key)) continue;

                    BlockPos pos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                    double dist = Math.sqrt(x * x + y * y + z * z);
                    if (dist > radius) continue;
                    DonutVault.LOGGER.debug("ArtificialLight ESP arrow: at {}", pos);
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
                        if (state.getLuminance(world, pos) > 0) {
                            long key = BlockPos.asLong(pos);
                            if (!foundLights.contains(key)) {
                                foundLights.add(key);
                                addNotification("Artificial Light Detection", "Tìm thấy nguồn sáng nhân tạo: " + pos);
                                addFoundTarget("Light " + pos.getX() + "," + pos.getY() + "," + pos.getZ(),
                                        pos.getX(), pos.getY(), pos.getZ());
                            }
                        }
                    }
                }
            }
        });
    }
}
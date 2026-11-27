package com.donutvault.module;

import com.donutvault.DonutVault;
import com.donutvault.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Quản lý tự động các tính năng (module): đăng ký, bật/tắt, chạy tick/render,
 * lưu/tải cấu hình. Danh sách module dùng CopyOnWriteArrayList để an toàn khi
 * duyệt trong vòng lặp tick/render.
 */
public class ModuleManager {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final Config config;
    private final List<Module> modules = new CopyOnWriteArrayList<>();

    public ModuleManager(Config config) {
        this.config = config;
    }

    /**
     * Đăng ký toàn bộ module của dự án. Nên gọi trước loadAll().
     */
    public void registerDefaults() {
        // Visuals & ESP
        register(new NightVision());
        register(new Freecam());
        register(new ChestESP());
        register(new ESP Spawner());
        // Base & Entity Detection
        register(new ChunkFinderBase());
        register(new SusFinderChunk());
        register(new ArtificialLightDetection());
        register(new RedstoneSoundDetection());
        register(new VillagerDetection());
        // Mining & X-Ray
        register(new AncientDebrisXRay());
        register(new SeedXRay());
    }

    /**
     * Đăng ký một module mới vào danh sách quản lý.
     */
    public void register(Module module) {
        modules.add(module);
        module.loadConfig(config);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .toList();
    }

    public Optional<Module> getModule(String name) {
        return modules.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module module : modules) {
            if (clazz.isInstance(module)) {
                return (T) module;
            }
        }
        return null;
    }

    /**
     * Chạy onTick của mọi module đang bật. Gọi từ ClientTickEvents.END_CLIENT_TICK.
     */
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        for (Module module : modules) {
            if (module.isEnabled()) {
                try {
                    module.onTick();
                } catch (Exception e) {
                    DonutVault.LOGGER.error("Lỗi tick module {}: {}", module.getName(), e.getMessage(), e);
                }
            }
        }
    }

    /**
     * Chạy onRender của mọi module đang bật. Gọi từ HudRenderCallback.
     */
    public void onRender(MatrixStack matrices, float tickDelta) {
        if (mc.player == null || mc.world == null) {
            return;
        }
        for (Module module : modules) {
            if (module.isEnabled()) {
                try {
                    module.onRender(matrices, tickDelta);
                } catch (Exception e) {
                    DonutVault.LOGGER.error("Lỗi render module {}: {}", module.getName(), e.getMessage(), e);
                }
            }
        }
    }

    public void loadAll() {
        for (Module module : modules) {
            module.loadConfig(config);
        }
    }

    public void saveAll() {
        for (Module module : modules) {
            module.saveConfig(config);
        }
        config.save();
    }
}

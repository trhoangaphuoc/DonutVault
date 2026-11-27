package com.donutvault;

import com.donutvault.config.Config;
import com.donutvault.module.Module;
import com.donutvault.module.visuals.NightVision;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.util.math.MatrixStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DonutVault implements ClientModInitializer {
    public static final String MOD_ID = "donutvault";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static DonutVault instance;
    public final Config config;
    public final ModuleManager moduleManager;

    public DonutVault() {
        instance = this;
        this.config = new Config(MOD_ID);
        this.moduleManager = new ModuleManager(config);
    }

    public static DonutVault getInstance() {
        return instance;
    }

    @Override
    public void onInitializeClient() {
        LOGGER.info("DonutVault đang khởi tạo...");

        // Đăng ký module đầu tiên
        moduleManager.register(new NightVision());
        moduleManager.loadAll();

        // Vòng lặp tick & render của Fabric (chạy trên main thread, không phải render thread)
        ClientTickEvents.END_CLIENT_TICK.register(client -> moduleManager.onTick());
        HudRenderCallback.EVENT.register((matrices, tickDelta) -> moduleManager.onRender(matrices, tickDelta));

        LOGGER.info("DonutVault đã khởi tạo xong.");
    }
}

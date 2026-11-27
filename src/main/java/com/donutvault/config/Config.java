package com.donutvault.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Lưu cấu hình đơn giản dưới dạng file JSON. Mỗi module tự lưu/tải trạng thái
 * (bật/tắt, màu, bán kính, phím tắt) của riêng nó qua {@link Module#saveConfig}
 * / {@link Module#loadConfig}.
 */
public class Config {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path path;
    private final JsonObject data = new JsonObject();

    public Config(String modId) {
        this.path = Paths.get("config", modId + ".json");
        load();
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, T defaultValue) {
        if (!data.has(key)) {
            return defaultValue;
        }
        JsonElement el = data.get(key);
        if (defaultValue instanceof Boolean) {
            return (T) Boolean.valueOf(el.getAsBoolean());
        }
        if (defaultValue instanceof Integer) {
            return (T) Integer.valueOf(el.getAsInt());
        }
        if (defaultValue instanceof Float) {
            return (T) Float.valueOf(el.getAsFloat());
        }
        if (defaultValue instanceof String) {
            return (T) el.getAsString();
        }
        return defaultValue;
    }

    public void set(String key, Object value) {
        if (value instanceof Boolean) {
            data.addProperty(key, (Boolean) value);
        } else if (value instanceof Integer) {
            data.addProperty(key, (Integer) value);
        } else if (value instanceof Float) {
            data.addProperty(key, (Float) value);
        } else if (value instanceof String) {
            data.addProperty(key, (String) value);
        }
    }

    public void load() {
        try {
            if (Files.isReadable(path)) {
                JsonElement el = JsonParser.parseReader(
                        new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8));
                if (el.isJsonObject()) {
                    data.getAsJsonObject().entrySet().clear();
                    el.getAsJsonObject().entrySet().forEach(entry ->
                            data.add(entry.getKey(), entry.getValue()));
                }
            }
        } catch (Exception ignored) {
            // File config chưa tồn tại hoặc hỏng → dùng giá trị mặc định
        }
    }

    public void save() {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (OutputStreamWriter w = new OutputStreamWriter(
                    Files.newOutputStream(path), StandardCharsets.UTF_8)) {
                gson.toJson(data, w);
            }
        } catch (Exception ignored) {
            // Bỏ qua lỗi ghi config
        }
    }
}

package com.cad.optimizer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public final class CadManagementScreen extends Screen {
    private final Screen parent;
    private String status = "Версия: " + currentVersion() + " · проверка не выполнялась";
    private String releaseUrl = "https://github.com/TheCadIsMyName/-Cad-Optimizer/releases";
    private boolean checking;

    public CadManagementScreen(Screen parent) {
        super(Component.literal("Управление Oxygen"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = Math.min(220, width - 24);
        int x = (width - w) / 2;
        int y = Math.max(54, height / 2 - 42);

        addRenderableWidget(Button.builder(Component.literal(
                CadConfig.enabled ? "Отключить функции Oxygen" : "Включить функции Oxygen"), b -> {
            CadConfig.enabled = !CadConfig.enabled;
            CadConfig.save();
            b.setMessage(Component.literal(CadConfig.enabled
                    ? "Отключить функции Oxygen" : "Включить функции Oxygen"));
            status = CadConfig.enabled
                    ? "Игровые функции Oxygen включены."
                    : "HUD и PvP-функции выключены. Сам мод выгружается только после перезапуска.";
        }).bounds(x, y, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Проверить обновления"), b -> checkUpdates())
                .bounds(x, y + 28, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Скопировать ссылку на загрузки"), b -> {
            Minecraft.getInstance().keyboardHandler.setClipboard(releaseUrl);
            status = "Ссылка на загрузки скопирована в буфер обмена.";
        }).bounds(x, y + 56, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(x, height - 28, 100, 20).build());
    }

    private void checkUpdates() {
        if (checking) return;
        checking = true;
        status = "Проверка GitHub Releases…";
        CompletableFuture.runAsync(() -> {
            String result;
            String url = "https://github.com/TheCadIsMyName/-Cad-Optimizer/releases";
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(
                        "https://api.github.com/repos/TheCadIsMyName/-Cad-Optimizer/releases/latest")
                        .openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(6000);
                connection.setReadTimeout(6000);
                connection.setRequestProperty("Accept", "application/vnd.github+json");
                connection.setRequestProperty("User-Agent", "Oxygen-Minecraft-Mod");
                int code = connection.getResponseCode();
                if (code == 404) {
                    result = "Публичного релиза пока нет. Проверь страницу загрузок.";
                } else if (code != 200) {
                    result = "GitHub вернул HTTP " + code + ".";
                } else {
                    try (InputStreamReader reader = new InputStreamReader(
                            connection.getInputStream(), StandardCharsets.UTF_8)) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        String latest = json.has("tag_name") ? json.get("tag_name").getAsString() : "unknown";
                        url = json.has("html_url") ? json.get("html_url").getAsString() : url;
                        result = latest.equalsIgnoreCase(currentVersion())
                                ? "Установлена последняя версия: " + latest
                                : "Доступен релиз " + latest + " · установлена " + currentVersion()
                                  + ". Открой страницу релиза для загрузки.";
                    }
                }
                connection.disconnect();
            } catch (Exception e) {
                result = "Не удалось проверить обновления: " + e.getClass().getSimpleName()
                        + ". Проверь интернет и попробуй снова.";
            }
            final String finalResult = result;
            final String finalUrl = url;
            Minecraft.getInstance().execute(() -> {
                status = finalResult;
                releaseUrl = finalUrl;
                checking = false;
            });
        });
    }

    private static String currentVersion() {
        return FabricLoader.getInstance().getModContainer(CadOptimizerClient.MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, width, height, 0xFF101722);
        graphics.centeredText(font, title, width / 2, 14, 0xFFEAF4FF);
        graphics.centeredText(font, Component.literal(status), width / 2, Math.max(34, height / 2 + 54),
                0xFFB9CDE0);
        graphics.centeredText(font, Component.literal(
                "Полная выгрузка мода требует перезапуска Minecraft."), width / 2,
                Math.max(48, height / 2 + 70), 0xFF829BB2);
        super.extractRenderState(graphics);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}

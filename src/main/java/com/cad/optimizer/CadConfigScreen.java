package com.cad.optimizer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class CadConfigScreen extends Screen {
    private final Screen parent;

    public CadConfigScreen(Screen parent) {
        super(Component.literal("Cad Optimizer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int gap = 8;
        int buttonWidth = Math.max(112, Math.min(190, (width - 28 - gap) / 2));
        int left = (width - buttonWidth * 2 - gap) / 2;
        int right = left + buttonWidth + gap;
        int top = 30;
        int row = 22;

        addToggle("FPS", CadConfig.showFps, left, top, buttonWidth, v -> CadConfig.showFps = v);
        addToggle("Бег / плавание", CadConfig.showMovement, right, top, buttonWidth, v -> CadConfig.showMovement = v);
        addToggle("Координаты", CadConfig.showCoordinates, left, top + row, buttonWidth, v -> CadConfig.showCoordinates = v);
        addToggle("PvP режим", CadConfig.pvpMode, right, top + row, buttonWidth, v -> CadConfig.pvpMode = v);
        addToggle("Яркость", CadConfig.brighterWorld, left, top + row * 2, buttonWidth, v -> CadConfig.brighterWorld = v);

        addRenderableWidget(new ValueSlider(left, top + row * 3, width - left * 2, 20,
                "Яркость", CadConfig.brightnessPercent / 100.0, 100, "%", value -> {
            CadConfig.brightnessPercent = (int) Math.round(value * 100);
        }));

        addButton(opacityLabel(), left, top + row * 4, buttonWidth, b -> {
            CadConfig.backgroundOpacity = CadConfig.backgroundOpacity >= 75 ? 0 : CadConfig.backgroundOpacity + 25;
            b.setMessage(opacityLabel());
            CadConfig.save();
        });
        addButton(scaleLabel(selectedName(), selectedScale()), right, top + row * 4, buttonWidth, b -> {
            setSelectedScale(nextScale(selectedScale()));
            b.setMessage(scaleLabel(selectedName(), selectedScale()));
            CadConfig.save();
        });

        addButton(Component.literal("Перемещать: " + selectedName()), left, top + row * 5, width - left * 2, b -> {
            CadConfig.selectedHudElement = (CadConfig.selectedHudElement + 1) % 3;
            b.setMessage(Component.literal("Перемещать: " + selectedName()));
            rebuildPositionSliders();
        });

        addPositionSliders(left, top + row * 6, width - left * 2);
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds((width - 120) / 2, height - 25, 120, 20).build());
    }

    private void addPositionSliders(int x, int y, int w) {
        int[] pos = getSelectedPosition();
        int maxX = Math.max(1, width - 100);
        int maxY = Math.max(1, height - 30);
        addRenderableWidget(new ValueSlider(x, y, (w - 8) / 2, 20, "X", pos[0] / (double) maxX, maxX, " px", value -> {
            setSelectedPosition((int) Math.round(value * maxX), getSelectedPosition()[1]);
        }));
        addRenderableWidget(new ValueSlider(x + (w - 8) / 2 + 8, y, (w - 8) / 2, 20, "Y", pos[1] / (double) maxY, maxY, " px", value -> {
            setSelectedPosition(getSelectedPosition()[0], (int) Math.round(value * maxY));
        }));
    }

    private void rebuildPositionSliders() {
        clearWidgets();
        init();
    }

    private int[] getSelectedPosition() {
        return switch (CadConfig.selectedHudElement) {
            case 1 -> new int[]{CadConfig.movementX, CadConfig.movementY};
            case 2 -> new int[]{CadConfig.coordinatesX, CadConfig.coordinatesY};
            default -> new int[]{CadConfig.fpsX, CadConfig.fpsY};
        };
    }

    private void setSelectedPosition(int x, int y) {
        switch (CadConfig.selectedHudElement) {
            case 1 -> { CadConfig.movementX = x; CadConfig.movementY = y; }
            case 2 -> { CadConfig.coordinatesX = x; CadConfig.coordinatesY = y; }
            default -> { CadConfig.fpsX = x; CadConfig.fpsY = y; }
        }
    }

    private int selectedScale() {
        return switch (CadConfig.selectedHudElement) {
            case 1 -> CadConfig.movementScale;
            case 2 -> CadConfig.coordinatesScale;
            default -> CadConfig.fpsScale;
        };
    }

    private void setSelectedScale(int value) {
        int scale = Math.max(50, Math.min(200, value));
        switch (CadConfig.selectedHudElement) {
            case 1 -> CadConfig.movementScale = scale;
            case 2 -> CadConfig.coordinatesScale = scale;
            default -> CadConfig.fpsScale = scale;
        }
    }

    private String selectedName() {
        return switch (CadConfig.selectedHudElement) {
            case 1 -> "Бег / плавание";
            case 2 -> "Координаты";
            default -> "FPS";
        };
    }

    private void addToggle(String name, boolean initial, int x, int y, int w,
                           java.util.function.Consumer<Boolean> setter) {
        addRenderableWidget(Button.builder(toggleLabel(name, initial), b -> {
            boolean next = !toggleValue(name);
            setter.accept(next);
            b.setMessage(toggleLabel(name, next));
            CadConfig.save();
        }).bounds(x, y, w, 20).build());
    }

    private boolean toggleValue(String name) {
        return switch (name) {
            case "FPS" -> CadConfig.showFps;
            case "Бег / плавание" -> CadConfig.showMovement;
            case "PvP режим" -> CadConfig.pvpMode;
            case "Яркость" -> CadConfig.brighterWorld;
            default -> CadConfig.showCoordinates;
        };
    }

    private static Component toggleLabel(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    private void addButton(Component label, int x, int y, int w, java.util.function.Consumer<Button> action) {
        addRenderableWidget(Button.builder(label, action::accept).bounds(x, y, w, 20).build());
    }

    private static int nextScale(int value) { return value >= 175 ? 75 : value + 25; }
    private static Component scaleLabel(String name, int value) { return Component.literal(name + ": " + value + "%"); }
    private static Component opacityLabel() { return Component.literal("Прозрачность фона: " + CadConfig.backgroundOpacity + "%"); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        extractBackground(graphics);
        graphics.centeredText(font, title, width / 2, 8, 0xFFFFFFFF);

        int previewY = Math.min(height - 52, 222);
        graphics.fill(12, previewY, width - 12, previewY + 32, 0x66000000);
        String preview = switch (CadConfig.selectedHudElement) {
            case 1 -> "SPRINT / SWIM";
            case 2 -> "XYZ: 120.5 / 64.0 / -32.5";
            default -> "FPS: 60";
        };
        graphics.text(font, "Предпросмотр: " + preview, 20, previewY + 11, 0xFFFFFFFF);

        java.util.List<String> detected = new java.util.ArrayList<>();
        for (String id : java.util.List.of("sodium", "lithium", "ferritecore", "immediatelyfast")) {
            if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(id)) detected.add(id);
        }
        String mods = detected.isEmpty() ? "не обнаружены" : String.join(", ", detected);
        graphics.text(font, "Установлены: " + mods, 12, previewY + 37, 0xFFB8B8B8);
        graphics.text(font, "Пока это только обнаружение модов.", 12, previewY + 49, 0xFFB8B8B8);
        super.extractRenderState(graphics);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean handled = super.mouseReleased(event);
        CadConfig.save();
        return handled;
    }

    @Override
    public void onClose() {
        CadConfig.save();
        minecraft.gui.setScreen(parent);
    }

    private static final class ValueSlider extends AbstractSliderButton {
        private final String label;
        private final java.util.function.DoubleConsumer consumer;
        private final int displayMax;
        private final String suffix;

        private ValueSlider(int x, int y, int width, int height, String label, double value,
                            int displayMax, String suffix, java.util.function.DoubleConsumer consumer) {
            super(x, y, width, height, Component.empty(), Math.max(0.0, Math.min(1.0, value)));
            this.label = label;
            this.displayMax = displayMax;
            this.suffix = suffix;
            this.consumer = consumer;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(label + ": " + Math.round(value * displayMax) + suffix));
        }

        @Override
        protected void applyValue() {
            consumer.accept(value);
        }
    }
}

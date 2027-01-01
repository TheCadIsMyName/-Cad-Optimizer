package com.cad.optimizer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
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
        int buttonWidth = Math.max(120, Math.min(190, (width - 28 - gap) / 2));
        int left = (width - buttonWidth * 2 - gap) / 2;
        int right = left + buttonWidth + gap;
        int top = 32;
        int row = 23;

        // Two-column layout keeps the title visible and avoids the old tall,
        // single-column menu overflowing on narrow mobile screens.
        addToggle("FPS", CadConfig.showFps, left, top, buttonWidth,
                v -> CadConfig.showFps = v);
        addToggle("Бег / плавание", CadConfig.showMovement, right, top, buttonWidth,
                v -> CadConfig.showMovement = v);
        addToggle("Координаты", CadConfig.showCoordinates, left, top + row, buttonWidth,
                v -> CadConfig.showCoordinates = v);
        addToggle("PvP режим", CadConfig.pvpMode, left, top + row * 5, buttonWidth,
                v -> CadConfig.pvpMode = v);
        addToggle("Повышенная яркость", CadConfig.brighterWorld, right, top + row * 5, buttonWidth,
                v -> CadConfig.brighterWorld = v);
        addButton(opacityLabel(), right, top + row, buttonWidth, b -> {
            CadConfig.backgroundOpacity = CadConfig.backgroundOpacity >= 75
                    ? 0 : CadConfig.backgroundOpacity + 25;
            b.setMessage(opacityLabel());
            CadConfig.save();
        });

        addButton(positionLabel("FPS"), left, top + row * 2, buttonWidth, b -> {
            int[] p = nextPosition(CadConfig.fpsX, CadConfig.fpsY);
            CadConfig.fpsX = p[0]; CadConfig.fpsY = p[1];
            b.setMessage(positionLabel("FPS")); CadConfig.save();
        });
        addButton(sizeLabel("FPS", CadConfig.fpsScale), right, top + row * 2, buttonWidth, b -> {
            CadConfig.fpsScale = nextScale(CadConfig.fpsScale);
            b.setMessage(sizeLabel("FPS", CadConfig.fpsScale)); CadConfig.save();
        });

        addButton(positionLabel("Движение"), left, top + row * 3, buttonWidth, b -> {
            int[] p = nextPosition(CadConfig.movementX, CadConfig.movementY);
            CadConfig.movementX = p[0]; CadConfig.movementY = p[1];
            b.setMessage(positionLabel("Движение")); CadConfig.save();
        });
        addButton(sizeLabel("Движение", CadConfig.movementScale), right, top + row * 3, buttonWidth, b -> {
            CadConfig.movementScale = nextScale(CadConfig.movementScale);
            b.setMessage(sizeLabel("Движение", CadConfig.movementScale)); CadConfig.save();
        });

        addButton(positionLabel("Координаты"), left, top + row * 4, buttonWidth, b -> {
            int[] p = nextPosition(CadConfig.coordinatesX, CadConfig.coordinatesY);
            CadConfig.coordinatesX = p[0]; CadConfig.coordinatesY = p[1];
            b.setMessage(positionLabel("Координаты")); CadConfig.save();
        });
        addButton(sizeLabel("Координаты", CadConfig.coordinatesScale), right, top + row * 4, buttonWidth, b -> {
            CadConfig.coordinatesScale = nextScale(CadConfig.coordinatesScale);
            b.setMessage(sizeLabel("Координаты", CadConfig.coordinatesScale)); CadConfig.save();
        });

        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds((width - 120) / 2, height - 25, 120, 20).build());
    }

    private void addToggle(String name, boolean initial, int x, int y, int w,
                           java.util.function.Consumer<Boolean> setter) {
        addRenderableWidget(Button.builder(toggleLabel(name, initial), b -> {
            boolean next = !initialValue(name);
            setter.accept(next);
            b.setMessage(toggleLabel(name, next));
            CadConfig.save();
        }).bounds(x, y, w, 20).build());
    }

    private boolean initialValue(String name) {
        return switch (name) {
            case "FPS" -> CadConfig.showFps;
            case "Бег / плавание" -> CadConfig.showMovement;
            case "PvP режим" -> CadConfig.pvpMode;
            case "Повышенная яркость" -> CadConfig.brighterWorld;
            default -> CadConfig.showCoordinates;
        };
    }

    private static Component toggleLabel(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    private void addButton(Component label, int x, int y, int w,
                           java.util.function.Consumer<Button> action) {
        addRenderableWidget(Button.builder(label, action::accept).bounds(x, y, w, 20).build());
    }

    private int[] nextPosition(int x, int y) {
        boolean rightSide = x > width / 2;
        boolean bottomSide = y > height / 2;
        if (!rightSide && !bottomSide) return new int[]{width - 100, 4};
        if (rightSide && !bottomSide) return new int[]{4, height - 24};
        if (!rightSide) return new int[]{width - 100, height - 24};
        return new int[]{4, 4};
    }

    private static int nextScale(int value) {
        return value >= 150 ? 75 : value + 25;
    }

    private static Component positionLabel(String name) {
        return Component.literal(name + ": позиция");
    }

    private static Component sizeLabel(String name, int value) {
        return Component.literal(name + ": " + value + "%");
    }

    private static Component opacityLabel() {
        return Component.literal("Фон: " + CadConfig.backgroundOpacity + "%");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        extractBackground(graphics);
        graphics.centeredText(font, title, width / 2, 8, 0xFFFFFFFF);
        super.extractRenderState(graphics);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
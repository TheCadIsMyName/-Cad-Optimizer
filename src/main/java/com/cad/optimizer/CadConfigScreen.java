package com.cad.optimizer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class CadConfigScreen extends Screen {
    private final Screen parent;
    private final List<Control> controls = new ArrayList<>();
    private int scrollOffset;
    private int maxScroll;

    private record Control(AbstractWidget widget, int baseY) {}

    public CadConfigScreen(Screen parent) {
        super(Component.literal("Oxygen"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        controls.clear();
        int gap = 8;
        int buttonWidth = Math.max(112, Math.min(190, (width - 28 - gap) / 2));
        int left = (width - buttonWidth * 2 - gap) / 2;
        int right = left + buttonWidth + gap;
        int top = 30;
        int row = 22;

        // Keep movement control prominent and full-width so it is easy to find on mobile.
        addToggle("Бег / плавание (HUD)", CadConfig.showMovement, left, top, width - left * 2, v -> CadConfig.showMovement = v);
        addToggle("FPS", CadConfig.showFps, left, top + row, buttonWidth, v -> CadConfig.showFps = v);
        addToggle("Координаты", CadConfig.showCoordinates, right, top + row, buttonWidth, v -> CadConfig.showCoordinates = v);
        addControl(Button.builder(Component.literal("PvP Mode — настройки"), b -> minecraft.gui.setScreen(new CadPvpScreen(this)))
                .bounds(left, top + row * 2, buttonWidth, 20).build());
        addToggle("Яркость", CadConfig.brighterWorld, right, top + row * 2, buttonWidth, v -> CadConfig.brighterWorld = v);

        addToggle("Speed Display", CadConfig.showSpeed, left, top + row * 3, width - left * 2, v -> CadConfig.showSpeed = v);
        addToggle("Ping Display", CadConfig.showPing, left, top + row * 4, width - left * 2, v -> CadConfig.showPing = v);
        addControl(Button.builder(Component.literal("Управление Oxygen"), b -> minecraft.gui.setScreen(new CadManagementScreen(this)))
                .bounds(left, top + row * 5, width - left * 2, 20).build());

        addControl(new ValueSlider(left, top + row * 5, width - left * 2, 20,
                "Яркость", CadConfig.brightnessPercent / 100.0, 100, "%", value -> {
            CadConfig.brightnessPercent = (int) Math.round(value * 100);
            CadConfig.save();
        }));

        addButton(opacityLabel(), left, top + row * 7, buttonWidth, b -> {
            CadConfig.backgroundOpacity = CadConfig.backgroundOpacity >= 75 ? 0 : CadConfig.backgroundOpacity + 25;
            b.setMessage(opacityLabel());
            CadConfig.save();
        });
        addButton(scaleLabel(selectedName(), selectedScale()), right, top + row * 6, buttonWidth, b -> {
            setSelectedScale(nextScale(selectedScale()));
            b.setMessage(scaleLabel(selectedName(), selectedScale()));
            CadConfig.save();
        });

        addButton(Component.literal("Настроить элемент HUD: " + selectedName()), left, top + row * 8, width - left * 2, b -> {
            CadConfig.selectedHudElement = (CadConfig.selectedHudElement + 1) % 5;
            b.setMessage(Component.literal("Настроить элемент HUD: " + selectedName()));
            rebuildPositionSliders();
            CadConfig.save();
        });

        addPositionSliders(left, top + row * 9, width - left * 2);

        addControl(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds((width - 120) / 2, height - 25, 120, 20).build());
        updateScrollBounds();
    }

    private <T extends AbstractWidget> T addControl(T widget) {
        addRenderableWidget(widget);
        controls.add(new Control(widget, widget.getY()));
        return widget;
    }

    private void updateScrollBounds() {
        int previewBaseY = 30 + 22 * 10 + 8;
        int contentBottom = previewBaseY + 32 + 4 + 24;
        int viewportTop = 29;
        int viewportBottom = Math.max(viewportTop + 24, height - 32);
        maxScroll = Math.max(0, contentBottom - viewportBottom);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
        for (Control control : controls) {
            AbstractWidget widget = control.widget();
            if (widget.getMessage().getString().equals("Назад")) continue;
            int y = control.baseY() - scrollOffset;
            boolean insideViewport = y >= viewportTop && y + widget.getHeight() <= viewportBottom;
            widget.setY(insideViewport ? y : -1000);
            widget.active = insideViewport;
        }
    }

    private void addPositionSliders(int x, int y, int w) {
        int[] pos = getSelectedPosition();
        int maxX = Math.max(1, width - 100);
        int maxY = Math.max(1, height - 30);
        addControl(new ValueSlider(x, y, (w - 8) / 2, 20, "X", pos[0] / (double) maxX, maxX, " px", value -> {
            setSelectedPosition((int) Math.round(value * maxX), getSelectedPosition()[1]);
            CadConfig.save();
        }));
        addControl(new ValueSlider(x + (w - 8) / 2 + 8, y, (w - 8) / 2, 20, "Y", pos[1] / (double) maxY, maxY, " px", value -> {
            setSelectedPosition(getSelectedPosition()[0], (int) Math.round(value * maxY));
            CadConfig.save();
        }));
    }

    private void rebuildPositionSliders() {
        clearWidgets();
        controls.clear();
        init();
    }

    private int[] getSelectedPosition() {
        return switch (CadConfig.selectedHudElement) {
            case 1 -> new int[]{CadConfig.movementX, CadConfig.movementY};
            case 2 -> new int[]{CadConfig.coordinatesX, CadConfig.coordinatesY};
            case 3 -> new int[]{CadConfig.speedX, CadConfig.speedY};
            case 4 -> new int[]{CadConfig.pingX, CadConfig.pingY};
            default -> new int[]{CadConfig.fpsX, CadConfig.fpsY};
        };
    }

    private void setSelectedPosition(int x, int y) {
        switch (CadConfig.selectedHudElement) {
            case 1 -> { CadConfig.movementX = x; CadConfig.movementY = y; }
            case 2 -> { CadConfig.coordinatesX = x; CadConfig.coordinatesY = y; }
            case 3 -> { CadConfig.speedX = x; CadConfig.speedY = y; }
            case 4 -> { CadConfig.pingX = x; CadConfig.pingY = y; }
            default -> { CadConfig.fpsX = x; CadConfig.fpsY = y; }
        }
    }

    private int selectedScale() {
        return switch (CadConfig.selectedHudElement) {
            case 1 -> CadConfig.movementScale;
            case 2 -> CadConfig.coordinatesScale;
            case 3 -> CadConfig.speedScale;
            case 4 -> CadConfig.pingScale;
            default -> CadConfig.fpsScale;
        };
    }

    private void setSelectedScale(int value) {
        int scale = Math.max(50, Math.min(200, value));
        switch (CadConfig.selectedHudElement) {
            case 1 -> CadConfig.movementScale = scale;
            case 2 -> CadConfig.coordinatesScale = scale;
            case 3 -> CadConfig.speedScale = scale;
            case 4 -> CadConfig.pingScale = scale;
            default -> CadConfig.fpsScale = scale;
        }
    }

    private String selectedName() {
        return switch (CadConfig.selectedHudElement) {
            case 1 -> "Бег / плавание";
            case 2 -> "Координаты";
            case 3 -> "Speed Display";
            case 4 -> "Ping Display";
            default -> "FPS";
        };
    }

    private void addToggle(String name, boolean initial, int x, int y, int w,
                           java.util.function.Consumer<Boolean> setter) {
        addControl(Button.builder(toggleLabel(name, initial), b -> {
            boolean next = !toggleValue(name);
            setter.accept(next);
            b.setMessage(toggleLabel(name, next));
            CadConfig.save();
        }).bounds(x, y, w, 20).build());
    }

    private boolean toggleValue(String name) {
        return switch (name) {
            case "FPS" -> CadConfig.showFps;
            case "Бег / плавание (HUD)" -> CadConfig.showMovement;
            case "PvP режим" -> CadConfig.pvpMode;
            case "Яркость" -> CadConfig.brighterWorld;
            case "Speed Display" -> CadConfig.showSpeed;
            case "Ping Display" -> CadConfig.showPing;
            default -> CadConfig.showCoordinates;
        };
    }

    private static Component toggleLabel(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    private void addButton(Component label, int x, int y, int w, java.util.function.Consumer<Button> action) {
        addControl(Button.builder(label, action::accept).bounds(x, y, w, 20).build());
    }

    private static int nextScale(int value) { return value >= 175 ? 75 : value + 25; }
    private static Component scaleLabel(String name, int value) { return Component.literal(name + ": " + value + "%"); }
    private static Component opacityLabel() { return Component.literal("Прозрачность фона: " + CadConfig.backgroundOpacity + "%"); }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (maxScroll > 0 && mouseY >= 28 && mouseY < height - 32) {
            int next = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.round(verticalAmount * 24.0)));
            if (next != scrollOffset) {
                scrollOffset = next;
                updateScrollBounds();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        extractBackground(graphics);
        graphics.fill(0, 0, width, height, 0xFF101722);
        graphics.fill(8, 27, width - 8, Math.max(62, height - 31), 0xFF172333);
        graphics.fill(8, 27, width - 8, 29, 0xFF3A8DCC);
        graphics.centeredText(font, title, width / 2, 8, 0xFFEAF4FF);
        graphics.text(font, "Прокрутка: колесо мыши", 12, 20, 0xFF9FB6CC);

        int previewY = 30 + 22 * 10 + 8 - scrollOffset;
        int viewportBottom = Math.max(53, height - 32);
        if (previewY >= 29 && previewY + 32 <= viewportBottom) {
            graphics.fill(12, previewY, width - 12, previewY + 32, 0xFF22364B);
            graphics.fill(12, previewY, 14, previewY + 32, 0xFF4BA6E8);
            String preview = switch (CadConfig.selectedHudElement) {
                case 1 -> CadConfig.showMovement ? "SPRINT / SWIM — показывается только при беге или плавании" : "Бег / плавание: ВЫКЛ (скрыто в игре)";
                case 2 -> CadConfig.showCoordinates ? "XYZ: 120.5 / 64.0 / -32.5" : "Координаты: ВЫКЛ";
                case 3 -> CadConfig.showSpeed ? "Speed: 4.2 blocks/s" : "Speed Display: ВЫКЛ";
                case 4 -> CadConfig.showPing ? "Ping: 42 ms" : "Ping Display: ВЫКЛ";
                default -> CadConfig.showFps ? "FPS: 60" : "FPS: ВЫКЛ";
            };
            graphics.text(font, "Предпросмотр: " + preview, 20, previewY + 11, 0xFFFFFFFF);
        }

        java.util.List<String> detected = new java.util.ArrayList<>();
        for (String id : java.util.List.of("sodium", "lithium", "ferritecore", "immediatelyfast")) {
            if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(id)) detected.add(id);
        }
        String mods = detected.isEmpty() ? "не обнаружены" : String.join(", ", detected);
        int infoY = previewY + 36;
        if (infoY >= 29 && infoY + 24 <= viewportBottom) {
            graphics.text(font, "Установлены: " + mods, 12, infoY, 0xFF9FB6CC);
            graphics.text(font, "Пока это только обнаружение модов.", 12, infoY + 12, 0xFF9FB6CC);
        }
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

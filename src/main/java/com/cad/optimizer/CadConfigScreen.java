package com.cad.optimizer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CadConfigScreen extends Screen {
    private final Screen parent;
    private Button fpsButton;
    private Button movementButton;
    private Button coordinatesButton;
    private Button opacityButton;

    public CadConfigScreen(Screen parent) {
        super(Component.literal("Cad Optimizer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 4;

        fpsButton = addRenderableWidget(Button.builder(label("FPS", CadConfig.showFps), button -> {
            CadConfig.showFps = !CadConfig.showFps;
            button.setMessage(label("FPS", CadConfig.showFps));
            CadConfig.save();
        }).bounds(center - 100, top, 200, 20).build());

        movementButton = addRenderableWidget(Button.builder(label("Бег / быстрое плавание", CadConfig.showMovement), button -> {
            CadConfig.showMovement = !CadConfig.showMovement;
            button.setMessage(label("Бег / быстрое плавание", CadConfig.showMovement));
            CadConfig.save();
        }).bounds(center - 100, top + 26, 200, 20).build());

        coordinatesButton = addRenderableWidget(Button.builder(label("Координаты", CadConfig.showCoordinates), button -> {
            CadConfig.showCoordinates = !CadConfig.showCoordinates;
            button.setMessage(label("Координаты", CadConfig.showCoordinates));
            CadConfig.save();
        }).bounds(center - 100, top + 52, 200, 20).build());

        opacityButton = addRenderableWidget(Button.builder(opacityLabel(), button -> {
            CadConfig.backgroundOpacity = CadConfig.backgroundOpacity >= 75 ? 0 : CadConfig.backgroundOpacity + 25;
            button.setMessage(opacityLabel());
            CadConfig.save();
        }).bounds(center - 100, top + 78, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Назад"), button -> onClose())
                .bounds(center - 100, top + 112, 200, 20).build());
    }

    private static Component label(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    private static Component opacityLabel() {
        return Component.literal("Прозрачность фона: " + CadConfig.backgroundOpacity + "%");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 4 - 22, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}

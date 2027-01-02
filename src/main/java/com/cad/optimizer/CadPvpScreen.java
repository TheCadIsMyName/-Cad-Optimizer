package com.cad.optimizer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Separate control panel for the independently configurable PvP visual options. */
public final class CadPvpScreen extends Screen {
    private final Screen parent;

    public CadPvpScreen(Screen parent) {
        super(Component.literal("Cad Optimizer — PvP Mode"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int gap = 8;
        int buttonWidth = Math.max(120, Math.min(190, (width - 32 - gap) / 2));
        int left = (width - buttonWidth * 2 - gap) / 2;
        int right = left + buttonWidth + gap;
        int y = 42;
        int row = 26;

        addToggle("Низкий огонь", CadConfig.lowFire, left, y, buttonWidth, v -> CadConfig.lowFire = v);
        addToggle("Меньше частиц", CadConfig.reduceParticles, right, y, buttonWidth, v -> CadConfig.reduceParticles = v);
        addToggle("Меньше эффектов взрывов", CadConfig.reduceExplosions, left, y + row, buttonWidth, v -> CadConfig.reduceExplosions = v);
        addToggle("Уменьшить щит", CadConfig.reduceShield, right, y + row, buttonWidth, v -> CadConfig.reduceShield = v);
        addToggle("Уменьшить тотем", CadConfig.reduceTotem, left, y + row * 2, buttonWidth, v -> CadConfig.reduceTotem = v);
        addToggle("Тыква: меньше затемнения", CadConfig.reducePumpkin, right, y + row * 2, buttonWidth, v -> CadConfig.reducePumpkin = v);
        addToggle("Подзорная труба", CadConfig.reduceSpyglass, left, y + row * 3, buttonWidth, v -> CadConfig.reduceSpyglass = v);

        addControl(Button.builder(Component.literal("Включить всё"), b -> {
            CadConfig.setAllPvpEffects(true);
            rebuild();
        }).bounds(left, y + row * 4, buttonWidth, 20).build());
        addControl(Button.builder(Component.literal("Выключить всё"), b -> {
            CadConfig.setAllPvpEffects(false);
            rebuild();
        }).bounds(right, y + row * 4, buttonWidth, 20).build());
        addControl(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds((width - 120) / 2, height - 28, 120, 20).build());
    }

    private void addToggle(String label, boolean initial, int x, int y, int w,
                           java.util.function.Consumer<Boolean> setter) {
        addControl(Button.builder(toggleLabel(label, initial), b -> {
            boolean next = !initialValue(label);
            setter.accept(next);
            CadConfig.save();
            rebuild();
        }).bounds(x, y, w, 22).build());
    }

    private boolean initialValue(String label) {
        return switch (label) {
            case "Низкий огонь" -> CadConfig.lowFire;
            case "Меньше частиц" -> CadConfig.reduceParticles;
            case "Меньше эффектов взрывов" -> CadConfig.reduceExplosions;
            case "Уменьшить щит" -> CadConfig.reduceShield;
            case "Уменьшить тотем" -> CadConfig.reduceTotem;
            case "Тыква: меньше затемнения" -> CadConfig.reducePumpkin;
            default -> CadConfig.reduceSpyglass;
        };
    }

    private static Component toggleLabel(String label, boolean enabled) {
        return Component.literal(label + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    private void addControl(Button button) {
        addRenderableWidget(button);
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        extractBackground(graphics);
        graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        graphics.centeredText(font, "Каждый эффект настраивается отдельно", width / 2, 27, 0xFFB8B8B8);
        super.extractRenderState(graphics);
    }

    @Override
    public void onClose() {
        CadConfig.save();
        minecraft.gui.setScreen(parent);
    }
}
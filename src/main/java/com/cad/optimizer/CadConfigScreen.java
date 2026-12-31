package com.cad.optimizer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CadConfigScreen extends Screen {
    private final Screen parent;
    public CadConfigScreen(Screen parent) { super(Component.literal("Cad Optimizer")); this.parent = parent; }

    @Override protected void init() {
        int center = width / 2, top = 8;
        addRenderableWidget(Button.builder(label("FPS", CadConfig.showFps), b -> { CadConfig.showFps = !CadConfig.showFps; b.setMessage(label("FPS", CadConfig.showFps)); CadConfig.save(); }).bounds(center-100,top,200,18).build());
        addRenderableWidget(Button.builder(label("Бег / плавание", CadConfig.showMovement), b -> { CadConfig.showMovement = !CadConfig.showMovement; b.setMessage(label("Бег / плавание", CadConfig.showMovement)); CadConfig.save(); }).bounds(center-100,top+20,200,18).build());
        addRenderableWidget(Button.builder(label("Координаты", CadConfig.showCoordinates), b -> { CadConfig.showCoordinates = !CadConfig.showCoordinates; b.setMessage(label("Координаты", CadConfig.showCoordinates)); CadConfig.save(); }).bounds(center-100,top+40,200,18).build());
        addRenderableWidget(Button.builder(opacityLabel(), b -> { CadConfig.backgroundOpacity = CadConfig.backgroundOpacity >= 75 ? 0 : CadConfig.backgroundOpacity + 25; b.setMessage(opacityLabel()); CadConfig.save(); }).bounds(center-100,top+60,200,18).build());

        addRenderableWidget(Button.builder(positionLabel("FPS",CadConfig.fpsX,CadConfig.fpsY), b -> { int[] p = nextPosition(CadConfig.fpsX,CadConfig.fpsY); CadConfig.fpsX=p[0]; CadConfig.fpsY=p[1]; b.setMessage(positionLabel("FPS",CadConfig.fpsX,CadConfig.fpsY)); CadConfig.save(); }).bounds(center-100,top+82,200,18).build());
        addRenderableWidget(Button.builder(sizeLabel("FPS",CadConfig.fpsScale), b -> { CadConfig.fpsScale=nextScale(CadConfig.fpsScale); b.setMessage(sizeLabel("FPS",CadConfig.fpsScale)); CadConfig.save(); }).bounds(center-100,top+102,200,18).build());
        addRenderableWidget(Button.builder(positionLabel("Движение",CadConfig.movementX,CadConfig.movementY), b -> { int[] p=nextPosition(CadConfig.movementX,CadConfig.movementY); CadConfig.movementX=p[0]; CadConfig.movementY=p[1]; b.setMessage(positionLabel("Движение",CadConfig.movementX,CadConfig.movementY)); CadConfig.save(); }).bounds(center-100,top+122,200,18).build());
        addRenderableWidget(Button.builder(sizeLabel("Движение",CadConfig.movementScale), b -> { CadConfig.movementScale=nextScale(CadConfig.movementScale); b.setMessage(sizeLabel("Движение",CadConfig.movementScale)); CadConfig.save(); }).bounds(center-100,top+142,200,18).build());
        addRenderableWidget(Button.builder(positionLabel("Координаты",CadConfig.coordinatesX,CadConfig.coordinatesY), b -> { int[] p=nextPosition(CadConfig.coordinatesX,CadConfig.coordinatesY); CadConfig.coordinatesX=p[0]; CadConfig.coordinatesY=p[1]; b.setMessage(positionLabel("Координаты",CadConfig.coordinatesX,CadConfig.coordinatesY)); CadConfig.save(); }).bounds(center-100,top+162,200,18).build());
        addRenderableWidget(Button.builder(sizeLabel("Координаты",CadConfig.coordinatesScale), b -> { CadConfig.coordinatesScale=nextScale(CadConfig.coordinatesScale); b.setMessage(sizeLabel("Координаты",CadConfig.coordinatesScale)); CadConfig.save(); }).bounds(center-100,top+182,200,18).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose()).bounds(center-100,height-22,200,18).build());
    }
    private int[] nextPosition(int x,int y) {
        if (x < width/3) return new int[]{width-100,4};
        if (y < height/3) return new int[]{4,height-24};
        if (x < width/3) return new int[]{width-100,height-24};
        return new int[]{4,4};
    }
    private static int nextScale(int v) { return v >= 150 ? 75 : v + 25; }
    private static Component positionLabel(String n,int x,int y) { return Component.literal(n+" позиция X/Y: "+x+"/"+y+" (нажми для перемещения)"); }
    private static Component sizeLabel(String n,int v) { return Component.literal(n+" размер: "+v+"% (нажми для изменения)"); }
    private static Component label(String n,boolean v) { return Component.literal(n+": "+(v?"ВКЛ":"ВЫКЛ")); }
    private static Component opacityLabel() { return Component.literal("Прозрачность фона: "+CadConfig.backgroundOpacity+"%"); }
    @Override public void extractRenderState(GuiGraphicsExtractor g) { extractBackground(g); g.centeredText(font,title,width/2,4,0xFFFFFFFF); super.extractRenderState(g); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}
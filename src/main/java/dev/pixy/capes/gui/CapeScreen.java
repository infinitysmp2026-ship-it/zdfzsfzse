package dev.pixy.capes.gui;

import dev.pixy.capes.config.CapeType;
import dev.pixy.capes.config.PixyConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CapeScreen extends Screen {
    private final Screen parent;
    private Button shadow, phantom, unequip, elytra;

    public CapeScreen(Screen parent) {
        super(Component.translatable("pixycapes.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2, y = this.height / 2 - 50;
        shadow = addRenderableWidget(Button.builder(Component.empty(), b -> equip(CapeType.SHADOW))
                .bounds(cx - 100, y, 200, 20).build());
        phantom = addRenderableWidget(Button.builder(Component.empty(), b -> equip(CapeType.PHANTOM))
                .bounds(cx - 100, y + 24, 200, 20).build());
        unequip = addRenderableWidget(Button.builder(Component.literal("Unequip cape"), b -> {
            PixyConfig.get().setEnabled(false); refresh();
        }).bounds(cx - 100, y + 48, 200, 20).build());
        elytra = addRenderableWidget(Button.builder(Component.empty(), b -> {
            PixyConfig.get().cycleElytraMode(); refresh();
        }).bounds(cx - 100, y + 76, 200, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(cx - 100, y + 104, 200, 20).build());
        refresh();
    }

    private void equip(CapeType t) { PixyConfig.get().equip(t); refresh(); }

    private void refresh() {
        PixyConfig c = PixyConfig.get();
        shadow.setMessage(label(CapeType.SHADOW, c));
        phantom.setMessage(label(CapeType.PHANTOM, c));
        unequip.active = c.enabled;
        String m = c.elytraMode == 2 ? "Cape only" : c.elytraMode == 1 ? "Cape (wings when gliding)" : "Wings only";
        elytra.setMessage(Component.literal("Elytra look: " + m));
    }

    private Component label(CapeType t, PixyConfig c) {
        Component n = Component.translatable(t.langKey);
        boolean on = c.enabled && c.capeType() == t;
        return on ? Component.literal("[Equipped] ").append(n) : Component.literal("Equip ").append(n);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 76, 0xFFFFFFFF);
        CapeType t = PixyConfig.get().capeType();
        int px = this.width / 2 + 120, py = this.height / 2 - 48;
        g.fill(px - 3, py - 3, px + 63, py + 99, 0xFF1A1A1A);
        g.blit(RenderPipelines.GUI_TEXTURED, t.texturePath, px, py, 1f, 1f, 60, 96, 10, 16, 64, 32);
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }
}

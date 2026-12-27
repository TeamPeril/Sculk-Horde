package com.github.sculkhorde.common.screen;

import com.github.sculkhorde.core.SculkHorde;
import com.github.sculkhorde.util.TickUnits;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class PerimeterWardEmitterScreen extends AbstractContainerScreen<PerimeterWardEmitterMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SculkHorde.MOD_ID, "textures/gui/perimeter_ward_emitter_gui.png");

    public PerimeterWardEmitterScreen(PerimeterWardEmitterMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
    protected void init() {
        super.init();
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int pMouseX, int pMouseY) {
        // We don't call super.renderLabels(guiGraphics, pMouseX, pMouseY) because we manually set label positions to 10000 to hide them in init()
        // but we still want to render our custom label.
        
        int ticksRemaining = menu.getPowerDurationTicks();
        int totalSeconds = (int) TickUnits.convertTicksToSeconds(ticksRemaining);
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;

        Component timeRemainingComponent = Component.translatable("gui.sculkhorde.perimeter_ward_emitter.time_remaining", hours, minutes);
        guiGraphics.drawString(this.font, timeRemainingComponent, 8, 70, 4210752, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}

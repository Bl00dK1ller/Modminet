package com.forgeofages;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.List;

public class PaintingTableScreen extends AbstractContainerScreen<PaintingTableMenu> {
    private static final ResourceLocation TEX = new ResourceLocation(ForgeOfAges.ID, "textures/gui/painting_table.png");
    private static final int GX = 38, GY = 16, CW = 32, CH = 30, COLS = 4, ROWS = 2, PER = COLS * ROWS;
    private int page = 0;

    public PaintingTableScreen(PaintingTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    private int pages() { return Math.max(1, (PaintingTableMenu.variants().size() + PER - 1) / PER); }

    private int cellAt(double mx, double my) {
        double x = mx - leftPos - GX, y = my - topPos - GY;
        if (x < 0 || y < 0 || x >= COLS * CW || y >= ROWS * CH) return -1;
        int idx = page * PER + (int) (y / CH) * COLS + (int) (x / CW);
        return idx < PaintingTableMenu.variants().size() ? idx : -1;
    }

    private boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= leftPos + x && mx < leftPos + x + w && my >= topPos + y && my < topPos + y + h;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        int i = cellAt(mx, my);
        if (i >= 0) {
            ResourceLocation id = PaintingTableMenu.variants().get(i);
            PaintingVariant v = ForgeRegistries.PAINTING_VARIANTS.getValue(id);
            String size = v == null ? "" : "  (" + v.getWidth() / 16 + "x" + v.getHeight() / 16 + ")";
            Component name = Component.translatableWithFallback("painting." + id.getNamespace() + "." + id.getPath() + ".title", id.getPath());
            g.renderTooltip(font, Component.empty().append(name).append(size), mx, my);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        g.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        List<ResourceLocation> list = PaintingTableMenu.variants();
        int sel = menu.getSelected();
        for (int n = 0; n < PER; n++) {
            int idx = page * PER + n;
            if (idx >= list.size()) break;
            int cx = leftPos + GX + (n % COLS) * CW, cy = topPos + GY + (n / COLS) * CH;
            PaintingVariant v = ForgeRegistries.PAINTING_VARIANTS.getValue(list.get(idx));
            if (v != null) {
                TextureAtlasSprite sprite = minecraft.getPaintingTextures().get(v);
                float f = Math.min((CW - 6f) / v.getWidth(), (CH - 6f) / v.getHeight());
                int dw = Math.max(1, (int) (v.getWidth() * f)), dh = Math.max(1, (int) (v.getHeight() * f));
                g.blit(cx + (CW - dw) / 2, cy + (CH - dh) / 2, 0, dw, dh, sprite);
            }
            if (idx == sel) {
                g.fill(cx, cy, cx + CW, cy + 1, 0xFFFFD34A); g.fill(cx, cy + CH - 1, cx + CW, cy + CH, 0xFFFFD34A);
                g.fill(cx, cy, cx + 1, cy + CH, 0xFFFFD34A); g.fill(cx + CW - 1, cy, cx + CW, cy + CH, 0xFFFFD34A);
            }
        }
        g.fill(leftPos + 8, topPos + 57, leftPos + 20, topPos + 68, 0xFF8B8B8B);
        g.fill(leftPos + 23, topPos + 57, leftPos + 35, topPos + 68, 0xFF8B8B8B);
        g.drawString(font, "<", leftPos + 12, topPos + 59, 0x202020, false);
        g.drawString(font, ">", leftPos + 27, topPos + 59, 0x202020, false);
        g.drawString(font, (page + 1) + "/" + pages(), leftPos + 9, topPos + 71, 0x404040, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = cellAt(mx, my);
        if (i >= 0) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
            return true;
        }
        if (in(mx, my, 8, 57, 12, 11)) { page = Math.max(0, page - 1); return true; }
        if (in(mx, my, 23, 57, 12, 11)) { page = Math.min(pages() - 1, page + 1); return true; }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        page = Math.max(0, Math.min(pages() - 1, page - (int) Math.signum(delta)));
        return true;
    }
}

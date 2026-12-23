package com.example.copier.client;

import com.example.copier.screen.CopierScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public class CopierScreen extends HandledScreen<CopierScreenHandler> {
    private static final int COLOR_BORDER = 0xFF0E0E14;
    private static final int COLOR_PANEL = 0xFF2A2A36;
    private static final int COLOR_INNER = 0xFF1B1B24;
    private static final int COLOR_SLOT_BORDER = 0xFF000000;
    private static final int COLOR_SLOT_FILL = 0xFF8B8B9C;
    private static final int COLOR_BAR_BG = 0xFF3A3A4A;
    private static final int COLOR_BAR_FILL = 0xFF3BD671;
    private static final int COLOR_TEXT = 0xFFE0E0E0;

    private static final int BAR_X = 78;
    private static final int BAR_Y = 38;
    private static final int BAR_WIDTH = 32;
    private static final int BAR_HEIGHT = 10;

    public CopierScreen(CopierScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int left = this.x;
        int top = this.y;
        int right = left + backgroundWidth;
        int bottom = top + backgroundHeight;

        // Ramka i panel
        context.fill(left, top, right, bottom, COLOR_BORDER);
        context.fill(left + 2, top + 2, right - 2, bottom - 2, COLOR_PANEL);
        context.fill(left + 6, top + 16, right - 6, top + 68, COLOR_INNER);

        // Ramki slotów: wejście (56,35) i wyjście (116,35)
        drawSlotFrame(context, left + 56, top + 35);
        drawSlotFrame(context, left + 116, top + 35);

        // Ramki ekwipunku gracza
        drawSlotGrid(context, left + 8, top + 84, 9, 3);
        drawSlotGrid(context, left + 8, top + 142, 9, 1);

        // Pasek postępu
        int max = handler.getMaxProgress();
        int filled = max > 0 ? Math.min(BAR_WIDTH, handler.getProgress() * BAR_WIDTH / max) : 0;
        int barLeft = left + BAR_X;
        int barTop = top + BAR_Y;
        context.fill(barLeft, barTop, barLeft + BAR_WIDTH, barTop + BAR_HEIGHT, COLOR_BAR_BG);
        if (filled > 0) {
            context.fill(barLeft, barTop, barLeft + filled, barTop + BAR_HEIGHT, COLOR_BAR_FILL);
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        super.drawForeground(context, mouseX, mouseY);

        int max = handler.getMaxProgress();
        int percent = max > 0 ? handler.getProgress() * 100 / max : 0;
        context.drawText(this.textRenderer,
                Text.translatable("gui.copier.progress", percent),
                BAR_X, 52, COLOR_TEXT, false);
    }

    private void drawSlotFrame(DrawContext context, int x, int y) {
        context.fill(x - 1, y - 1, x + 17, y + 17, COLOR_SLOT_BORDER);
        context.fill(x, y, x + 16, y + 16, COLOR_SLOT_FILL);
    }

    private void drawSlotGrid(DrawContext context, int x, int y, int columns, int rows) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                drawSlotFrame(context, x + col * 18, y + row * 18);
            }
        }
    }
}
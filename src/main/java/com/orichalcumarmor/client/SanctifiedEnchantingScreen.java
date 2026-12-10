package com.orichalcumarmor.client;

import com.orichalcumarmor.OrichalcumConfig;
import com.orichalcumarmor.menu.SanctifiedEnchantingMenu;
import com.orichalcumarmor.network.SanctifyEnchantPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class SanctifiedEnchantingScreen extends AbstractContainerScreen<SanctifiedEnchantingMenu> {
    private Button lootingButton;
    private Button fortuneButton;

    public SanctifiedEnchantingScreen(SanctifiedEnchantingMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 176;
        this.imageHeight = 176;
        this.inventoryLabelY = 82;
        this.titleLabelY = 6;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;

        this.lootingButton = this.addRenderableWidget(Button.builder(
                Component.literal("Looting X"),
                btn -> PacketDistributor.sendToServer(new SanctifyEnchantPayload(SanctifyEnchantPayload.ACTION_LOOTING_X))
        ).bounds(x + 12, y + 58, 72, 18).build());

        this.fortuneButton = this.addRenderableWidget(Button.builder(
                Component.literal("Fortune X"),
                btn -> PacketDistributor.sendToServer(new SanctifyEnchantPayload(SanctifyEnchantPayload.ACTION_FORTUNE_X))
        ).bounds(x + 92, y + 58, 72, 18).build());

        updateButtonStates();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtonStates();
    }

    private void updateButtonStates() {
        ItemStack stack = this.menu.getRelicStack();
        boolean canLooting = SanctifiedEnchantingMenu.isOrichalcumGear(stack);
        boolean canFortune = SanctifiedEnchantingMenu.isProjectEMatterTool(stack);

        boolean hasXp = this.minecraft != null && this.minecraft.player != null
                && (this.minecraft.player.getAbilities().instabuild
                || this.minecraft.player.experienceLevel >= OrichalcumConfig.ENCHANT_XP_COST.get());

        if (this.lootingButton != null) {
            this.lootingButton.active = canLooting && hasXp;
        }
        if (this.fortuneButton != null) {
            this.fortuneButton.active = canFortune && hasXp;
        }
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Outer Pure Gold border & deep sanctuary obsidian backdrop
        gfx.fill(x - 1, y - 1, x + this.imageWidth + 1, y + this.imageHeight + 1, 0xFFD9A426);
        gfx.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF17131E);
        // Crimson header band
        gfx.fill(x + 2, y + 2, x + this.imageWidth - 2, y + 16, 0xFF5A0E1D);

        // Centered Relic Pedestal frame around slot (80, 22)
        gfx.fill(x + 76, y + 18, x + 100, y + 42, 0xFFD9A426);
        gfx.fill(x + 78, y + 20, x + 98, y + 40, 0xFF2A2136);
        drawSlotBox(gfx, x + 79, y + 21);

        // Player Inventory 3x9 slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gfx, x + 7 + col * 18, y + 93 + row * 18);
            }
        }
        // Hotbar 1x9 slots
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gfx, x + 7 + col * 18, y + 151);
        }
    }

    private void drawSlotBox(GuiGraphics gfx, int sx, int sy) {
        gfx.fill(sx, sy, sx + 18, sy + 18, 0xFF0E0B14);
        gfx.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF282133);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawCenteredString(this.font, this.title, this.imageWidth / 2, 5, 0xFFF7D774);
        gfx.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xFFB8A9C9, false);

        ItemStack stack = this.menu.getRelicStack();
        String hint;
        int color;
        if (stack.isEmpty()) {
            hint = "Place Orichalcum or DM/RM Tool";
            color = 0xFFB8A9C9;
        } else if (SanctifiedEnchantingMenu.isOrichalcumGear(stack)) {
            hint = "Ready: Looting X (" + OrichalcumConfig.ENCHANT_XP_COST.get() + " XP)";
            color = 0xFFFFDF6B;
        } else if (SanctifiedEnchantingMenu.isProjectEMatterTool(stack)) {
            hint = "Ready: Fortune X (" + OrichalcumConfig.ENCHANT_XP_COST.get() + " XP)";
            color = 0xFF7CE8FF;
        } else {
            hint = "Not eligible";
            color = 0xFFFF7A7A;
        }
        gfx.drawCenteredString(this.font, hint, this.imageWidth / 2, 46, color);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.render(gfx, mouseX, mouseY, partialTick);
        this.renderTooltip(gfx, mouseX, mouseY);
    }
}

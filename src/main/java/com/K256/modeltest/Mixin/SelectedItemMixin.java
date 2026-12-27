// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Mixin;

import com.K256.modeltest.Client.Variants.ScrollHandler;
import com.K256.modeltest.Content.Variants.VariantScrollHandler;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class SelectedItemMixin {

    @Shadow
    private int toolHighlightTimer;

    @Shadow
    private ItemStack lastToolHighlight;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V", at = @At("TAIL"))
    private void modeltest$drawPickerKey(GuiGraphics graphics, int yShift, CallbackInfo ci) {
        if (this.toolHighlightTimer <= 0 || this.lastToolHighlight.isEmpty()) return;
        Component hint = VariantScrollHandler.pickerHint(this.lastToolHighlight);
        if (hint == null) return;
        int alpha = Math.min(255, (int) (this.toolHighlightTimer * 256.0F / 10.0F));
        if (alpha <= 0) return;
        modeltest$drawHint(graphics, yShift, modeltest$keyTag(hint), alpha);
    }

    private static Component modeltest$keyTag(Component key) {
        return Component.literal("[").append(key).append("]").withColor(0xFFD700);
    }

    private void modeltest$drawHint(GuiGraphics graphics, int yShift, Component tag, int alpha) {
        Font font = this.minecraft.font;
        int y = graphics.guiHeight() - Math.max(yShift, 59) - font.lineHeight - 1;
        if (!this.minecraft.gameMode.canHurtPlayer()) y += 14;
        int w = font.width(tag);
        graphics.drawStringWithBackdrop(font, tag, (graphics.guiWidth() - w) / 2, y, w,
                FastColor.ARGB32.color(alpha, 0xFFFFFF));
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void modeltest$keepItemName(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ScrollHandler.isOpen()) {
            this.toolHighlightTimer = 40;
        }
    }
}

// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest.Client.Packs;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

public final class PackLoaded {

    private static boolean wasSelected = false;

    public static void onResourceReload() {
        Minecraft mc = Minecraft.getInstance();
        boolean selected = mc.getResourcePackRepository().getSelectedIds().contains("mod/model_test:resourcepacks/model_test_bogeys");
        boolean justApplied = selected && !wasSelected;
        wasSelected = selected;

        if (justApplied && mc.player != null) {
            mc.player.displayClientMessage(
                    Component.empty()
                            .append(Component.literal("Model Test: Bogeys Pack Loaded:").withStyle(ChatFormatting.GOLD, ChatFormatting.UNDERLINE))
                            .append(Component.literal("\nIf models appear broken, reload the pack with F3+T, this is caused by a bug with obj models when loaded from the resource pack menu.").withStyle(ChatFormatting.YELLOW)), false);
        }
    }
}
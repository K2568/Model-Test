// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Client.Variants;

import net.createmod.catnip.animation.LerpedFloat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.IntConsumer;

public class ClientScroll {
    
    public record Entry(ItemStack icon, Component name) {
    }

    public final List<Entry> entries;
    public final int original;
    public final IntConsumer onConfirm;
    public final boolean alwaysConfirm;
    public final int[] holdKeys;

    public int selected;
    public int idleTicks;
    public boolean open = true;
    public double closeSpeed = 0.4;

    public final LerpedFloat alpha = LerpedFloat.linear().startWithValue(0);
    public final LerpedFloat scale = LerpedFloat.linear().startWithValue(0.9);
    public final LerpedFloat nameAlpha = LerpedFloat.linear().startWithValue(0);

    public ClientScroll(List<Entry> entries, int selected, IntConsumer onConfirm, boolean alwaysConfirm,
                      int... holdKeys) {
        this.entries = entries;
        this.selected = selected;
        this.original = selected;
        this.onConfirm = onConfirm;
        this.alwaysConfirm = alwaysConfirm;
        this.holdKeys = holdKeys;
    }

    public int wrapped(int offset) {
        int n = entries.size();
        return ((selected + offset) % n + n) % n;
    }
}
// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Client.Variants;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.animation.LerpedFloat.Chaser;

import net.minecraft.client.Minecraft;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ScrollHandler {

    private static final int IDLE_TIMEOUT = 100;

    private static ClientScroll current;

    private ScrollHandler() {
    }

    public static ClientScroll current() {
        return current;
    }

    public static boolean isOpen() {
        return current != null && current.open;
    }

    public static boolean open(ClientScroll menu) {
        if (current != null && current.open) return false;
        current = menu;
        menu.alpha.setValue(0);
        menu.nameAlpha.setValue(0);
        return true;
    }

    public static boolean onScroll(int dir) {
        if (current == null) return false;
        current.selected = current.wrapped(dir);
        current.idleTicks = 0;
        return true;
    }

    public static void confirm() {
        ClientScroll s = current;
        if (s == null || !s.open) return;
        if (s.alwaysConfirm || s.selected != s.original) s.onConfirm.accept(s.selected);
        beginClose(0.4);
    }

    public static void cancel() {
        if (current != null) beginClose(0.7);
    }

    public static void forceClose() {
        current = null;
    }

    private static void beginClose(double speed) {
        if (current != null) {
            current.open = false;
            current.closeSpeed = speed;
        }
    }

    public static void tick() {
        ClientScroll s = current;
        if (s == null) return;
        if (s.open) {
            if (!holdKeyDown(s)) confirm();
            else if (++s.idleTicks >= IDLE_TIMEOUT) confirm();
        }
        animate(s);
        if (!s.open && s.alpha.getValue() < 0.02f) current = null;
    }

    private static boolean holdKeyDown(ClientScroll s) {
        long win = Minecraft.getInstance().getWindow().getWindow();
        for (int key : s.holdKeys) {
            if (InputConstants.isKeyDown(win, key)) return true;
        }
        return false;
    }

    private static void animate(ClientScroll s) {
        s.alpha.chase(s.open ? 1.0 : 0.0, s.open ? 0.5 : s.closeSpeed, Chaser.EXP);
        s.scale.chase(s.open ? 1.0 : 0.9, 0.5, Chaser.EXP);
        s.nameAlpha.chase(1.0, 0.5, Chaser.EXP);
        s.alpha.tickChaser();
        s.scale.tickChaser();
        s.nameAlpha.tickChaser();
    }
}
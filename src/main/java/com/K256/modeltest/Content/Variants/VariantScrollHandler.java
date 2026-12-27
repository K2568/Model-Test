// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Content.Variants;

import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Client.Variants.ClientScroll;
import com.K256.modeltest.Client.Variants.ScrollHandler;
import com.K256.modeltest.Network.Packets.VariantSwitchPacket;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.platform.CatnipServices;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class VariantScrollHandler {

    public static final KeyMapping OPEN_KEY = new KeyMapping(
            "key." + ModelTest.ID + ".variant_picker", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
            InputConstants.KEY_LALT, "key.categories." + ModelTest.ID);

    private VariantScrollHandler() {
    }

    public static boolean tryOpen() {
        if (ScrollHandler.isOpen()) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        InteractionHand hand = pickHand(mc);
        ItemStack held = mc.player.getItemInHand(hand);
        VariantRegistry.Location loc = VariantRegistry.locate(held);
        if (loc == null) return false;
        List<VariantRegistry.VariantType> types = VariantRegistry.family(loc.family());
        List<Block> blocks = new ArrayList<>();
        int selected = choices(loc, types, blocks);
        if (blocks.size() < 2) return false;
        return openBlocks(hand, blocks, selected, types, byGroup(loc, types));
    }

    private static InteractionHand pickHand(Minecraft mc) {
        if (!pickable(mc.player.getMainHandItem()) && pickable(mc.player.getOffhandItem())) {
            return InteractionHand.OFF_HAND;
        }
        return InteractionHand.MAIN_HAND;
    }

    private static boolean pickable(ItemStack stack) {
        return VariantRegistry.locate(stack) != null;
    }

    public static Component pickerHint(ItemStack stack) {
        VariantRegistry.Location loc = VariantRegistry.locate(stack);
        if (loc == null) return null;
        List<Block> blocks = new ArrayList<>();
        choices(loc, VariantRegistry.family(loc.family()), blocks);
        if (blocks.size() < 2) return null;
        if (!VariantRegistry.hasColorChoice(loc.family())) return OPEN_KEY.getTranslatedKeyMessage();
        long win = Minecraft.getInstance().getWindow().getWindow();
        if (InputConstants.isKeyDown(win, OPEN_KEY.getKey().getValue())) {
            return Component.translatable("gui." + ModelTest.ID + ".variant_picker.right_click");
        }
        return OPEN_KEY.getTranslatedKeyMessage();
    }

    private static int choices(VariantRegistry.Location loc, List<VariantRegistry.VariantType> types,
                               List<Block> blocks) {
        VariantRegistry.VariantType current = types.get(loc.type());
        int selected = loc.color();
        for (int color = 0; color < VariantRegistry.COLOR_COUNT; color++) {
            Block b = blockAt(current, color, loc.material());
            if (b == null) continue;
            if (color == loc.color()) selected = blocks.size();
            blocks.add(b);
        }
        if (blocks.size() >= 2) return selected;
        blocks.clear();
        for (VariantRegistry.VariantType type : types) {
            blocks.add(blockAt(type, loc.color(), loc.material()));
        }
        return loc.type();
    }

    private static boolean byGroup(VariantRegistry.Location loc, List<VariantRegistry.VariantType> types) {
        int count = 0;
        for (int color = 0; color < VariantRegistry.COLOR_COUNT; color++) {
            if (blockAt(types.get(loc.type()), color, loc.material()) != null) count++;
        }
        return count < 2;
    }

    private static boolean openBlocks(InteractionHand hand, List<Block> blocks, int selected,
                                      List<VariantRegistry.VariantType> types, boolean groups) {
        List<ClientScroll.Entry> entries = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            Block b = blocks.get(i);
            Component name = b != null ? b.getName() : Component.translatable(types.get(i).translationKey());
            ItemStack icon = b != null ? new ItemStack(b) : ItemStack.EMPTY;
            if (groups) {
                VariantRegistry.VariantType type = types.get(i);
                if (I18n.exists(type.translationKey())) name = Component.translatable(type.translationKey());
                if (type.icon() != null) icon = new ItemStack(type.icon());
            }
            entries.add(new ClientScroll.Entry(icon, name));
        }

        ClientScroll menu = new ClientScroll(entries, selected, idx -> {
            Block chosen = blocks.get(idx);
            if (chosen != null) {
                CatnipServices.NETWORK.sendToServer(new VariantSwitchPacket(
                        hand, BuiltInRegistries.BLOCK.getKey(chosen), 0));
            }
        }, false, OPEN_KEY.getKey().getValue());
        return ScrollHandler.open(menu);
    }

    public static boolean tryOpenFull() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null) return false;
        long win = mc.getWindow().getWindow();
        if (!InputConstants.isKeyDown(win, OPEN_KEY.getKey().getValue())) return false;
        InteractionHand hand = pickHand(mc);
        ItemStack held = mc.player.getItemInHand(hand);
        VariantRegistry.Location loc = VariantRegistry.locate(held);
        if (loc == null || !VariantRegistry.hasColorChoice(loc.family())) return false;
        ScrollHandler.forceClose();
        mc.setScreen(new VariantScreen(held, hand, loc));
        return true;
    }

    private static Block blockAt(VariantRegistry.VariantType type, int color, int material) {
        if (material >= 0) {
            Block wrapped = type.wrappedAt(color, material);
            if (wrapped != null) return wrapped;
        }
        return type.at(color);
    }
}

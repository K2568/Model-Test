// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest;

import com.K256.modeltest.Client.Variants.ScrollHandler;
import com.K256.modeltest.Client.Variants.ScrollRenderer;
import com.K256.modeltest.Content.Variants.VariantScrollHandler;
import com.K256.modeltest.Client.Packs.PackLoaded;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ModelTest.ID, dist = Dist.CLIENT)
public final class MTClient {

    public MTClient(IEventBus modBus) {
        modBus.addListener(this::onRegisterKeyMappings);
        modBus.addListener(this::onRegisterGuiLayers);
        modBus.addListener(this::onRegisterReloadListeners);

        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onKeyInput);
        NeoForge.EVENT_BUS.addListener(this::onMouseScroll);
        NeoForge.EVENT_BUS.addListener(this::onMouseButton);
        NeoForge.EVENT_BUS.addListener(this::onRenderGuiLayer);
        NeoForge.EVENT_BUS.addListener(this::onClientDisconnect);
    }

    private void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, ModelTest.asResource("scroll_picker"),
                ScrollRenderer.OVERLAY);
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(VariantScrollHandler.OPEN_KEY);
    }

    private void onClientTick(ClientTickEvent.Pre event) {
        ScrollHandler.tick();
    }

    private void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.TAB_LIST)
                && ScrollHandler.isOpen()) {
            event.setCanceled(true);
        }
    }

    private void onKeyInput(InputEvent.Key event) {
        if (VariantScrollHandler.OPEN_KEY
                .matches(event.getKey(), event.getScanCode()) && event.getAction() == 1
                && Minecraft.getInstance().screen == null) {
            VariantScrollHandler.tryOpen();
        }
    }

    private void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != 1 || event.getAction() != 1) return;
        if (VariantScrollHandler.tryOpenFull()) {
            event.setCanceled(true);
        }
    }

    private void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null && ScrollHandler.isOpen()) {
            if (ScrollHandler.onScroll(
                    event.getScrollDeltaY() > 0 ? -1 : 1)) {
                event.setCanceled(true);
            }
        }
    }

    private void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ScrollHandler.forceClose();
    }

    private void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(
                (ResourceManagerReloadListener) manager -> PackLoaded.onResourceReload());
    }
}

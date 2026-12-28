// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest;

import com.K256.modeltest.Content.MTBlocks;
import com.K256.modeltest.Content.MTTabs;
import com.K256.modeltest.Content.MTPacks;
import com.K256.modeltest.Content.MTLang;
import com.K256.modeltest.Content.Track.AndesiteMaterials;
import com.K256.modeltest.Content.Variants.Data.VariantLoader;
import com.K256.modeltest.Network.Packets.VariantSyncPacket;
import com.K256.modeltest.Compat.RailXCompat;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.createmod.catnip.lang.FontHelper;

import net.minecraft.resources.ResourceLocation;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(ModelTest.ID)
public class ModelTest {
    public static final String ID = "model_test";
    public static final Logger LOGGER = LogManager.getLogger(ID);

    public static final int NETWORK_VERSION = 1;

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(ID)
            .setTooltipModifierFactory(item ->
                    new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                            .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
            );

    public ModelTest(IEventBus modBus) {
        REGISTRATE.registerEventListeners(modBus);

        MTTabs.register();
        REGISTRATE.setCreativeTab(MTTabs.MODEL_TEST);
        AndesiteMaterials.register();
        MTBlocks.register();
        MTPacks.register(modBus);
        MTLang.register(REGISTRATE);

        if (ModList.get().isLoaded("railx")) {
            RailXCompat.register(modBus);
        }

        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);
        NeoForge.EVENT_BUS.addListener(this::onDatapackSync);
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new VariantLoader());
    }

    private void onDatapackSync(OnDatapackSyncEvent event) {
        var families = new VariantSyncPacket(
                VariantLoader.loaded());
        if (event.getPlayer() != null) {
            PacketDistributor.sendToPlayer(event.getPlayer(), families);
        } else {
            PacketDistributor.sendToAllPlayers(families);
        }
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

}

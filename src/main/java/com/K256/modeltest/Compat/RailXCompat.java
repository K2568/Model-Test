// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest.Compat;

import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Content.MTBlocks;

import com.lhwdev.minecraft.railx.flexiTrack.FlexiTrackBlock;
import com.lhwdev.minecraft.railx.flexiTrack.FlexiTrackMaterial;
import com.lhwdev.minecraft.railx.registry.AllBlockEntityTypes;

import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.foundation.data.SharedProperties;

import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

public class RailXCompat {

    public static void register(IEventBus modBus) {
        var flexiTracks = MTBlocks.TRACKS.stream().map(RailXCompat::flexi).toList();

        modBus.addListener((BlockEntityTypeAddBlocksEvent event) -> event.modify(
                AllBlockEntityTypes.INSTANCE.getFlexiTrack().get(),
                flexiTracks.stream().map(BlockEntry::get).toArray(Block[]::new)));
    }

    private static BlockEntry<FlexiTrackBlock> flexi(BlockEntry<TrackBlock> normal) {
        BlockEntry<FlexiTrackBlock> flexi = ModelTest.REGISTRATE
                .block("flexi_" + normal.getId().getPath(), p -> new FlexiTrackBlock(p, normal.get().getMaterial()))
                .initialProperties(SharedProperties::stone)
                .properties(p -> p.strength(0.8F).sound(SoundType.METAL)
                .noOcclusion().forceSolidOn())
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(), prov.models().getExistingFile(ModelTest.asResource("block/track/" + normal.get().getMaterial().resourceName() + "/x_ortho"))))
                .loot((table, block) -> table.dropOther(block, normal.get()))
                //.tag(AllBlockTags.TRACKS.tag)
                //.tag(AllBlockTags.GIRDABLE_TRACKS.tag)
                .tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED)
                .tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("railx", "feature.flexi_track")))
                .register();
        FlexiTrackMaterial.INSTANCE.addMaterial(normal, flexi);
        return flexi;
    }
}
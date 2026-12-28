// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest.Content;

import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Content.Track.AndesiteMaterials;

import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockItem;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackModel;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.AllTags.AllItemTags;

import com.tterrag.registrate.util.entry.BlockEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.SoundType;

public class MTBlocks {

    public static final List<BlockEntry<TrackBlock>> TRACKS = new ArrayList<>();

    public static final BlockEntry<TrackBlock> INDENT_TIE = // Pack andesite
        track("indent_tie_track", () -> AndesiteMaterials.INDENT_TIE);
    
    public static final BlockEntry<TrackBlock> FLAT_TIE = // Pack acacia
        track("flat_tie_track", () -> AndesiteMaterials.FLAT_TIE);

    public static final BlockEntry<TrackBlock> CHECK_RAIL = // Pack cherry
        track("check_rail_track", () -> AndesiteMaterials.CHECK_RAIL);

    public static final BlockEntry<TrackBlock> CHECK_RAIL_LONG_SW = // Pack bamboo
        track("check_rail_long_sw_track", () -> AndesiteMaterials.CHECK_RAIL_LONG_SW);

    public static final BlockEntry<TrackBlock> CHECK_RAIL_LONG_NE = // Pack stripped bamboo
        track("check_rail_long_ne_track", () -> AndesiteMaterials.CHECK_RAIL_LONG_NE);

    public static final BlockEntry<TrackBlock> CHECK_RAIL_SHORT_SE = // Pack birch
        track("check_rail_short_se_track", () -> AndesiteMaterials.CHECK_RAIL_SHORT_SE);

    public static final BlockEntry<TrackBlock> CHECK_RAIL_SHORT_NW = // Pack jungle
        track("check_rail_short_nw_track", () -> AndesiteMaterials.CHECK_RAIL_SHORT_NW);

    public static final BlockEntry<TrackBlock> JOINT = // Pack mangrove
        track("joint_track", () -> AndesiteMaterials.JOINT);

    public static final BlockEntry<TrackBlock> NO_TIE = // Pack tieless
        track("no_tie_track", () -> AndesiteMaterials.NO_TIE);

    public static final BlockEntry<TrackBlock> INVISIBLE = // New
        track("invisible_track", () -> AndesiteMaterials.INVISIBLE);

    private static BlockEntry<TrackBlock> track(String name, Supplier<TrackMaterial> material) {
        BlockEntry<TrackBlock> entry = ModelTest.REGISTRATE
                .block(name, p -> new TrackBlock(p, material.get()))
                .initialProperties(SharedProperties::stone)
                .properties(p -> p
                        .strength(0.8F)
                        .sound(SoundType.METAL)
                        .noOcclusion()
                        .forceSolidOn())
                .addLayer(() -> RenderType::cutoutMipped)
                .onRegister(CreateRegistrate.blockModel(() -> TrackModel::new))
                .tag(net.neoforged.neoforge.common.Tags.Blocks.RELOCATION_NOT_SUPPORTED)
                //.tag(AllBlockTags.TRACKS.tag)
                //.tag(AllBlockTags.GIRDABLE_TRACKS.tag)
                .blockstate((ctx, prov) -> {})
                .item(TrackBlockItem::new)
                .tag(AllItemTags.TRACKS.tag)
                .model((ctx, prov) -> {})
                .build()
                .register();

        TRACKS.add(entry);
        return entry;
    }

    public static void register() {
    }
}
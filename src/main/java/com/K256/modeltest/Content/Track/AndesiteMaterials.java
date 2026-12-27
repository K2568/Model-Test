// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest.Content.Track;

import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Content.MTBlocks;

import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import static com.simibubi.create.content.trains.track.TrackMaterialFactory.make;

import com.tterrag.registrate.util.nullness.NonNullSupplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

public class AndesiteMaterials {

    public static final TrackMaterial INDENT_TIE = material("indent_tie", "Indent Tie",
            () -> MTBlocks.INDENT_TIE);

    public static final TrackMaterial FLAT_TIE = material("flat_tie", "Flat Tie",
            () -> MTBlocks.FLAT_TIE);
            
    public static final TrackMaterial CHECK_RAIL = material("check_rail", "Check Rail",
            () -> MTBlocks.CHECK_RAIL);

    public static final TrackMaterial CHECK_RAIL_LONG_SW = material("check_rail_long_sw", "Check Rail Long SW",
            () -> MTBlocks.CHECK_RAIL_LONG_SW);

    public static final TrackMaterial CHECK_RAIL_LONG_NE = material("check_rail_long_ne", "Check Rail Long NE",
            () -> MTBlocks.CHECK_RAIL_LONG_NE);

    public static final TrackMaterial CHECK_RAIL_SHORT_SE = material("check_rail_short_se", "Check Rail Short SE",
            () -> MTBlocks.CHECK_RAIL_SHORT_SE);

    public static final TrackMaterial CHECK_RAIL_SHORT_NW = material("check_rail_short_nw", "Check Rail Short NW",
            () -> MTBlocks.CHECK_RAIL_SHORT_NW);

    public static final TrackMaterial JOINT = material("joint", "Joint",
            () -> MTBlocks.JOINT);


    public static final TrackMaterial NO_TIE = material("no_tie", "No Tie",
            () -> MTBlocks.NO_TIE);

    public static final TrackMaterial INVISIBLE = material("invisible", "Invisible",
            () -> MTBlocks.INVISIBLE);

    private static TrackMaterial material(String id, String langName,
                                          NonNullSupplier<NonNullSupplier<? extends TrackBlock>> block) {
        return make(ModelTest.asResource(id))
                .lang(langName)
                .block(block)
                .trackType(TrackMaterial.TrackType.STANDARD)
                .particle(ResourceLocation.withDefaultNamespace("block/palettes/stone_types/polished/andesite_cut_polished"))
                .sleeper(Blocks.STONE_SLAB)
                .standardModels()
                .build();
    }

    public static void register() {
    }
}

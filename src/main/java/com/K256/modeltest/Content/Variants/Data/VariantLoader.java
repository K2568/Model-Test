// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Content.Variants.Data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Content.Variants.VariantRegistry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VariantLoader extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new Gson();
    public static final String DIRECTORY = "block_variants";

    private static volatile List<VariantFamily> loaded = List.of();

    public VariantLoader() {
        super(GSON, DIRECTORY);
    }

    public static List<VariantFamily> loaded() {
        return loaded;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager,
                         ProfilerFiller profiler) {
        List<VariantFamily> parsed = new ArrayList<>();
        for (var e : files.entrySet()) {
            try {
                parsed.add(VariantFamily.fromJson(GSON.fromJson(e.getValue(), JsonObject.class)));
            } catch (RuntimeException ex) {
                ModelTest.LOGGER.error("[VariantPicker] bad family {}", e.getKey(), ex);
            }
        }
        loaded = List.copyOf(parsed);
        VariantRegistry.rebuild(loaded);
        ModelTest.LOGGER.info("[VariantPicker] loaded {} datapack families", loaded.size());
    }
}

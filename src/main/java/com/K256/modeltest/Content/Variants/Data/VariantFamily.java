// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Content.Variants.Data;

import com.K256.modeltest.Content.Variants.VariantRegistry;
import com.google.gson.JsonObject;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record VariantFamily(List<Type> types) {

    public record Type(String name, Map<Integer, ResourceLocation> colors, List<String> materials,
                       Map<Integer, Map<Integer, ResourceLocation>> wrapped, String state, String icon) {
    }

    public static int colorIndex(String name) {
        if (name.equals("colorless")) return VariantRegistry.COLORLESS_INDEX;
        int at = VariantRegistry.VARIANTS.indexOf(name);
        return at < 0 ? -1 : at + 1;
    }


    public static VariantFamily fromJson(JsonObject root) {
        List<Type> types = new ArrayList<>();
        if (root.has("blocks")) {
            for (var el : root.getAsJsonArray("blocks")) {
                ResourceLocation id = ResourceLocation.parse(el.getAsString());
                Map<Integer, ResourceLocation> colors = new LinkedHashMap<>();
                colors.put(VariantRegistry.COLORLESS_INDEX, id);
                types.add(new Type(id.toString(), colors, List.of(), Map.of(), "", ""));
            }
        }
        if (!root.has("types")) return new VariantFamily(types);
        for (var el : root.getAsJsonArray("types")) {
            JsonObject t = el.getAsJsonObject();
            String name = t.get("name").getAsString();

            Map<Integer, ResourceLocation> colors = new LinkedHashMap<>();
            if (t.has("block")) {
                colors.put(VariantRegistry.COLORLESS_INDEX, ResourceLocation.parse(t.get("block").getAsString()));
            }
            if (t.has("colors")) {
                for (var e : t.getAsJsonObject("colors").entrySet()) {
                    int ci = colorIndex(e.getKey());
                    if (ci >= 0) colors.put(ci, ResourceLocation.parse(e.getValue().getAsString()));
                }
            }

            List<String> materials = new ArrayList<>();
            if (t.has("materials")) {
                for (var m : t.getAsJsonArray("materials")) materials.add(m.getAsString());
            }

            Map<Integer, Map<Integer, ResourceLocation>> wrapped = new LinkedHashMap<>();
            if (t.has("wrapped") && !materials.isEmpty()) {
                for (var ce : t.getAsJsonObject("wrapped").entrySet()) {
                    int ci = colorIndex(ce.getKey());
                    if (ci < 0) continue;
                    Map<Integer, ResourceLocation> row = new LinkedHashMap<>();
                    for (var me : ce.getValue().getAsJsonObject().entrySet()) {
                        int mi = materials.indexOf(me.getKey());
                        if (mi >= 0) row.put(mi, ResourceLocation.parse(me.getValue().getAsString()));
                    }
                    if (!row.isEmpty()) wrapped.put(ci, row);
                }
            }
            String state = t.has("state") ? t.get("state").getAsString() : "";
            String icon = t.has("icon") ? t.get("icon").getAsString() : "";
            types.add(new Type(name, colors, materials, wrapped, state, icon));
        }
        return new VariantFamily(types);
    }


    public static void write(FriendlyByteBuf buf, List<VariantFamily> families) {
        buf.writeVarInt(families.size());
        for (VariantFamily fam : families) {
            buf.writeVarInt(fam.types.size());
            for (Type type : fam.types) {
                buf.writeUtf(type.name);
                buf.writeVarInt(type.colors.size());
                for (var e : type.colors.entrySet()) {
                    buf.writeVarInt(e.getKey());
                    buf.writeResourceLocation(e.getValue());
                }
                buf.writeUtf(type.state);
                buf.writeUtf(type.icon);
                buf.writeVarInt(type.materials.size());
                for (String m : type.materials) buf.writeUtf(m);
                buf.writeVarInt(type.wrapped.size());
                for (var ce : type.wrapped.entrySet()) {
                    buf.writeVarInt(ce.getKey());
                    buf.writeVarInt(ce.getValue().size());
                    for (var me : ce.getValue().entrySet()) {
                        buf.writeVarInt(me.getKey());
                        buf.writeResourceLocation(me.getValue());
                    }
                }
            }
        }
    }

    public static List<VariantFamily> read(FriendlyByteBuf buf) {
        int fc = buf.readVarInt();
        List<VariantFamily> families = new ArrayList<>(fc);
        for (int f = 0; f < fc; f++) {
            int tc = buf.readVarInt();
            List<Type> types = new ArrayList<>(tc);
            for (int t = 0; t < tc; t++) {
                String name = buf.readUtf();
                int cc = buf.readVarInt();
                Map<Integer, ResourceLocation> colors = new LinkedHashMap<>();
                for (int c = 0; c < cc; c++) colors.put(buf.readVarInt(), buf.readResourceLocation());
                String state = buf.readUtf();
                String icon = buf.readUtf();
                int mc = buf.readVarInt();
                List<String> materials = new ArrayList<>(mc);
                for (int m = 0; m < mc; m++) materials.add(buf.readUtf());
                int wc = buf.readVarInt();
                Map<Integer, Map<Integer, ResourceLocation>> wrapped = new LinkedHashMap<>();
                for (int w = 0; w < wc; w++) {
                    int ci = buf.readVarInt();
                    int rc = buf.readVarInt();
                    Map<Integer, ResourceLocation> row = new LinkedHashMap<>();
                    for (int r = 0; r < rc; r++) row.put(buf.readVarInt(), buf.readResourceLocation());
                    wrapped.put(ci, row);
                }
                types.add(new Type(name, colors, materials, wrapped, state, icon));
            }
            families.add(new VariantFamily(types));
        }
        return families;
    }
}

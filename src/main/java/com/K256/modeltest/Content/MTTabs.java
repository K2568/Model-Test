// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest.Content;

import com.K256.modeltest.ModelTest;

import com.tterrag.registrate.util.entry.RegistryEntry;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class MTTabs {

    public static final RegistryEntry<CreativeModeTab, CreativeModeTab> MODEL_TEST =
            ModelTest.REGISTRATE.defaultCreativeTab("model_test", builder ->
                    builder
                            .title(Component.translatable("itemGroup.model_test.model_test"))
                            .icon(() -> new ItemStack(MTBlocks.CHECK_RAIL.asItem()))
                            .build()
            ).register();

    public static void register() {
    }
}

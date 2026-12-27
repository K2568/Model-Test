// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest.Content;

import com.K256.modeltest.ModelTest;

import com.simibubi.create.foundation.data.CreateRegistrate;

public class MTLang {

    public static void register(CreateRegistrate registrate) {

        registrate.addRawLang("key.categories." + ModelTest.ID, "Model Test");
        registrate.addRawLang("key." + ModelTest.ID + ".variant_picker", "Swap Block Variant");

        registrate.addRawLang("gui." + ModelTest.ID + ".variant_picker", "Swap Block Variant");
        registrate.addRawLang("gui." + ModelTest.ID + ".variant_picker.right_click", "RIGHT CLICK");
        registrate.addRawLang("gui." + ModelTest.ID + ".variant_picker.hint", "Release %s to select");
        registrate.addRawLang("gui." + ModelTest.ID + ".variant_picker.trimmed", "%s with %s");

        registrate.addRawLang("group." + ModelTest.ID + ".standard", "Standard");
        registrate.addRawLang("group." + ModelTest.ID + ".check_rail", "Check Rail");
        registrate.addRawLang("group." + ModelTest.ID + ".other", "Other");
        registrate.addRawLang("group." + ModelTest.ID + ".create", "Create");
    }
}

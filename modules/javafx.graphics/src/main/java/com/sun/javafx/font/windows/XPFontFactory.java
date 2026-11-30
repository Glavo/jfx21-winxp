/*
 * Copyright (c) 2026, the OpenJFX contributors. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  The authors designate this
 * particular file as subject to the "Classpath" exception as provided
 * in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package com.sun.javafx.font.windows;

import java.io.File;

import com.sun.javafx.font.FontFallbackInfo;
import com.sun.javafx.font.FontResource;
import com.sun.javafx.font.PrismFontFile;
import com.sun.javafx.font.WindowsFontFactory;
import com.sun.javafx.text.GlyphLayout;

public final class XPFontFactory extends WindowsFontFactory {
    public static XPFontFactory getFactory() {
        return new XPFontFactory();
    }

    @Override
    protected PrismFontFile createFontFile(String name, String filename, int index, boolean register,
                                           boolean embedded, boolean copy, boolean tracked) throws Exception {
        return new XPFontFile(name, filename, index, register, embedded, copy, tracked);
    }

    @Override
    public FontFallbackInfo getFallbacks(FontResource primaryResource) {
        FontFallbackInfo info = super.getFallbacks(primaryResource);
        // East Asian language support can be installed without a Tahoma font link.
        addInstalledFallback(info, "SimSun", "simsun.ttc");
        addInstalledFallback(info, "MingLiU", "mingliu.ttc");
        return info;
    }

    private static void addInstalledFallback(FontFallbackInfo info, String name, String filename) {
        String path = getPathNameWindows(filename);
        if (!info.containsName(name) && new File(path).isFile()) {
            info.add(name, path, null);
        }
    }

    @Override
    public boolean isLCDTextSupported() {
        return false;
    }

    @Override
    public GlyphLayout createGlyphLayout() {
        return new XPGlyphLayout();
    }
}

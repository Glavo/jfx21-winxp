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

import java.awt.Font;
import java.awt.Rectangle;
import java.awt.font.FontRenderContext;
import java.io.File;
import java.io.FileInputStream;

import com.sun.javafx.font.FontStrikeDesc;
import com.sun.javafx.font.PrismFontFile;
import com.sun.javafx.geom.transform.BaseTransform;

final class XPFontFile extends PrismFontFile {
    static final FontRenderContext CONTEXT = new FontRenderContext(null, true, true);
    final Font face;
    private final Font designFont;

    XPFontFile(String name, String filename, int index, boolean register,
               boolean embedded, boolean copy, boolean tracked) throws Exception {
        super(name, filename, index, register, embedded, copy, tracked);
        File file = new File(getFileName());
        // Give Java2D its own copy if Prism owns the lifetime of the file.
        if (copy || isDecoded()) {
            try (var stream = new FileInputStream(file)) {
                face = Font.createFonts(stream)[getFontIndex()];
            }
        } else {
            face = Font.createFonts(file)[getFontIndex()];
        }
        designFont = face.deriveFont((float)getUnitsPerEm());
    }

    @Override
    protected int[] createGlyphBoundingBox(int code) {
        Rectangle box = designFont.createGlyphVector(CONTEXT, new int[] {code})
                                  .getGlyphOutline(0).getBounds();
        return new int[] {box.x, -(box.y + box.height), box.x + box.width, -box.y};
    }

    @Override
    protected XPFontStrike createStrike(float size, BaseTransform tx, int aaMode, FontStrikeDesc desc) {
        return new XPFontStrike(this, size, tx, aaMode, desc);
    }

    @Override
    public boolean isColorGlyph(int glyphID) {
        return false;
    }
}

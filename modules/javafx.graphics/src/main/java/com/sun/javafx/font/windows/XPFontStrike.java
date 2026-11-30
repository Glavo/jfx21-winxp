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
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.PathIterator;

import com.sun.javafx.font.DisposerRecord;
import com.sun.javafx.font.FontStrikeDesc;
import com.sun.javafx.font.Glyph;
import com.sun.javafx.font.PrismFontFactory;
import com.sun.javafx.font.PrismFontStrike;
import com.sun.javafx.geom.Path2D;
import com.sun.javafx.geom.transform.BaseTransform;

final class XPFontStrike extends PrismFontStrike<XPFontFile> {
    private final Font font;
    final FontRenderContext context;

    XPFontStrike(XPFontFile file, float size, BaseTransform tx, int aaMode, FontStrikeDesc desc) {
        super(file, size, tx, aaMode, desc);
        font = file.face.deriveFont(size);
        AffineTransform matrix = new AffineTransform(tx.getMxx(), tx.getMyx(), tx.getMxy(), tx.getMyy(), 0, 0);
        context = new FontRenderContext(matrix, true, true);
        drawShapes = size * Math.max(Math.hypot(tx.getMxx(), tx.getMyx()),
                                     Math.hypot(tx.getMxy(), tx.getMyy())) > PrismFontFactory.getFontSizeLimit();
    }

    @Override
    protected DisposerRecord createDisposer(FontStrikeDesc desc) {
        return null;
    }

    @Override
    protected Glyph createGlyph(int code) {
        return new XPGlyph(this, code);
    }

    GlyphVector glyphVector(int code) {
        return font.createGlyphVector(context, new int[] {code});
    }

    @Override
    protected Path2D createGlyphOutline(int code) {
        PathIterator it = font.createGlyphVector(XPFontFile.CONTEXT, new int[] {code})
                              .getGlyphOutline(0).getPathIterator(null);
        Path2D path = new Path2D(it.getWindingRule());
        float[] p = new float[6];
        while (!it.isDone()) {
            switch (it.currentSegment(p)) {
                case PathIterator.SEG_MOVETO -> path.moveTo(p[0], p[1]);
                case PathIterator.SEG_LINETO -> path.lineTo(p[0], p[1]);
                case PathIterator.SEG_QUADTO -> path.quadTo(p[0], p[1], p[2], p[3]);
                case PathIterator.SEG_CUBICTO -> path.curveTo(p[0], p[1], p[2], p[3], p[4], p[5]);
                case PathIterator.SEG_CLOSE -> path.closePath();
            }
            it.next();
        }
        return path;
    }
}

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
import java.awt.font.GlyphVector;

import com.sun.javafx.font.CharToGlyphMapper;
import com.sun.javafx.font.CompositeFontResource;
import com.sun.javafx.font.FontResource;
import com.sun.javafx.font.FontStrike;
import com.sun.javafx.font.PGFont;
import com.sun.javafx.scene.text.TextSpan;
import com.sun.javafx.text.GlyphLayout;
import com.sun.javafx.text.PrismTextLayout;
import com.sun.javafx.text.TextRun;

final class XPGlyphLayout extends GlyphLayout {
    @Override
    protected TextRun addTextRun(PrismTextLayout layout, char[] text, int start, int length,
                                 PGFont font, TextSpan span, byte level) {
        if (length == 0 || font == null || !(font.getFontResource() instanceof CompositeFontResource composite)) {
            return super.addTextRun(layout, text, start, length, font, span, level);
        }
        int end = start + length;
        int runStart = start;
        int slot = 0;
        for (int i = start; i < end;) {
            int cp = Character.codePointAt(text, i, end);
            int nextSlot = i > start && staysWithBase(composite, slot, cp)
                    ? slot : composite.getGlyphMapper().charToGlyph(cp) >>> 24;
            if (i > start && nextSlot != slot) {
                layout.addTextRun(new TextRun(runStart, i - runStart, level, true, 0, span, slot, false));
                runStart = i;
            }
            slot = nextSlot;
            i += Character.charCount(cp);
        }
        TextRun run = new TextRun(runStart, end - runStart, level, true, 0, span, slot, false);
        layout.addTextRun(run);
        return run;
    }

    private static boolean staysWithBase(CompositeFontResource font, int slot, int codePoint) {
        if (codePoint >= 0xfe00 && codePoint <= 0xfe0f || codePoint >= 0xe0100 && codePoint <= 0xe01ef) {
            return true; // Variation selector
        }
        return switch (Character.getType(codePoint)) {
            case Character.FORMAT -> true;
            case Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK, Character.ENCLOSING_MARK ->
                font.getSlotResource(slot).getGlyphMapper().charToGlyph(codePoint) != CharToGlyphMapper.MISSING_GLYPH;
            default -> false;
        };
    }

    @Override
    public void layout(TextRun run, PGFont font, FontStrike strike, char[] text) {
        FontResource resource = font.getFontResource();
        int slot = run.getSlot();
        if (resource instanceof CompositeFontResource composite) {
            resource = composite.getSlotResource(slot);
        }
        Font face = ((XPFontFile)resource).face.deriveFont(font.getSize());
        int direction = run.isLeftToRight() ? Font.LAYOUT_LEFT_TO_RIGHT : Font.LAYOUT_RIGHT_TO_LEFT;
        GlyphVector vector = face.layoutGlyphVector(XPFontFile.CONTEXT, text, run.getStart(), run.getEnd(), direction);
        int count = vector.getNumGlyphs();
        int[] codes = vector.getGlyphCodes(0, count, null);
        for (int i = 0; i < count; i++) {
            codes[i] |= slot << 24;
        }
        run.shape(count, codes, vector.getGlyphPositions(0, count + 1, null),
                  vector.getGlyphCharIndices(0, count, null));
    }
}

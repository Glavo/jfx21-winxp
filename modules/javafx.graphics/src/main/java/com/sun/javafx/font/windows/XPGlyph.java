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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;

import com.sun.javafx.font.Glyph;
import com.sun.javafx.geom.RectBounds;
import com.sun.javafx.geom.Shape;

final class XPGlyph implements Glyph {
    private static final byte[] EMPTY = new byte[0];
    private final XPFontStrike strike;
    private final int code;
    private Rectangle bounds;
    private byte[] pixels;

    XPGlyph(XPFontStrike strike, int code) {
        this.strike = strike;
        this.code = code;
    }

    private void rasterize() {
        if (pixels != null) return;
        GlyphVector vector = strike.glyphVector(code);
        bounds = vector.getGlyphPixelBounds(0, strike.context, 0, 0);
        if (bounds.isEmpty()) {
            pixels = EMPTY;
            return;
        }
        BufferedImage mask = new BufferedImage(bounds.width, bounds.height, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D graphics = mask.createGraphics();
        try {
            graphics.translate(-bounds.x, -bounds.y);
            graphics.transform(strike.context.getTransform());
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            graphics.setColor(Color.WHITE);
            graphics.drawGlyphVector(vector, 0, 0);
        } finally {
            graphics.dispose();
        }
        pixels = ((DataBufferByte)mask.getRaster().getDataBuffer()).getData();
    }

    @Override
    public int getGlyphCode() {
        return code;
    }

    @Override
    public Shape getShape() {
        return strike.createGlyphOutline(code);
    }

    @Override
    public boolean isLCDGlyph() {
        return false;
    }

    @Override
    public RectBounds getBBox() {
        float[] box = strike.getFontResource().getGlyphBoundingBox(code, strike.getSize(), null);
        return new RectBounds(box[0], box[1], box[2], box[3]);
    }

    @Override
    public float getAdvance() {
        return strike.getFontResource().getAdvance(code, strike.getSize());
    }

    @Override
    public float getPixelXAdvance() {
        return (float)(getAdvance() * strike.getTransform().getMxx());
    }

    @Override
    public float getPixelYAdvance() {
        return (float)(getAdvance() * strike.getTransform().getMyx());
    }

    @Override
    public byte[] getPixelData(int subPixel) {
        return getPixelData();
    }

    @Override
    public byte[] getPixelData() {
        rasterize();
        return pixels;
    }

    @Override
    public int getOriginX() {
        rasterize();
        return bounds.x;
    }

    @Override
    public int getOriginY() {
        rasterize();
        return bounds.y;
    }

    @Override
    public int getWidth() {
        rasterize();
        return bounds.width;
    }

    @Override
    public int getHeight() {
        rasterize();
        return bounds.height;
    }
}

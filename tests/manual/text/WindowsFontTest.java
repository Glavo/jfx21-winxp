/*
 * Copyright (c) 2026, the OpenJFX contributors. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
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

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.MoveTo;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class WindowsFontTest extends Application {
    private static final String HAN = "\u4e2d\u6587";

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static String ink(Text node) {
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.WHITE);
        WritableImage image = node.snapshot(params, null);
        StringBuilder mask = new StringBuilder();
        for (int y = 0; y < (int)image.getHeight(); y++) {
            for (int x = 0; x < (int)image.getWidth(); x++) {
                if (image.getPixelReader().getColor(x, y).getBrightness() < 0.7) {
                    mask.append(x).append(',').append(y).append(' ');
                }
            }
        }
        return mask.toString();
    }

    private static void checkControl(Control control, Consumer<String> setText) {
        Set<String> masks = new HashSet<>();
        for (String ch : new String[] {"A", HAN.substring(0, 1), HAN.substring(1), "\u0378"}) {
            setText.accept(ch);
            control.getScene().getRoot().layout();
            Text node = (Text)control.lookup(".text");
            check(node != null && ch.equals(node.getText()), "Missing control text");
            String mask = ink(node);
            check(ch.equals("\u0378") || !mask.isEmpty(), "Empty glyph in " + control.getClass());
            check(masks.add(mask), "Duplicate glyph in " + control.getClass());
        }
        setText.accept("JavaFX " + HAN);
        control.getScene().getRoot().layout();
        Text node = (Text)control.lookup(".text");
        double width = node.getLayoutBounds().getWidth();
        check(width > 0 && node.hitTest(new Point2D(width + 1, 0)).getInsertionIndex() == node.getText().length(),
              "Incorrect mixed-text hit test");
        for (int i = 7; i < 9; i++) {
            double left = ((MoveTo)node.caretShape(i, true)[0]).getX();
            double right = ((MoveTo)node.caretShape(i + 1, true)[0]).getX();
            check(right > left && node.hitTest(new Point2D(left + (right - left) / 4, 0)).getInsertionIndex() == i,
                  "Incorrect caret position inside mixed text");
        }
        WritableImage shown = control.snapshot(null, null);
        node.setOpacity(0);
        WritableImage hidden = control.snapshot(null, null);
        node.setOpacity(1);
        int differences = 0;
        for (int y = 0; y < (int)shown.getHeight(); y++) {
            for (int x = 0; x < (int)shown.getWidth(); x++) {
                if (shown.getPixelReader().getArgb(x, y) != hidden.getPixelReader().getArgb(x, y)) differences++;
            }
        }
        check(differences > 20, "Text missing from control snapshot");
    }

    @Override
    public void start(Stage stage) throws Exception {
        Label label = new Label();
        Button button = new Button();
        TextField field = new TextField();
        VBox root = new VBox(label, button, field);
        root.setStyle("-fx-font-family: Tahoma; -fx-font-size: 24px; -fx-text-fill: black;");
        stage.setScene(new Scene(root, 330, 170));
        stage.show();
        try {
            checkControl(label, label::setText);
            checkControl(button, button::setText);
            checkControl(field, field::setText);
            root.setStyle("-fx-font-size: 24px;");
            root.applyCss();
            checkControl(label, label::setText);
            field.selectRange(7, 9);
            check(HAN.equals(field.getSelectedText()), "Incorrect mixed-text selection");
            field.replaceSelection("X");
            check("JavaFX X".equals(field.getText()) && field.getCaretPosition() == 8, "Incorrect caret after edit");

            Text sample = new Text();
            sample.setFont(Font.font("Tahoma", 32));
            sample.setText("\u0644");
            double isolatedWidth = sample.getLayoutBounds().getWidth();
            sample.setText("\u0627");
            isolatedWidth += sample.getLayoutBounds().getWidth();
            sample.setText("\u0644\u0627");
            check(sample.getLayoutBounds().getWidth() < isolatedWidth - 1 && !ink(sample).isEmpty(),
                  "Arabic lam-alef did not shape");
            sample.setFont(Font.font("Tahoma", 100));
            sample.setRotate(15);
            sample.setText(HAN.substring(0, 1));
            String large = ink(sample);
            sample.setText(HAN.substring(1));
            check(!large.isEmpty() && !ink(sample).isEmpty() && !large.equals(ink(sample)),
                  "Missing rotated glyph outline");

            Path collection = Path.of(System.getenv("WINDIR"), "Fonts", "simsun.ttc");
            try (InputStream stream = Files.newInputStream(collection)) {
                Font[] faces = Font.loadFonts(stream, 24);
                check(faces != null && faces.length >= 2, "Could not load the SimSun collection");
                for (Font face : faces) {
                    sample.setFont(face);
                    sample.setText(HAN.substring(0, 1));
                    String first = ink(sample);
                    sample.setText(HAN.substring(1));
                    String second = ink(sample);
                    check(!first.isEmpty() && !second.isEmpty() && !first.equals(second), "Missing glyph in " + face);
                }
            }
            System.out.println("Windows font checks passed");
        } finally {
            stage.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

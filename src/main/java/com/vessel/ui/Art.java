package com.vessel.ui;

import javafx.animation.FadeTransition;
import javafx.animation.Animation;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

/**
 * Small helper methods for drawing with JavaFX shapes.
 * All the game art (rooms, enemies, cards) is made from simple shapes,
 * so these helpers keep that drawing code short and easy to read.
 */
class Art {

    static Rectangle rect(double x, double y, double width, double height, Paint fill) {
        Rectangle r = new Rectangle(x, y, width, height);
        r.setFill(fill);
        return r;
    }

    static Circle circle(double x, double y, double radius, Paint fill) {
        return new Circle(x, y, radius, fill);
    }

    static Ellipse ellipse(double x, double y, double radiusX, double radiusY, Paint fill) {
        Ellipse e = new Ellipse(x, y, radiusX, radiusY);
        e.setFill(fill);
        return e;
    }

    // Points are given as x1, y1, x2, y2, ...
    static Polygon poly(Paint fill, double... points) {
        Polygon p = new Polygon(points);
        p.setFill(fill);
        return p;
    }

    static Line line(double x1, double y1, double x2, double y2, double width, Paint color) {
        Line l = new Line(x1, y1, x2, y2);
        l.setStrokeWidth(width);
        l.setStroke(color);
        l.setStrokeLineCap(StrokeLineCap.ROUND);
        return l;
    }

    // A soft circle of light that fades out at the edges (used for torches, eyes, magic).
    static Circle glow(double x, double y, double radius, Color color) {
        RadialGradient light = new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, color), new Stop(1, Color.TRANSPARENT));
        Circle c = new Circle(x, y, radius);
        c.setFill(light);
        c.setMouseTransparent(true);
        return c;
    }

    // A top-to-bottom color fade.
    static LinearGradient vertical(Color top, Color bottom) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, top), new Stop(1, bottom));
    }

    // A left-to-right color fade (used to make pillars look round).
    static LinearGradient horizontal(Color left, Color middle, Color right) {
        return new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, left), new Stop(0.5, middle), new Stop(1, right));
    }

    static Color web(String hex) {
        return Color.web(hex);
    }

    static Color web(String hex, double opacity) {
        return Color.web(hex, opacity);
    }

    // Makes a node fade in and out forever, like a flickering flame.
    static void flicker(Node node, double seconds) {
        FadeTransition fade = new FadeTransition(Duration.seconds(seconds), node);
        fade.setFromValue(1.0);
        fade.setToValue(0.55);
        fade.setAutoReverse(true);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.play();
    }
}

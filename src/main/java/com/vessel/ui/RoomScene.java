package com.vessel.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;

import java.util.Random;

import static com.vessel.ui.Art.circle;
import static com.vessel.ui.Art.ellipse;
import static com.vessel.ui.Art.flicker;
import static com.vessel.ui.Art.glow;
import static com.vessel.ui.Art.horizontal;
import static com.vessel.ui.Art.line;
import static com.vessel.ui.Art.poly;
import static com.vessel.ui.Art.rect;
import static com.vessel.ui.Art.vertical;
import static com.vessel.ui.Art.web;

/**
 * Draws the background for a room. The look is picked from the room's name:
 * "Crypt" or "Caverns" picks the region, and "Entrance", "Hall" or "Lair" picks the room.
 * This is only UI code. It reads the room name and does not change any game rules.
 */
class RoomScene {
    static final double WIDTH = 1100;
    static final double HEIGHT = 380;
    // The y position of the floor line, where the hero and enemy stand.
    static final double FLOOR_Y = 300;

    static Pane create(String roomName) {
        Pane pane = new Pane();
        pane.setPrefSize(WIDTH, HEIGHT);
        pane.setClip(new Rectangle(WIDTH, HEIGHT));

        boolean caverns = roomName.contains("Caverns");
        boolean crypt = roomName.contains("Crypt");

        if (crypt && roomName.contains("Entrance")) {
            cryptEntrance(pane);
        } else if (crypt && roomName.contains("Hall")) {
            cryptHall(pane);
        } else if (crypt && roomName.contains("Lair")) {
            cryptLair(pane);
        } else if (caverns && roomName.contains("Entrance")) {
            cavernEntrance(pane);
        } else if (caverns && roomName.contains("Hall")) {
            cavernHall(pane);
        } else if (caverns && roomName.contains("Lair")) {
            cavernLair(pane);
        } else {
            // Any other name (like the exit) shows the surface at dawn.
            surface(pane);
        }
        return pane;
    }

    // ---------------- The Crypt ----------------

    // Stone brick wall, an arched doorway behind the enemy, and two torches.
    private static void cryptEntrance(Pane p) {
        p.getChildren().add(rect(0, 0, WIDTH, FLOOR_Y, vertical(web("#2e3340"), web("#171a21"))));

        // Brick pattern: every other row is shifted by half a brick.
        for (int row = 0; row * 30 < FLOOR_Y; row++) {
            double offset = (row % 2 == 0) ? 0 : 32;
            for (double x = -offset; x < WIDTH; x += 64) {
                Rectangle brick = rect(x, row * 30, 64, 30, Color.TRANSPARENT);
                brick.setStroke(web("#3c4250"));
                brick.setStrokeWidth(2);
                p.getChildren().add(brick);
            }
        }

        // Arched doorway that the enemy steps out of.
        p.getChildren().add(glow(800, 200, 160, web("#7d8fb3", 0.25)));
        Arc archTrim = new Arc(800, 100, 100, 100, 0, 180);
        archTrim.setType(ArcType.OPEN);
        archTrim.setFill(web("#07080a"));
        archTrim.setStroke(web("#5a6170"));
        archTrim.setStrokeWidth(12);
        p.getChildren().addAll(
                archTrim,
                rect(700, 100, 200, FLOOR_Y - 100, web("#07080a")),
                rect(694, 100, 12, FLOOR_Y - 100, web("#5a6170")),
                rect(894, 100, 12, FLOOR_Y - 100, web("#5a6170")));

        stoneFloor(p, web("#2a2c33"), web("#0e0f12"), web("#3c404b"));
        torch(p, 470, 130);
        torch(p, 1010, 130);
        cobweb(p, 0, 1);
        cobweb(p, WIDTH, -1);
    }

    // A long hall with pillars, red banners, a coffin and candles.
    private static void cryptHall(Pane p) {
        p.getChildren().add(rect(0, 0, WIDTH, FLOOR_Y, vertical(web("#283030"), web("#111515"))));
        p.getChildren().add(glow(550, 60, 420, web("#7fa89a", 0.12)));

        // Banners hang between the pillars.
        double[] bannerX = {195, 465, 735, 1005};
        for (double x : bannerX) {
            p.getChildren().addAll(
                    line(x - 34, 34, x + 34, 34, 4, web("#6b5a3a")),
                    poly(web("#6b1a1a"), x - 26, 36, x + 26, 36, x + 26, 170, x, 148, x - 26, 170),
                    circle(x, 84, 11, web("#c9a227")),
                    circle(x - 4, 82, 2.5, web("#6b1a1a")),
                    circle(x + 4, 82, 2.5, web("#6b1a1a")));
        }

        // A stone coffin against the back wall.
        p.getChildren().addAll(
                rect(410, FLOOR_Y - 46, 110, 46, web("#474d47")),
                rect(402, FLOOR_Y - 56, 126, 14, web("#5e655e")),
                line(465, FLOOR_Y - 40, 465, FLOOR_Y - 8, 4, web("#2e322e")),
                line(452, FLOOR_Y - 28, 478, FLOOR_Y - 28, 4, web("#2e322e")));

        // Pillars, drawn with a gradient so they look rounded.
        double[] pillarX = {60, 330, 600, 870};
        for (double x : pillarX) {
            p.getChildren().addAll(
                    rect(x, 20, 60, FLOOR_Y - 20, horizontal(web("#2c3232"), web("#5c6464"), web("#262b2b"))),
                    rect(x - 10, 10, 80, 18, web("#4d5555")),
                    rect(x - 10, FLOOR_Y - 18, 80, 18, web("#4d5555")));
        }

        stoneFloor(p, web("#2a302e"), web("#0c0f0e"), web("#3d4542"));
        candle(p, 150, FLOOR_Y + 30, web("#ffb347"));
        candle(p, 960, FLOOR_Y + 30, web("#ffb347"));
        candle(p, 560, FLOOR_Y + 20, web("#ffb347"));
    }

    // The Lich's lair: purple gloom, chains, an altar and a glowing green rune circle.
    private static void cryptLair(Pane p) {
        p.getChildren().add(rect(0, 0, WIDTH, HEIGHT, vertical(web("#2b1639"), web("#0b0510"))));
        p.getChildren().add(glow(800, 160, 300, web("#9b5cff", 0.25)));

        // Hanging chains.
        double[] chainX = {90, 260, 420, 640, 960, 1060};
        double[] chainLength = {120, 70, 150, 90, 130, 60};
        for (int i = 0; i < chainX.length; i++) {
            Line chain = line(chainX[i], 0, chainX[i], chainLength[i], 5, web("#4d4356"));
            chain.getStrokeDashArray().addAll(8.0, 5.0);
            p.getChildren().add(chain);
        }

        // Altar behind the enemy, with two green candles.
        p.getChildren().addAll(
                rect(715, FLOOR_Y - 72, 170, 72, web("#3a2c44")),
                rect(700, FLOOR_Y - 84, 200, 14, web("#4f3d5c")),
                poly(web("#2a1f33"), 760, FLOOR_Y - 55, 840, FLOOR_Y - 55, 800, FLOOR_Y - 15));
        candle(p, 720, FLOOR_Y - 84, web("#7dff9a"));
        candle(p, 880, FLOOR_Y - 84, web("#7dff9a"));

        p.getChildren().add(rect(0, FLOOR_Y, WIDTH, HEIGHT - FLOOR_Y, vertical(web("#1e1026"), web("#070309"))));

        // Glowing rune circle on the floor under the enemy.
        Group runes = new Group();
        Ellipse outer = ellipse(800, FLOOR_Y + 22, 175, 34, Color.TRANSPARENT);
        outer.setStroke(web("#6dff9a"));
        outer.setStrokeWidth(3);
        Ellipse inner = ellipse(800, FLOOR_Y + 22, 135, 24, Color.TRANSPARENT);
        inner.setStroke(web("#6dff9a", 0.6));
        inner.setStrokeWidth(2);
        runes.getChildren().addAll(outer, inner);
        runes.setEffect(new DropShadow(18, web("#6dff9a")));
        p.getChildren().add(runes);
        flicker(runes, 1.8);

        // Piles of skulls on both sides.
        double[][] skulls = {{60, 330}, {95, 340}, {130, 332}, {78, 315}, {112, 318},
                {990, 335}, {1025, 342}, {1060, 330}, {1008, 318}, {1043, 316}};
        for (double[] s : skulls) {
            skull(p, s[0], s[1]);
        }

        // Thin green mist near the floor.
        p.getChildren().addAll(
                ellipse(300, FLOOR_Y + 10, 260, 22, web("#6dff9a", 0.06)),
                ellipse(820, FLOOR_Y + 40, 300, 26, web("#6dff9a", 0.07)));
    }

    // ---------------- The Caverns ----------------

    // The mouth of the cave: dim daylight behind the hero, stalactites and glowing mushrooms.
    private static void cavernEntrance(Pane p) {
        p.getChildren().add(rect(0, 0, WIDTH, HEIGHT, vertical(web("#3b2e22"), web("#1a120c"))));

        // The opening of the cave, showing the gray sky outside.
        p.getChildren().addAll(
                poly(vertical(web("#7d8ea6"), web("#323d4d")),
                        40, FLOOR_Y, 60, 140, 120, 60, 220, 30, 330, 70, 390, 160, 410, FLOOR_Y),
                glow(230, 200, 260, web("#a9bcd6", 0.18)));

        // Darker patches of rock on the walls.
        p.getChildren().addAll(
                ellipse(600, 120, 120, 60, web("#2c2118")),
                ellipse(950, 200, 140, 70, web("#2c2118")),
                ellipse(720, 260, 90, 30, web("#33271c")));

        stalactites(p, web("#2a1f16"), new double[]{20, 450, 520, 610, 700, 820, 900, 1000, 1080});

        // Uneven rocky floor.
        p.getChildren().add(poly(vertical(web("#3a2c20"), web("#120c08")),
                0, FLOOR_Y, 150, FLOOR_Y - 8, 300, FLOOR_Y + 4, 500, FLOOR_Y - 6, 700, FLOOR_Y + 3,
                900, FLOOR_Y - 5, WIDTH, FLOOR_Y + 2, WIDTH, HEIGHT, 0, HEIGHT));
        p.getChildren().addAll(
                ellipse(560, FLOOR_Y + 40, 40, 14, web("#2a2018")),
                ellipse(1040, FLOOR_Y + 30, 50, 16, web("#2a2018")));

        mushroom(p, 520, FLOOR_Y + 20, 1.0);
        mushroom(p, 555, FLOOR_Y + 26, 0.7);
        mushroom(p, 1000, FLOOR_Y + 14, 1.2);
        mushroom(p, 1050, FLOOR_Y + 22, 0.8);
        mushroom(p, 80, FLOOR_Y + 30, 0.9);
    }

    // A huge cavern lit by blue and violet crystals, with an underground pool.
    private static void cavernHall(Pane p) {
        p.getChildren().add(rect(0, 0, WIDTH, HEIGHT, vertical(web("#10212f"), web("#05080c"))));

        // Far-away stalagmites, drawn as dark silhouettes.
        double[] farX = {40, 180, 380, 610, 760, 980};
        double[] farH = {120, 80, 150, 100, 70, 130};
        for (int i = 0; i < farX.length; i++) {
            p.getChildren().add(poly(web("#0b1722"),
                    farX[i] - 40, FLOOR_Y, farX[i], FLOOR_Y - farH[i], farX[i] + 40, FLOOR_Y));
        }

        stalactites(p, web("#0a141d"), new double[]{60, 150, 300, 440, 560, 700, 850, 1000});

        p.getChildren().add(rect(0, FLOOR_Y, WIDTH, HEIGHT - FLOOR_Y, vertical(web("#14222c"), web("#06090c"))));

        crystals(p, 120, FLOOR_Y + 10, web("#5fd4ff"));
        crystals(p, 1010, FLOOR_Y + 6, web("#b48cff"));
        crystals(p, 540, FLOOR_Y - 2, web("#5fd4ff"));

        // Underground pool with a few light ripples.
        p.getChildren().addAll(
                ellipse(520, FLOOR_Y + 55, 200, 20, vertical(web("#2b6f9e"), web("#0b2638"))),
                line(430, FLOOR_Y + 52, 480, FLOOR_Y + 52, 2, web("#bfe8ff", 0.5)),
                line(540, FLOOR_Y + 60, 600, FLOOR_Y + 60, 2, web("#bfe8ff", 0.4)));
    }

    // The Wyrm's lair: a river of lava, glowing cracks, bones and floating embers.
    private static void cavernLair(Pane p) {
        p.getChildren().add(rect(0, 0, WIDTH, HEIGHT, vertical(web("#3d1008"), web("#0e0302"))));

        // Rock spires in the background.
        p.getChildren().addAll(
                poly(web("#1b0704"), 0, FLOOR_Y, 60, 80, 130, FLOOR_Y),
                poly(web("#1b0704"), 330, FLOOR_Y, 400, 120, 460, FLOOR_Y),
                poly(web("#1b0704"), 900, FLOOR_Y, 990, 60, 1070, FLOOR_Y));

        // Lava river along the back of the room.
        Rectangle lava = rect(0, FLOOR_Y - 26, WIDTH, 26,
                vertical(web("#ffb13b"), web("#b32400")));
        Node lavaGlow = glow(550, FLOOR_Y - 14, 600, web("#ff6a00", 0.35));
        p.getChildren().addAll(lavaGlow, lava);
        flicker(lavaGlow, 2.2);

        p.getChildren().add(rect(0, FLOOR_Y, WIDTH, HEIGHT - FLOOR_Y, vertical(web("#220a07"), web("#080202"))));

        // Glowing cracks in the floor.
        Group cracks = new Group(
                crack(40, 330, 120, 345, 180, 338, 260, 360),
                crack(470, 320, 520, 340, 600, 335, 640, 365),
                crack(880, 350, 940, 330, 1010, 345, 1090, 335));
        cracks.setEffect(new DropShadow(10, web("#ff7a1a")));
        p.getChildren().add(cracks);

        // Bones scattered on the floor.
        bone(p, 120, 365, 165, 352);
        bone(p, 560, 360, 600, 372);
        bone(p, 1000, 368, 1050, 360);

        // Embers floating in the air. A fixed seed means they are in the same spots every time.
        Random random = new Random(7);
        for (int i = 0; i < 26; i++) {
            Node ember = circle(random.nextDouble() * WIDTH, random.nextDouble() * FLOOR_Y,
                    1.5 + random.nextDouble() * 2, web("#ffb347"));
            p.getChildren().add(ember);
            flicker(ember, 0.6 + random.nextDouble());
        }
    }

    // ---------------- The surface (shown when the hero escapes) ----------------

    private static void surface(Pane p) {
        p.getChildren().addAll(
                rect(0, 0, WIDTH, HEIGHT, vertical(web("#2d4a73"), web("#f2b36b"))),
                glow(550, FLOOR_Y, 360, web("#fff1c2", 0.9)),
                poly(web("#3d3a4a"), 0, FLOOR_Y, 200, 200, 420, FLOOR_Y),
                poly(web("#4a4656"), 300, FLOOR_Y, 600, 170, 900, FLOOR_Y),
                poly(web("#3d3a4a"), 750, FLOOR_Y, 960, 210, WIDTH, FLOOR_Y),
                rect(0, FLOOR_Y, WIDTH, HEIGHT - FLOOR_Y, vertical(web("#3c5a34"), web("#1b2a17"))));
    }

    // ---------------- Small pieces used by the rooms above ----------------

    // A stone floor with lines that point toward the middle, to give a sense of depth.
    private static void stoneFloor(Pane p, Color top, Color bottom, Color lines) {
        p.getChildren().add(rect(0, FLOOR_Y, WIDTH, HEIGHT - FLOOR_Y, vertical(top, bottom)));
        for (double x = 0; x <= WIDTH; x += 110) {
            p.getChildren().add(line(x, FLOOR_Y, x + (x - WIDTH / 2) * 0.4, HEIGHT, 2, lines));
        }
        p.getChildren().addAll(
                line(0, FLOOR_Y, WIDTH, FLOOR_Y, 3, lines),
                line(0, FLOOR_Y + 32, WIDTH, FLOOR_Y + 32, 2, lines));
    }

    private static void torch(Pane p, double x, double y) {
        Node light = glow(x, y - 12, 120, web("#ff9a3c", 0.4));
        Group flame = new Group(
                poly(web("#ff7a1a"), x - 11, y - 6, x, y - 44, x + 11, y - 6),
                poly(web("#ffe27a"), x - 5, y - 6, x, y - 26, x + 5, y - 6));
        p.getChildren().addAll(light,
                rect(x - 5, y, 10, 42, web("#3b2f25")),
                rect(x - 13, y - 8, 26, 10, web("#5a4632")),
                flame);
        flicker(light, 0.9);
        flicker(flame, 0.5);
    }

    private static void candle(Pane p, double x, double baseY, Color flameColor) {
        Node light = glow(x, baseY - 26, 50, Color.color(flameColor.getRed(), flameColor.getGreen(),
                flameColor.getBlue(), 0.45));
        Node flame = poly(flameColor, x - 4, baseY - 20, x, baseY - 34, x + 4, baseY - 20);
        p.getChildren().addAll(light, rect(x - 5, baseY - 20, 10, 20, web("#e8dcc0")), flame);
        flicker(light, 1.1);
    }

    // Spider web lines in a top corner. dir is 1 for the left corner and -1 for the right.
    private static void cobweb(Pane p, double cornerX, int dir) {
        Color silk = web("#c8c8d2", 0.3);
        for (int angle = 0; angle <= 90; angle += 18) {
            double radians = Math.toRadians(angle);
            p.getChildren().add(line(cornerX, 0, cornerX + dir * Math.cos(radians) * 120,
                    Math.sin(radians) * 120, 1, silk));
        }
        for (int r = 35; r <= 105; r += 35) {
            Polyline ring = new Polyline();
            for (int angle = 0; angle <= 90; angle += 18) {
                double radians = Math.toRadians(angle);
                ring.getPoints().addAll(cornerX + dir * Math.cos(radians) * r, Math.sin(radians) * r);
            }
            ring.setStroke(silk);
            p.getChildren().add(ring);
        }
    }

    private static void skull(Pane p, double x, double y) {
        p.getChildren().addAll(
                circle(x, y, 13, web("#d8d0b8")),
                rect(x - 7, y + 6, 14, 9, web("#d8d0b8")),
                circle(x - 5, y - 1, 3.5, web("#140a18")),
                circle(x + 5, y - 1, 3.5, web("#140a18")));
    }

    // Rock spikes hanging from the ceiling.
    private static void stalactites(Pane p, Color color, double[] xs) {
        for (int i = 0; i < xs.length; i++) {
            double length = 50 + (i * 37) % 70; // varied lengths without needing random numbers
            p.getChildren().add(poly(color, xs[i] - 22, 0, xs[i], length, xs[i] + 22, 0));
        }
    }

    private static void mushroom(Pane p, double x, double baseY, double size) {
        Node light = glow(x, baseY - 18 * size, 40 * size, web("#3fe0c5", 0.45));
        p.getChildren().addAll(light,
                rect(x - 3 * size, baseY - 18 * size, 6 * size, 18 * size, web("#d8d2b8")),
                ellipse(x, baseY - 18 * size, 15 * size, 8 * size, web("#3fe0c5")));
        flicker(light, 1.4);
    }

    // A cluster of three glowing crystals.
    private static void crystals(Pane p, double x, double baseY, Color color) {
        Node light = glow(x, baseY - 40, 110, Color.color(color.getRed(), color.getGreen(), color.getBlue(), 0.35));
        p.getChildren().addAll(light,
                poly(color.darker(), x - 30, baseY, x - 42, baseY - 50, x - 30, baseY - 70, x - 18, baseY - 50),
                poly(color, x - 10, baseY, x - 16, baseY - 80, x, baseY - 110, x + 14, baseY - 80, x + 8, baseY),
                poly(color.brighter(), x + 14, baseY, x + 22, baseY - 45, x + 36, baseY - 58, x + 34, baseY - 20));
        flicker(light, 2.0);
    }

    private static Polyline crack(double... points) {
        Polyline crack = new Polyline(points);
        crack.setStroke(web("#ff8a2a"));
        crack.setStrokeWidth(3);
        return crack;
    }

    private static void bone(Pane p, double x1, double y1, double x2, double y2) {
        Color color = web("#cfc4a6");
        p.getChildren().addAll(
                line(x1, y1, x2, y2, 5, color),
                circle(x1, y1, 4, color),
                circle(x2, y2, 4, color));
    }
}

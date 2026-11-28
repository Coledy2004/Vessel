package com.vessel.ui;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.transform.Scale;

import static com.vessel.ui.Art.circle;
import static com.vessel.ui.Art.ellipse;
import static com.vessel.ui.Art.glow;
import static com.vessel.ui.Art.line;
import static com.vessel.ui.Art.poly;
import static com.vessel.ui.Art.rect;
import static com.vessel.ui.Art.vertical;
import static com.vessel.ui.Art.web;

/**
 * Draws the hero and the enemies out of simple shapes.
 * Every drawing uses (0, 0) as the point between the character's feet, and "up" is negative y.
 * That makes it easy to stand any character on the floor of any room.
 * The enemy drawing is picked by the enemy's name, so the game code does not change.
 */
class CharacterArt {

    // The hero ("The Vessel"): a hooded figure with glowing eyes, facing right.
    static Group hero() {
        Group g = new Group();
        g.getChildren().addAll(
                glow(0, -110, 120, web("#6ffff0", 0.12)),
                // cloak and ragged hem
                poly(vertical(web("#2c3e48"), web("#141c21")), -42, 0, 42, 0, 28, -150, 0, -168, -28, -150),
                poly(web("#0f1518"), -42, 0, -30, -14, -18, 0, -6, -14, 6, 0, 18, -14, 30, 0),
                // arm reaching forward with a dagger
                poly(web("#24343d"), 12, -140, 56, -116, 50, -100, 8, -118),
                line(58, -110, 88, -142, 4, web("#d0d7e0")),
                line(52, -104, 64, -116, 5, web("#6b4a2c")),
                circle(55, -108, 6, web("#c9b9a6")),
                // hood and dark face
                poly(web("#1d2a31"), -30, -150, 30, -150, 26, -198, 4, -222, -24, -198),
                ellipse(8, -180, 15, 18, web("#05080a")),
                // glowing eyes
                glow(8, -183, 22, web("#6ffff0", 0.5)),
                circle(3, -183, 3, web("#b8fff8")),
                circle(15, -183, 3, web("#b8fff8")));
        return g;
    }

    // Picks the drawing for an enemy from its name.
    static Group enemy(String name) {
        Group art;
        switch (name) {
            case "Skeleton" -> art = skeleton();
            case "Grave Knight" -> art = graveKnight();
            case "Lich" -> art = lich();
            case "Cave Spider" -> art = caveSpider();
            case "Stone Troll" -> art = stoneTroll();
            case "Wyrm" -> art = wyrm();
            default -> art = unknownMonster();
        }
        // The spider is drawn small, so make it bigger. Scaling around (0, 0) keeps its feet on the floor.
        if (name.equals("Cave Spider")) {
            art.getTransforms().add(new Scale(1.4, 1.4, 0, 0));
        }
        return art;
    }

    // ---------------- The Crypt ----------------

    private static Group skeleton() {
        Color bone = web("#e6dfc8");
        Color shade = web("#a69f88");
        Group g = new Group();
        g.getChildren().addAll(
                // legs and feet
                line(-14, -92, -22, -48, 7, bone), line(-22, -48, -18, -4, 6, bone),
                line(14, -92, 22, -48, 7, bone), line(22, -48, 18, -4, 6, bone),
                ellipse(-24, -3, 12, 4, bone), ellipse(24, -3, 12, 4, bone),
                // hips and spine
                ellipse(0, -96, 24, 11, shade),
                line(0, -100, 0, -178, 6, shade));
        // ribs
        for (int i = 0; i < 4; i++) {
            Ellipse rib = ellipse(0, -168 + i * 15, 30 - i * 4, 7, Color.TRANSPARENT);
            rib.setStroke(bone);
            rib.setStrokeWidth(4);
            g.getChildren().add(rib);
        }
        g.getChildren().addAll(
                line(-34, -180, 34, -180, 6, bone),
                // arm holding a rusty sword (toward the hero)
                line(-60, -110, -76, -232, 6, web("#9c6b45")),
                line(-72, -116, -46, -112, 5, web("#5b3b22")),
                line(-34, -180, -50, -140, 5, bone), line(-50, -140, -60, -112, 5, bone),
                circle(-60, -110, 5, bone),
                // other arm hanging down
                line(34, -180, 46, -135, 5, bone), line(46, -135, 44, -96, 5, bone),
                // skull
                circle(0, -205, 23, bone),
                rect(-13, -194, 26, 14, bone),
                circle(-8, -207, 6, web("#111111")),
                circle(8, -207, 6, web("#111111")),
                circle(-8, -207, 2.5, web("#ff3b3b")),
                circle(8, -207, 2.5, web("#ff3b3b")),
                poly(web("#111111"), -3, -196, 3, -196, 0, -201),
                line(-8, -186, 8, -186, 2, web("#555048")));
        return g;
    }

    private static Group graveKnight() {
        Color steel = web("#5f6874");
        Color darkSteel = web("#373d46");
        Polygon shield = poly(web("#3d4654"), -98, -200, -36, -200, -36, -132, -67, -84, -98, -132);
        shield.setStroke(web("#8a9099"));
        shield.setStrokeWidth(4);
        Group g = new Group();
        g.getChildren().addAll(
                // torn cape behind the body
                poly(web("#4a1414"), -40, -190, 40, -190, 56, -8, 22, -24, -8, -4, -48, -16),
                // legs and boots
                rect(-30, -92, 24, 86, darkSteel), rect(6, -92, 24, 86, darkSteel),
                rect(-34, -12, 30, 12, web("#252a31")), rect(4, -12, 30, 12, web("#252a31")),
                // chest armor and belt
                poly(vertical(web("#7a838f"), steel), -46, -200, 46, -200, 32, -92, -32, -92),
                rect(-34, -104, 68, 12, web("#3a2a1a")),
                rect(-6, -103, 12, 10, web("#c9a227")),
                ellipse(-48, -196, 22, 16, web("#7a838f")),
                ellipse(48, -196, 22, 16, web("#7a838f")),
                // sword arm
                rect(42, -190, 16, 72, steel),
                line(50, -122, 50, -262, 7, web("#cfd6df")),
                line(36, -126, 64, -126, 6, web("#c9a227")),
                line(50, -120, 50, -100, 5, web("#3a2a1a")),
                // helmet with a glowing visor slit and a red plume
                poly(web("#8b1e1e"), -4, -262, 30, -290, 14, -258),
                rect(-25, -262, 50, 60, steel),
                rect(-19, -240, 38, 7, web("#050608")),
                glow(0, -237, 30, web("#6fd3ff", 0.6)),
                rect(-15, -238, 30, 3, web("#a8e6ff")),
                // kite shield with a rusty cross
                shield,
                line(-67, -192, -67, -100, 6, web("#7a2b1b")),
                line(-92, -165, -42, -165, 6, web("#7a2b1b")));
        return g;
    }

    private static Group lich() {
        Color bone = web("#ddd5bd");
        Group g = new Group();
        g.getChildren().addAll(
                glow(0, -140, 170, web("#9b5cff", 0.28)),
                // staff with a green orb
                line(-76, 0, -76, -262, 6, web("#4a3326")),
                line(-76, -262, -88, -280, 3, web("#4a3326")),
                line(-76, -262, -64, -280, 3, web("#4a3326")),
                glow(-76, -282, 44, web("#7dff9a", 0.8)),
                circle(-76, -282, 11, web("#c8ffd4")),
                // long robe with ragged hem and gold trim
                poly(vertical(web("#4e2c70"), web("#1d0f2b")), -66, 0, 66, 0, 30, -190, -30, -190),
                poly(web("#12081c"), -66, 0, -48, -16, -30, 0, -12, -16, 6, 0, 24, -16, 42, 0, 66, 0, 54, -14),
                line(0, -186, 0, -6, 3, web("#c9a227")),
                // sleeves and bony hands
                poly(web("#3e2259"), -28, -180, -80, -152, -80, -132, -22, -150),
                circle(-76, -142, 7, bone),
                poly(web("#3e2259"), 28, -180, 56, -120, 40, -114, 22, -150),
                circle(50, -114, 6, bone),
                // hood and skull face
                poly(web("#341c4a"), -38, -170, 38, -170, 30, -232, 0, -250, -30, -232),
                ellipse(0, -205, 16, 19, bone),
                circle(-6, -209, 4.5, web("#0b0b0b")),
                circle(6, -209, 4.5, web("#0b0b0b")),
                glow(0, -209, 22, web("#7dff9a", 0.6)),
                circle(-6, -209, 2, web("#b6ffc8")),
                circle(6, -209, 2, web("#b6ffc8")),
                line(-7, -193, 7, -193, 2, web("#6b6455")),
                // crown
                poly(web("#d4af37"), -20, -236, -20, -254, -12, -244, -5, -262, 0, -248,
                        5, -262, 12, -244, 20, -254, 20, -236));
        return g;
    }

    // ---------------- The Caverns ----------------

    private static Group caveSpider() {
        Color leg = web("#221a28");
        // Each leg: body point, knee point, foot point.
        double[][] legs = {
                {-20, -60, -70, -115, -108, 0}, {-15, -60, -55, -105, -80, 0},
                {-5, -60, -35, -100, -50, 0}, {0, -60, -15, -95, -20, 0},
                {10, -60, 30, -100, 30, 0}, {20, -60, 55, -105, 70, 0},
                {30, -60, 80, -110, 104, 0}, {38, -60, 100, -116, 134, 0}};
        Group g = new Group();
        for (double[] l : legs) {
            g.getChildren().addAll(
                    line(l[0], l[1], l[2], l[3], 6, leg),
                    line(l[2], l[3], l[4], l[5], 4, leg),
                    circle(l[2], l[3], 4, web("#3a2e40")));
        }
        g.getChildren().addAll(
                // big back body with a red hourglass mark
                ellipse(46, -72, 56, 42, web("#2c2233")),
                poly(web("#c0262b"), 36, -104, 56, -104, 46, -90),
                poly(web("#c0262b"), 46, -90, 36, -76, 56, -76),
                // head
                ellipse(-26, -58, 32, 26, web("#3a2e40")),
                // cluster of red eyes
                glow(-42, -66, 26, web("#ff2e2e", 0.5)),
                circle(-46, -68, 5, web("#ff3b3b")),
                circle(-35, -72, 4, web("#ff3b3b")),
                circle(-50, -58, 4, web("#ff3b3b")),
                circle(-40, -61, 3, web("#ff3b3b")),
                // fangs dripping venom
                poly(web("#d8e6c0"), -54, -44, -47, -44, -51, -28),
                poly(web("#d8e6c0"), -42, -44, -35, -44, -39, -30),
                circle(-51, -24, 3, web("#7dff4a")));
        return g;
    }

    private static Group stoneTroll() {
        Color stone = web("#6b706a");
        Color darkStone = web("#565a55");
        Group g = new Group();
        g.getChildren().addAll(
                // legs
                rect(-42, -82, 32, 80, darkStone), rect(10, -82, 32, 80, darkStone),
                ellipse(-28, -4, 24, 8, darkStone), ellipse(28, -4, 24, 8, darkStone),
                // long arms with huge fists
                line(-62, -175, -96, -92, 26, web("#62675f")),
                line(62, -175, 96, -92, 26, web("#62675f")),
                circle(-100, -72, 25, darkStone), circle(100, -72, 25, darkStone),
                // big rocky body with moss
                ellipse(0, -142, 76, 72, stone),
                ellipse(-30, -165, 20, 14, darkStone),
                ellipse(28, -122, 24, 16, darkStone),
                ellipse(10, -185, 16, 10, darkStone),
                ellipse(-40, -120, 18, 10, web("#4f6b3a", 0.8)),
                ellipse(35, -175, 14, 8, web("#4f6b3a", 0.8)),
                // small head with glowing eyes and tusks
                circle(-15, -218, 30, web("#71766f")),
                rect(-44, -232, 54, 10, web("#4d514b")),
                glow(-18, -218, 30, web("#ffd23f", 0.4)),
                circle(-28, -218, 5, web("#ffd23f")),
                circle(-8, -218, 5, web("#ffd23f")),
                poly(web("#f2ecd8"), -31, -202, -25, -202, -28, -186),
                poly(web("#f2ecd8"), -6, -202, 0, -202, -3, -186),
                line(-28, -200, -2, -200, 3, web("#3a3d38")));
        return g;
    }

    private static Group wyrm() {
        Color scale = web("#8a1f22");
        Group g = new Group();
        g.getChildren().addAll(
                // wings behind the body
                poly(web("#3b0d10"), 20, -200, 150, -300, 175, -180, 130, -195, 105, -140),
                line(20, -200, 150, -300, 4, web("#5a1a1c")),
                line(150, -300, 130, -195, 3, web("#5a1a1c")),
                poly(web("#2e0a0c"), 0, -190, -10, -290, -60, -250, -30, -220),
                // tail
                poly(scale, 90, -50, 175, -6, 90, -4));
        // The coiled body is a chain of overlapping circles that get smaller toward the neck.
        double[][] coils = {{100, -26}, {70, -30}, {40, -34}, {10, -40}, {-14, -56}, {-24, -80},
                {-14, -106}, {10, -126}, {28, -150}, {22, -174}, {2, -194}, {-22, -208}};
        for (int i = 0; i < coils.length; i++) {
            double radius = 34 - i * 1.2;
            Circle segment = circle(coils[i][0], coils[i][1], radius, scale);
            segment.setStroke(web("#5a1214"));
            segment.setStrokeWidth(2);
            g.getChildren().add(segment);
            g.getChildren().add(poly(web("#d39b55"), coils[i][0] - 8, coils[i][1] - radius + 4,
                    coils[i][0], coils[i][1] - radius - 10, coils[i][0] + 8, coils[i][1] - radius + 4));
        }
        g.getChildren().addAll(
                // fire coming out of the mouth
                glow(-108, -208, 48, web("#ff7a1a", 0.8)),
                // head, open jaw and horns
                poly(scale, -10, -242, -70, -234, -96, -216, -70, -206, -20, -198),
                poly(web("#6a1518"), -20, -204, -88, -200, -62, -186, -20, -190),
                poly(web("#e8d8b0"), -16, -240, 6, -278, -4, -236),
                poly(web("#e8d8b0"), -32, -238, -22, -270, -38, -236),
                circle(-48, -226, 5.5, web("#ffd23f")),
                line(-48, -230, -48, -222, 2, web("#1a0a0a")));
        return g;
    }

    // Used if a new enemy is added before it has its own drawing.
    private static Group unknownMonster() {
        Group g = new Group();
        g.getChildren().addAll(
                ellipse(0, -70, 60, 70, web("#5a3a6b")),
                circle(-18, -95, 8, web("#ffd23f")),
                circle(18, -95, 8, web("#ffd23f")));
        return g;
    }
}

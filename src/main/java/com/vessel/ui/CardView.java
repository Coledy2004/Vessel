package com.vessel.ui;

import com.vessel.cards.AttackCard;
import com.vessel.cards.BlockCard;
import com.vessel.cards.Card;
import com.vessel.cards.DecoratedCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;

import static com.vessel.ui.Art.circle;
import static com.vessel.ui.Art.glow;
import static com.vessel.ui.Art.line;
import static com.vessel.ui.Art.poly;
import static com.vessel.ui.Art.rect;
import static com.vessel.ui.Art.vertical;
import static com.vessel.ui.Art.web;

/**
 * Builds the picture of one card: a colored frame, a cost gem, the name,
 * a small drawing, the card type and its description.
 * Attack cards are red and block cards are blue. The drawing is picked by the card's name.
 */
class CardView {
    static final double WIDTH = 128;
    static final double HEIGHT = 184;
    private static final double ART_WIDTH = 106;
    private static final double ART_HEIGHT = 72;

    static StackPane create(Card card, boolean playable) {
        // A mutated card is a decorator wrapped around a normal card.
        // Unwrap it to find the original card, so we can still pick its color and picture.
        Card baseCard = card;
        boolean mutated = false;
        while (baseCard instanceof DecoratedCard decorator) {
            baseCard = decorator.getInnerCard();
            mutated = true;
        }

        boolean attack = baseCard instanceof AttackCard;
        boolean block = baseCard instanceof BlockCard;

        // Pick colors by card type.
        Color main = attack ? web("#8c2a2a") : block ? web("#2a4f8c") : web("#555555");
        Color dark = attack ? web("#3a0f0f") : block ? web("#0f213a") : web("#222222");

        // The card frame.
        Rectangle frame = new Rectangle(WIDTH, HEIGHT);
        frame.setArcWidth(18);
        frame.setArcHeight(18);
        frame.setFill(vertical(main, dark));
        frame.setStroke(playable ? web("#e0b44c") : web("#4a4a4a"));
        frame.setStrokeWidth(3);
        if (mutated) {
            // Mutated cards get a purple border and a purple glow.
            frame.setStroke(web("#b48cff"));
            frame.setEffect(new DropShadow(14, web("#9b5cff")));
        }

        // The picture window in the middle of the card.
        Rectangle artBackground = new Rectangle(ART_WIDTH, ART_HEIGHT);
        artBackground.setArcWidth(8);
        artBackground.setArcHeight(8);
        artBackground.setFill(vertical(web("#1d1c26"), web("#0a0a0f")));
        artBackground.setStroke(web("#000000"));
        Group icon = icon(baseCard.getName(), attack);
        icon.setLayoutX(ART_WIDTH / 2);
        icon.setLayoutY(ART_HEIGHT / 2);
        Pane art = new Pane(artBackground, icon);
        art.setPrefSize(ART_WIDTH, ART_HEIGHT);
        art.setMaxSize(ART_WIDTH, ART_HEIGHT);
        art.setClip(new Rectangle(ART_WIDTH, ART_HEIGHT));

        Label name = new Label(card.getName());
        name.getStyleClass().add("card-name");
        String typeText = attack ? "ATTACK" : block ? "SKILL" : "CARD";
        if (mutated) {
            typeText = "MUTATED " + typeText;
            name.setStyle("-fx-font-size: 12px;"); // "Mutated ..." names are longer
        }
        Label type = new Label(typeText);
        type.getStyleClass().add("card-type");
        Label description = new Label(card.getDescription());
        description.getStyleClass().add("card-desc");
        description.setWrapText(true);
        description.setTextAlignment(TextAlignment.CENTER);

        VBox content = new VBox(5, name, art, type, description);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(12, 8, 8, 8));

        // The energy cost, shown in a gem in the top-left corner.
        Circle gem = new Circle(15);
        gem.setFill(vertical(web("#ffd27a"), web("#c26a00")));
        gem.setStroke(web("#fff3c4"));
        gem.setStrokeWidth(2);
        Label cost = new Label(String.valueOf(card.getCost()));
        cost.getStyleClass().add("card-cost");
        StackPane costGem = new StackPane(gem, cost);
        costGem.setMaxSize(30, 30);
        StackPane.setAlignment(costGem, Pos.TOP_LEFT);
        costGem.setTranslateX(-8);
        costGem.setTranslateY(-8);

        StackPane view = new StackPane(frame, content, costGem);
        view.setPrefSize(WIDTH, HEIGHT);
        view.setMinSize(WIDTH, HEIGHT);
        view.setMaxSize(WIDTH, HEIGHT);

        if (playable) {
            // Lift the card up a little when the mouse is over it.
            view.setCursor(Cursor.HAND);
            view.setOnMouseEntered(e -> {
                view.setTranslateY(-14);
                view.setScaleX(1.06);
                view.setScaleY(1.06);
            });
            view.setOnMouseExited(e -> {
                view.setTranslateY(0);
                view.setScaleX(1);
                view.setScaleY(1);
            });
        } else {
            // Cards you can't afford are faded out.
            view.setOpacity(0.5);
        }
        return view;
    }

    // Picks the small drawing for a card. Each one is drawn around (0, 0), the middle of the window.
    private static Group icon(String cardName, boolean attack) {
        switch (cardName) {
            case "Strike":
                return sword();
            case "Guard":
                return shield(web("#7d8a99"), web("#c9d2dc"));
            case "Bone Rattle":
                return bones();
            case "Rusted Bulwark":
                return shield(web("#7a4a2a"), web("#b0703a"));
            case "Soul Drain":
                return soul();
            case "Venom Fang":
                return fang();
            case "Stone Hide":
                return stone();
            case "Wyrmfire":
                return fire();
            case "Mend":
                return heart();
            case "Surge":
                return lightning();
            default:
                return attack ? sword() : shield(web("#7d8a99"), web("#c9d2dc"));
        }
    }

    private static Group sword() {
        Group g = new Group(
                glow(0, 0, 40, web("#ffffff", 0.15)),
                poly(web("#dfe6ee"), -4, 16, 4, 16, 4, -26, 0, -34, -4, -26),
                line(0, 12, 0, -26, 1.5, web("#9aa6b2")),
                rect(-15, 14, 30, 6, web("#c9a227")),
                rect(-3, 20, 6, 11, web("#5b3b22")),
                circle(0, 33, 4, web("#c9a227")));
        g.setRotate(40);
        return g;
    }

    private static Group shield(Color fill, Color rim) {
        Polygon body = poly(fill, -24, -28, 24, -28, 24, 0, 0, 30, -24, 0);
        body.setStroke(rim);
        body.setStrokeWidth(4);
        return new Group(
                glow(0, 0, 40, web("#8fb6ff", 0.2)),
                body,
                circle(0, -4, 7, rim),
                circle(-16, -20, 2, rim), circle(16, -20, 2, rim));
    }

    private static Group bones() {
        Color bone = web("#e6dfc8");
        return new Group(
                line(-22, -18, 22, 18, 7, bone),
                line(22, -18, -22, 18, 7, bone),
                circle(-24, -22, 5, bone), circle(-19, -15, 5, bone),
                circle(24, 22, 5, bone), circle(19, 15, 5, bone),
                circle(24, -22, 5, bone), circle(19, -15, 5, bone),
                circle(-24, 22, 5, bone), circle(-19, 15, 5, bone));
    }

    private static Group soul() {
        return new Group(
                glow(0, 0, 44, web("#b48cff", 0.7)),
                circle(0, -2, 14, web("#e8dcff")),
                rect(-7, 7, 14, 8, web("#e8dcff")),
                circle(-5, -3, 3.5, web("#3a1a5a")),
                circle(5, -3, 3.5, web("#3a1a5a")),
                circle(-26, 14, 4, web("#b48cff")),
                circle(26, -16, 3, web("#b48cff")),
                circle(22, 18, 2.5, web("#b48cff")));
    }

    private static Group fang() {
        return new Group(
                glow(0, 6, 36, web("#7dff4a", 0.35)),
                poly(web("#f2ecd8"), -14, -28, 10, -28, 6, -6, -2, 22, -8, -4),
                circle(-1, 28, 4, web("#7dff4a")));
    }

    private static Group stone() {
        return new Group(
                glow(0, 0, 40, web("#c9c2a8", 0.18)),
                poly(web("#7b7f78"), -26, -10, -8, -28, 12, -22, 4, 2, -18, 8),
                poly(web("#646862"), 12, -22, 28, -6, 20, 18, 4, 2),
                poly(web("#8d918a"), -18, 8, 4, 2, 20, 18, -4, 28));
    }

    // A green heart for the Mend card.
    private static Group heart() {
        return new Group(
                glow(0, 0, 40, web("#5cff8a", 0.35)),
                circle(-10, -8, 13, web("#3fbf63")),
                circle(10, -8, 13, web("#3fbf63")),
                poly(web("#3fbf63"), -22, -2, 22, -2, 0, 26),
                rect(-3, -14, 6, 18, web("#eaffef")),
                rect(-9, -8, 18, 6, web("#eaffef")));
    }

    // A gold lightning bolt for the Surge card.
    private static Group lightning() {
        return new Group(
                glow(0, 0, 42, web("#ffd27a", 0.5)),
                poly(web("#ffd27a"), 6, -32, -16, 4, -2, 4, -8, 32, 16, -6, 2, -6, 10, -32));
    }

    private static Group fire() {
        return new Group(
                glow(0, 4, 44, web("#ff7a1a", 0.6)),
                poly(web("#e0401a"), -22, 26, -26, 0, -12, -16, -8, -2, 0, -32, 10, -8, 18, -18, 24, 4, 20, 26),
                poly(web("#ff9a3c"), -12, 26, -14, 8, -4, -6, 2, 6, 10, -4, 14, 12, 10, 26),
                poly(web("#ffe27a"), -4, 26, -4, 14, 2, 8, 6, 16, 4, 26));
    }
}

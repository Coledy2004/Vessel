package com.vessel.ui;

import com.vessel.cards.Card;
import com.vessel.cards.Deck;
import com.vessel.combat.CombatEncounter;
import com.vessel.dungeon.DungeonBuilder;
import com.vessel.dungeon.Room;
import com.vessel.model.Enemy;
import com.vessel.model.Hero;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The game window. It only reads game state and calls into {@link CombatEncounter},
 * so the rules stay out of the view.
 *
 * Layout, top to bottom:
 *   1. a top bar with the room name and progress
 *   2. the room itself: background art, the hero, the enemy, health bars and the enemy's intent
 *   3. a bottom panel with energy, the hand of cards, the End Turn button and the battle log
 *
 * Used AI to help create this file
 */
public class VesselApp extends Application {
    // Where the hero and enemy stand in the room (x position of their feet).
    private static final double HERO_X = 250;
    private static final double ENEMY_X = 800;

    private final Random random = new Random();

    private Hero hero;
    // Every room in the dungeon, in order (comes from the Composite map).
    private List<Room> rooms;
    private int roomIndex;
    private CombatEncounter combat;
    // Names of the enemies the hero has possessed this run. Only used to draw stolen body parts
    // on the hero, so it lives here in the UI and the game code never changes.
    private final List<String> possessedEnemies = new ArrayList<>();

    // ---- Top bar ----
    private final Label roomLabel = new Label();
    private final Label progressLabel = new Label();

    // ---- The room ----
    private final Pane background = new Pane();   // the room's art
    private final Pane actors = new Pane();       // hero, enemy, health bars, intent
    private final VBox overlay = new VBox(14);    // messages like "YOU DIED" and their buttons
    private final Label bannerLabel = new Label();
    private final HBox overlayButtons = new HBox(30);
    private final Label intentLabel = new Label();
    private final HealthBar heroBar = new HealthBar();
    private final HealthBar enemyBar = new HealthBar();
    private Node heroArt;
    private Node enemyArt;
    // Animations that loop forever. We stop them when we leave a room.
    private final List<Animation> idleAnimations = new ArrayList<>();
    // Health from the last refresh, so we can tell when someone just got hit.
    private int lastHeroHealth;
    private int lastEnemyHealth;

    // ---- Bottom panel ----
    private final Label energyLabel = new Label();
    private final Label drawLabel = new Label();
    private final Label discardLabel = new Label();
    private final HBox handBox = new HBox(10);
    private final VBox endTurnBox = new VBox();
    private final TextArea log = new TextArea();

    @Override
    public void start(Stage stage) {
        VBox root = new VBox(buildTopBar(), buildRoomArea(), buildBottomPanel());

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("vessel.css").toExternalForm());

        stage.setTitle("Vessel");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        newRun();
    }

    // ---------------- Building the window ----------------

    private HBox buildTopBar() {
        roomLabel.getStyleClass().add("room-title");
        progressLabel.getStyleClass().add("room-progress");
        // An empty region that grows, pushing the progress label to the right edge.
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(roomLabel, spacer, progressLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("top-bar");
        return topBar;
    }

    private StackPane buildRoomArea() {
        // Health bars sit on the floor under each character.
        heroBar.setLayoutX(HERO_X - HealthBar.BAR_WIDTH / 2);
        heroBar.setLayoutY(RoomScene.FLOOR_Y + 22);
        enemyBar.setLayoutX(ENEMY_X - HealthBar.BAR_WIDTH / 2);
        enemyBar.setLayoutY(RoomScene.FLOOR_Y + 22);

        // The intent bubble floats up and to the left of the enemy.
        intentLabel.getStyleClass().add("intent");
        intentLabel.setLayoutX(470);
        intentLabel.setLayoutY(40);

        bannerLabel.getStyleClass().add("banner");
        overlayButtons.setAlignment(Pos.CENTER);
        overlay.getChildren().addAll(bannerLabel, overlayButtons);
        overlay.setAlignment(Pos.CENTER);

        // Layers, back to front: room art, characters, messages.
        StackPane area = new StackPane(background, actors, overlay);
        area.setPrefSize(RoomScene.WIDTH, RoomScene.HEIGHT);
        area.setMinSize(RoomScene.WIDTH, RoomScene.HEIGHT);
        area.setMaxSize(RoomScene.WIDTH, RoomScene.HEIGHT);
        area.setClip(new Rectangle(RoomScene.WIDTH, RoomScene.HEIGHT));
        return area;
    }

    private HBox buildBottomPanel() {
        // Energy is shown in a gold orb, like the cost gem on the cards.
        Circle orb = new Circle(32);
        orb.setFill(Art.vertical(Color.web("#ffd27a"), Color.web("#c26a00")));
        orb.setStroke(Color.web("#fff3c4"));
        orb.setStrokeWidth(3);
        energyLabel.getStyleClass().add("energy-text");
        StackPane energyOrb = new StackPane(orb, energyLabel);
        Label energyCaption = new Label("Energy");
        drawLabel.getStyleClass().add("pile-label");
        discardLabel.getStyleClass().add("pile-label");

        VBox leftColumn = new VBox(6, energyOrb, energyCaption, drawLabel, discardLabel);
        leftColumn.setAlignment(Pos.CENTER);
        leftColumn.setPrefWidth(120);

        handBox.setAlignment(Pos.CENTER);
        HBox.setHgrow(handBox, Priority.ALWAYS);

        log.setEditable(false);
        log.setWrapText(true);
        log.setPrefSize(250, 150);
        endTurnBox.setAlignment(Pos.CENTER);
        endTurnBox.setMinHeight(42);
        VBox rightColumn = new VBox(8, endTurnBox, log);
        rightColumn.setPrefWidth(250);

        HBox bottom = new HBox(10, leftColumn, handBox, rightColumn);
        bottom.setPrefHeight(225);
        bottom.getStyleClass().add("bottom-panel");
        return bottom;
    }

    // ---------------- Game flow (same steps as before) ----------------

    private void newRun() {
        hero = new Hero("The Vessel", 60, Deck.starter(random));
        // Build the dungeon (regions full of rooms) and flatten it into one list of rooms.
        rooms = DungeonBuilder.buildDungeon().getRooms();
        roomIndex = 0;
        possessedEnemies.clear(); // a new run starts with a plain body
        log.clear();
        write("You wake in the dark. Somewhere above is the way out.");
        startFight();
    }

    private void startFight() {
        if (roomIndex >= rooms.size()) {
            combat = null;
            write("You climb into the light. You escaped!");
            showSurface();
            showEndScreen("ESCAPED");
            return;
        }
        Room room = rooms.get(roomIndex);
        Enemy enemy = room.getEnemy();
        combat = new CombatEncounter(hero, enemy);
        combat.start();
        write("--- You enter " + room.getName() + ". A " + enemy.getName() + " appears! ---");
        showRoom(room, enemy);
        refresh();
    }

    // Draws the room background and puts the hero and enemy in it.
    private void showRoom(Room room, Enemy enemy) {
        stopIdleAnimations();
        background.getChildren().setAll(RoomScene.create(room.getName()));

        heroArt = CharacterArt.hero(possessedEnemies);
        enemyArt = CharacterArt.enemy(enemy.getName());
        standOnFloor(heroArt, HERO_X);
        standOnFloor(enemyArt, ENEMY_X);
        actors.getChildren().setAll(shadow(HERO_X), shadow(ENEMY_X),
                heroArt, enemyArt, heroBar, enemyBar, intentLabel);

        // Gentle up-and-down "breathing" so the characters feel alive.
        bob(heroArt, 4, 2.0);
        bob(enemyArt, 6, 1.6);

        lastHeroHealth = hero.getHealth();
        lastEnemyHealth = enemy.getHealth();
    }

    // After the last room, show the surface with only the hero standing in it.
    private void showSurface() {
        stopIdleAnimations();
        background.getChildren().setAll(RoomScene.create("The Surface"));
        heroArt = CharacterArt.hero(possessedEnemies);
        standOnFloor(heroArt, HERO_X);
        actors.getChildren().setAll(shadow(HERO_X), heroArt);
        roomLabel.setText("The Surface");
        progressLabel.setText("");
    }

    // Updates everything on screen from the current game state.
    private void refresh() {
        Deck deck = hero.getDeck();
        Enemy enemy = combat.getEnemy();

        roomLabel.setText(rooms.get(roomIndex).getName());
        progressLabel.setText("Room " + (roomIndex + 1) + " of " + rooms.size());
        heroBar.update(hero);
        enemyBar.update(enemy);
        energyLabel.setText(combat.getEnergy() + "/" + Hero.ENERGY_PER_TURN);
        drawLabel.setText("Draw pile: " + deck.getDrawPileSize());
        discardLabel.setText("Discard: " + deck.getDiscardPileSize());

        // Shake whoever just lost health.
        if (enemy.getHealth() < lastEnemyHealth) {
            shake(enemyArt);
        }
        if (hero.getHealth() < lastHeroHealth) {
            shake(heroArt);
        }
        lastEnemyHealth = enemy.getHealth();
        lastHeroHealth = hero.getHealth();

        // Clear the parts that change every turn.
        handBox.getChildren().clear();
        endTurnBox.getChildren().clear();
        overlayButtons.getChildren().clear();
        bannerLabel.setText("");
        overlay.setStyle("");

        switch (combat.getOutcome()) {
            case IN_PROGRESS -> {
                intentLabel.setVisible(true);
                intentLabel.setText("Intent: " + enemy.getIntent());
                for (Card card : deck.getHand()) {
                    handBox.getChildren().add(cardView(card));
                }
                endTurnBox.getChildren().add(button("End Turn", () -> write(combat.endTurn())));
            }
            case VICTORY -> {
                intentLabel.setVisible(false);
                showAsDefeated(enemyArt);
                bannerLabel.setText("The " + enemy.getName() + " falls.");
                bannerLabel.setStyle("-fx-font-size: 30px;");

                // Show the card you would gain above the Possess button.
                Label caption = new Label("Possess the body to gain this card and its "
                        + CharacterArt.stolenPartName(enemy.getName()) + ".\nOne of your cards will also mutate.");
                caption.getStyleClass().add("overlay-caption");
                caption.setStyle("-fx-text-alignment: center;");
                VBox possessChoice = new VBox(8, caption,
                        CardView.create(enemy.getPossessionCard(), true),
                        button("Possess", this::possessAndContinue));
                possessChoice.setAlignment(Pos.BOTTOM_CENTER);
                overlayButtons.getChildren().addAll(possessChoice, button("Leave the body", this::nextFight));
                overlayButtons.setAlignment(Pos.BOTTOM_CENTER);
            }
            case DEFEAT -> {
                intentLabel.setVisible(false);
                showAsDefeated(heroArt);
                showEndScreen("YOU DIED");
            }
        }
    }

    // A card picture that plays the card when clicked (only if it can be played).
    private Node cardView(Card card) {
        boolean playable = combat.canPlay(card);
        Node view = CardView.create(card, playable);
        if (playable) {
            view.setOnMouseClicked(e -> {
                write(combat.playCard(card));
                refresh();
            });
        }
        return view;
    }

    private Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(e -> {
            action.run();
            if (combat != null) {
                refresh();
            }
        });
        return button;
    }

    private void possessAndContinue() {
        write(combat.possess());
        // Remember this enemy so the hero is drawn wearing a piece of it from now on.
        String enemyName = combat.getEnemy().getName();
        possessedEnemies.add(enemyName);
        write("You take the " + enemyName + "'s " + CharacterArt.stolenPartName(enemyName) + ".");
        nextFight();
    }

    private void nextFight() {
        roomIndex++;
        startFight();
    }

    private void showEndScreen(String title) {
        bannerLabel.setText(title);
        bannerLabel.setStyle("-fx-font-size: 52px;");
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");
        intentLabel.setVisible(false);
        handBox.getChildren().clear();
        endTurnBox.getChildren().clear();
        overlayButtons.setAlignment(Pos.CENTER);
        overlayButtons.getChildren().setAll(button("New Run", this::newRun));
    }

    private void write(String line) {
        log.appendText(line + "\n");
    }

    // ---------------- Small visual helpers ----------------

    // Moves a drawing so its feet (its 0, 0 point) are on the floor at the given x.
    private void standOnFloor(Node art, double x) {
        art.setLayoutX(x);
        art.setLayoutY(RoomScene.FLOOR_Y + 10);
    }

    private Node shadow(double x) {
        return Art.ellipse(x, RoomScene.FLOOR_Y + 10, 75, 12, Color.color(0, 0, 0, 0.45));
    }

    // Grey and fade a character out when they lose.
    private void showAsDefeated(Node art) {
        ColorAdjust grey = new ColorAdjust();
        grey.setSaturation(-1);
        grey.setBrightness(-0.4);
        art.setEffect(grey);
        art.setOpacity(0.6);
    }

    // Slowly moves a node up and down forever.
    private void bob(Node node, double height, double seconds) {
        Timeline bob = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(node.translateYProperty(), 0)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(node.translateYProperty(), -height, Interpolator.EASE_BOTH)));
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        bob.play();
        idleAnimations.add(bob);
    }

    // A quick side-to-side shake to show a hit.
    private void shake(Node node) {
        Timeline shake = new Timeline(
                new KeyFrame(Duration.millis(0), new KeyValue(node.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(50), new KeyValue(node.translateXProperty(), -10)),
                new KeyFrame(Duration.millis(100), new KeyValue(node.translateXProperty(), 10)),
                new KeyFrame(Duration.millis(150), new KeyValue(node.translateXProperty(), -6)),
                new KeyFrame(Duration.millis(200), new KeyValue(node.translateXProperty(), 0)));
        shake.play();
    }

    private void stopIdleAnimations() {
        for (Animation animation : idleAnimations) {
            animation.stop();
        }
        idleAnimations.clear();
    }
}

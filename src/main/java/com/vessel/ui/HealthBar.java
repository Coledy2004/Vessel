package com.vessel.ui;

import com.vessel.model.Entity;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import static com.vessel.ui.Art.vertical;
import static com.vessel.ui.Art.web;

/**
 * A name plate with a red health bar and a blue block badge, shown under a character.
 * It only reads the hero's or enemy's health and block.
 */
class HealthBar extends VBox {
    static final double BAR_WIDTH = 200;

    private final Label nameLabel = new Label();
    private final Label hpLabel = new Label();
    private final Label blockLabel = new Label();
    private final Rectangle fill = new Rectangle(BAR_WIDTH, 16);

    HealthBar() {
        super(3);
        setAlignment(Pos.CENTER);
        setPrefWidth(BAR_WIDTH);

        nameLabel.getStyleClass().add("name-plate");
        hpLabel.getStyleClass().add("hp-text");
        blockLabel.getStyleClass().add("block-badge");

        // The bar is a dark background with a red rectangle on top that shrinks as health drops.
        Rectangle background = new Rectangle(BAR_WIDTH, 16);
        background.setArcWidth(8);
        background.setArcHeight(8);
        background.setFill(web("#1a0d0d"));
        background.setStroke(web("#000000"));
        fill.setArcWidth(8);
        fill.setArcHeight(8);
        fill.setFill(vertical(web("#e2504a"), web("#8a1a16")));

        StackPane bar = new StackPane(background, fill, hpLabel);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);

        HBox barRow = new HBox(6, bar, blockLabel);
        barRow.setAlignment(Pos.CENTER);
        getChildren().addAll(nameLabel, barRow);
    }

    // Reads the character's current numbers and redraws the bar.
    void update(Entity entity) {
        nameLabel.setText(entity.getName());
        double percent = (double) entity.getHealth() / entity.getMaxHealth();
        fill.setWidth(BAR_WIDTH * percent);
        hpLabel.setText(entity.getHealth() + " / " + entity.getMaxHealth());
        // Only show the block badge when the character actually has block.
        blockLabel.setText("Block " + entity.getBlock());
        blockLabel.setVisible(entity.getBlock() > 0);
        blockLabel.setManaged(entity.getBlock() > 0);
    }
}

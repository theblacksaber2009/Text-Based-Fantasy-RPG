package ui;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import model.Player;

/**
 * A status bar showing the player's health, gold, and location.
 *
 * <p>The labels are bound to the player's observable properties so they update
 * automatically whenever the model changes.</p>
 */
public final class StatusBar {

    private final HBox bar = new HBox(24);

    /**
     * Creates the status bar for the given player.
     *
     * @param player the player whose stats are displayed
     */
    public StatusBar(Player player) {
        Label health = statLabel("Health");
        health.textProperty().bind(Bindings.concat(
                "Health: ", player.healthProperty().asString(),
                " / ", player.maxHealthProperty().asString()));

        Label gold = statLabel("Gold");
        gold.textProperty().bind(Bindings.concat("Gold: ", player.goldProperty().asString()));

        Label location = statLabel("Location");
        location.textProperty().bind(Bindings.concat("Location: ", player.locationProperty()));

        bar.getChildren().addAll(health, gold, location);
        bar.setPadding(new Insets(8));
        bar.setStyle("-fx-background-color: #2d2d2d;");
    }

    private static Label statLabel(String caption) {
        Label label = new Label(caption + ": ");
        label.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        return label;
    }

    /**
     * Returns the status bar node.
     *
     * @return the status bar
     */
    public HBox getNode() {
        return bar;
    }
}

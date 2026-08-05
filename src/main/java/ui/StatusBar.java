package ui;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringExpression;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import model.Player;

/**
 * A character panel showing the player's health, gold, and location.
 *
 * <p>The labels are bound to the player's observable properties so they update
 * automatically whenever the model changes. All appearance is defined in
 * {@code /ui/style.css}; no inline styling.</p>
 */
public final class StatusBar {

    private final VBox panel = new VBox();

    /**
     * Creates the character panel for the given player.
     *
     * @param player the player whose stats are displayed
     */
    public StatusBar(Player player) {
        panel.getStyleClass().add("character-panel");

        StringExpression healthValue = Bindings.concat(
                player.healthProperty().asString(),
                " / ", player.maxHealthProperty().asString());

        StringExpression goldValue = Bindings.concat(player.goldProperty().asString());

        StringExpression locationValue = player.locationProperty();

        panel.getChildren().addAll(
                statRow("\u2764\uFE0F", "Health", healthValue),
                statRow("\uD83E\uDE99", "Gold", goldValue),
                statRow("\uD83D\uDDFA", "Location", locationValue));
    }

    private static HBox statRow(String icon, String caption, StringExpression value) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("stat-icon");

        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-caption");

        Label valueLabel = new Label();
        valueLabel.getStyleClass().add("stat-value");
        valueLabel.textProperty().bind(value);

        HBox row = new HBox(iconLabel, captionLabel, valueLabel);
        row.getStyleClass().add("stat-row");
        return row;
    }

    /**
     * Returns the character panel node.
     *
     * @return the character panel
     */
    public VBox getNode() {
        return panel;
    }
}

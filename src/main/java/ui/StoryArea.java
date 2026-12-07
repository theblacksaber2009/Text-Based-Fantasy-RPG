package ui;

import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

/**
 * The large, scrollable story area that displays the game's narrative.
 *
 * <p>This is a "View" component: it only renders {@code String} content and
 * exposes an {@link #appendLine(String)} method for the controller to call.</p>
 *
 * <p>All appearance is defined in {@code /ui/style.css}; no inline styling.</p>
 */
public final class StoryArea {

    private final TextArea textArea = new TextArea();

    /**
     * Creates the story area inside a scroll pane.
     */
    public StoryArea() {
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPromptText("The story will unfold here...");
        textArea.getStyleClass().add("story-area");
    }

    /**
     * Appends a single line of narrative and scrolls to the bottom.
     *
     * @param line the line to append
     */
    public void appendLine(String line) {
        textArea.appendText(line + System.lineSeparator() + System.lineSeparator());
        textArea.positionCaret(textArea.getLength());
    }

    /**
     * Clears all rendered story text.
     */
    public void clear() {
        textArea.clear();
    }

    /**
     * Returns the story area wrapped in a scroll pane.
     *
     * @return the scroll pane containing the story area
     */
    public ScrollPane asScrollPane() {
        ScrollPane scrollPane = new ScrollPane(textArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.getStyleClass().add("story-scroll");
        return scrollPane;
    }
}

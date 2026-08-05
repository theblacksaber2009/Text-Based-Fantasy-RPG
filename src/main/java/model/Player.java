package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Represents the player character and everything they carry.
 *
 * <p>The class uses JavaFX observable properties so the UI can
 * automatically reflect changes to health, gold, and location.</p>
 */
public final class Player {

    private final String name;

    private final IntegerProperty health = new SimpleIntegerProperty();
    private final IntegerProperty maxHealth = new SimpleIntegerProperty();
    private final IntegerProperty gold = new SimpleIntegerProperty();
    private final StringProperty location = new SimpleStringProperty();

    private final ObservableList<String> inventory = FXCollections.observableArrayList();
    private final ObservableList<String> quests = FXCollections.observableArrayList();

    /**
     * Creates a player with the given name, default starting stats, and a
     * small starter inventory and quest.
     *
     * @param name the player's name
     */
    public Player(String name) {
        this.name = name;
        this.maxHealth.set(100);
        this.health.set(100);
        this.gold.set(50);
        this.location.set("The Village Square");
        this.inventory.addAll("Rusty Sword", "Leather Satchel", "Torch");
        this.quests.add("Find the lost shrine");
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health.get();
    }

    public IntegerProperty healthProperty() {
        return health;
    }

    public void setHealth(int health) {
        this.health.set(health);
    }

    public int getMaxHealth() {
        return maxHealth.get();
    }

    public IntegerProperty maxHealthProperty() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth.set(maxHealth);
    }

    public int getGold() {
        return gold.get();
    }

    public IntegerProperty goldProperty() {
        return gold;
    }

    public void setGold(int gold) {
        this.gold.set(gold);
    }

    public String getLocation() {
        return location.get();
    }

    public StringProperty locationProperty() {
        return location;
    }

    public void setLocation(String location) {
        this.location.set(location);
    }

    public ObservableList<String> getInventory() {
        return inventory;
    }

    public ObservableList<String> getQuests() {
        return quests;
    }
}

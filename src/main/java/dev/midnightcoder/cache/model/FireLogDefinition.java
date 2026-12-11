package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * A log that can be lit with a firemaking tool or added to a burning fire.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class FireLogDefinition implements Serializable {
    private final int id;

    private int itemId = -1;
    private int levelRequired = 1;
    private int experience;
    /** How long a fire lit from this log burns, and how much one log adds to a fire, in game ticks. */
    private int burnTicks = 100;
    /** The object placed when this log is lit. */
    private int fireObjectId = -1;

    public FireLogDefinition(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getLevelRequired() {
        return levelRequired;
    }

    public void setLevelRequired(int levelRequired) {
        this.levelRequired = levelRequired;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public int getBurnTicks() {
        return burnTicks;
    }

    public void setBurnTicks(int burnTicks) {
        this.burnTicks = burnTicks;
    }

    public int getFireObjectId() {
        return fireObjectId;
    }

    public void setFireObjectId(int fireObjectId) {
        this.fireObjectId = fireObjectId;
    }
}

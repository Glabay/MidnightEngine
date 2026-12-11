package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class AmmunitionDefinition implements Serializable {
    private final int id;

    private int itemId = -1;
    private int rangedStrength;
    private int projectileTextureId = -1;

    public AmmunitionDefinition(int id) {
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

    public int getRangedStrength() {
        return rangedStrength;
    }

    public void setRangedStrength(int rangedStrength) {
        this.rangedStrength = rangedStrength;
    }

    public int getProjectileTextureId() {
        return projectileTextureId;
    }

    public void setProjectileTextureId(int projectileTextureId) {
        this.projectileTextureId = projectileTextureId;
    }
}

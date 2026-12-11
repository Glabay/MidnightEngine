package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class WeaponDefinition implements Serializable {
    private final int id;

    private int itemId = -1;
    /** MELEE, RANGED or MAGIC. */
    private String combatType = "MELEE";
    /** Attack range in tiles. */
    private int attackRange = 1;
    private boolean requiresAmmo;

    public WeaponDefinition(int id) {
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

    public String getCombatType() {
        return combatType;
    }

    public void setCombatType(String combatType) {
        this.combatType = combatType;
    }

    public int getAttackRange() {
        return attackRange;
    }

    public void setAttackRange(int attackRange) {
        this.attackRange = attackRange;
    }

    public boolean isRequiresAmmo() {
        return requiresAmmo;
    }

    public void setRequiresAmmo(boolean requiresAmmo) {
        this.requiresAmmo = requiresAmmo;
    }
}

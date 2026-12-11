package dev.midnightcoder.cache.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class SpellDefinition implements Serializable {
    private static final Pattern RUNE_COSTS_FORMAT = Pattern.compile("^(\\d+:[1-9]\\d*)(,\\d+:[1-9]\\d*)*$");

    public record RuneCost(int itemId, int amount) implements Serializable {
    }

    private final int id;

    private String name = "New spell";
    private int levelRequired = 1;
    private int experience;
    private int maxHit = 1;
    /** Attack range in tiles. */
    private int attackRange = 5;
    private int projectileTextureId = -1;
    /** Stored as {@code itemId:amount,itemId:amount} so it stays a single editable column. */
    private String runeCosts = "";

    public SpellDefinition(int id) {
        this.id = id;
    }

    public static boolean isValidRuneCosts(String runeCosts) {
        return runeCosts != null && (runeCosts.isBlank() || RUNE_COSTS_FORMAT.matcher(runeCosts.strip()).matches());
    }

    public List<RuneCost> parseRuneCosts() {
        if (!isValidRuneCosts(runeCosts)) {
            throw new IllegalStateException("Spell %d has malformed rune costs: '%s'".formatted(id, runeCosts));
        }
        var costs = new ArrayList<RuneCost>();
        if (runeCosts.isBlank()) {
            return costs;
        }
        for (var entry : runeCosts.strip().split(",")) {
            var parts = entry.split(":");
            costs.add(new RuneCost(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
        }
        return List.copyOf(costs);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public int getMaxHit() {
        return maxHit;
    }

    public void setMaxHit(int maxHit) {
        this.maxHit = maxHit;
    }

    public int getAttackRange() {
        return attackRange;
    }

    public void setAttackRange(int attackRange) {
        this.attackRange = attackRange;
    }

    public int getProjectileTextureId() {
        return projectileTextureId;
    }

    public void setProjectileTextureId(int projectileTextureId) {
        this.projectileTextureId = projectileTextureId;
    }

    public String getRuneCosts() {
        return runeCosts;
    }

    public void setRuneCosts(String runeCosts) {
        this.runeCosts = runeCosts == null ? "" : runeCosts;
    }
}

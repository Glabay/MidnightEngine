package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class SkillRecipeDefinition implements Serializable {
    private final int id;

    private String skill = "COOKING";
    /** Object the recipe must be made at (fire, furnace, anvil); -1 means anywhere. */
    private int stationObjectId = -1;
    private int inputItemId = -1;
    /** Optional second ingredient consumed alongside the input; -1 when unused. */
    private int secondaryItemId = -1;
    private int outputItemId = -1;
    /** Produced on a failed attempt (e.g. burnt food); -1 means the recipe cannot fail. */
    private int failItemId = -1;
    private int levelRequired = 1;
    private int experience;
    /** Level at which the recipe stops failing. */
    private int noFailLevel = 1;
    private int inputAmount = 1;
    private int secondaryAmount = 1;
    /** How many of the output one attempt makes, e.g. 15 arrow shafts from one log. */
    private int outputAmount = 1;
    /** Needed in the backpack but not used up (hammer, knife, needle); -1 when unused. */
    private int toolItemId = -1;

    public SkillRecipeDefinition(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public int getStationObjectId() {
        return stationObjectId;
    }

    public void setStationObjectId(int stationObjectId) {
        this.stationObjectId = stationObjectId;
    }

    public int getInputItemId() {
        return inputItemId;
    }

    public void setInputItemId(int inputItemId) {
        this.inputItemId = inputItemId;
    }

    public int getSecondaryItemId() {
        return secondaryItemId;
    }

    public void setSecondaryItemId(int secondaryItemId) {
        this.secondaryItemId = secondaryItemId;
    }

    public int getOutputItemId() {
        return outputItemId;
    }

    public void setOutputItemId(int outputItemId) {
        this.outputItemId = outputItemId;
    }

    public int getFailItemId() {
        return failItemId;
    }

    public void setFailItemId(int failItemId) {
        this.failItemId = failItemId;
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

    public int getNoFailLevel() {
        return noFailLevel;
    }

    public void setNoFailLevel(int noFailLevel) {
        this.noFailLevel = noFailLevel;
    }

    public int getInputAmount() {
        return inputAmount;
    }

    public void setInputAmount(int inputAmount) {
        this.inputAmount = inputAmount;
    }

    public int getSecondaryAmount() {
        return secondaryAmount;
    }

    public void setSecondaryAmount(int secondaryAmount) {
        this.secondaryAmount = secondaryAmount;
    }

    public int getOutputAmount() {
        return outputAmount;
    }

    public void setOutputAmount(int outputAmount) {
        this.outputAmount = outputAmount;
    }

    public int getToolItemId() {
        return toolItemId;
    }

    public void setToolItemId(int toolItemId) {
        this.toolItemId = toolItemId;
    }
}

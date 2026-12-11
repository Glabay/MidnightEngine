package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * One region of the world: a ground map and an object map of the same size. Connected regions sit on a
 * grid, and walking off one's edge leads into the neighbour on that side.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class RegionDefinition implements Serializable {
    private final int id;

    private String name = "New region";
    /** The cached map holding the ground layer. */
    private String landscapeMapId = "";
    /** The cached map holding the object layer. */
    private String objectMapId = "";
    private int gridX;
    private int gridY;
    /** False for a region reached some other way, such as by boat, whose edges lead nowhere. */
    private boolean connected = true;
    /** Where a player arrives when brought here other than by walking, in tiles. */
    private int spawnX;
    private int spawnY;

    public RegionDefinition(int id) {
        this.id = id;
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

    public String getLandscapeMapId() {
        return landscapeMapId;
    }

    public void setLandscapeMapId(String landscapeMapId) {
        this.landscapeMapId = landscapeMapId == null ? "" : landscapeMapId;
    }

    public String getObjectMapId() {
        return objectMapId;
    }

    public void setObjectMapId(String objectMapId) {
        this.objectMapId = objectMapId == null ? "" : objectMapId;
    }

    public int getGridX() {
        return gridX;
    }

    public void setGridX(int gridX) {
        this.gridX = gridX;
    }

    public int getGridY() {
        return gridY;
    }

    public void setGridY(int gridY) {
        this.gridY = gridY;
    }

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public int getSpawnX() {
        return spawnX;
    }

    public void setSpawnX(int spawnX) {
        this.spawnX = spawnX;
    }

    public int getSpawnY() {
        return spawnY;
    }

    public void setSpawnY(int spawnY) {
        this.spawnY = spawnY;
    }
}

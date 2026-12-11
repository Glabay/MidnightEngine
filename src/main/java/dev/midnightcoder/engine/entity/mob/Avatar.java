package dev.midnightcoder.engine.entity.mob;

import dev.midnightcoder.engine.util.Vec2i;
import dev.midnightcoder.engine.world.GameMap;

import java.awt.image.BufferedImage;

/**
 * @author Glabay | Glabay-Studios
 * @project MidnightRPG
 * @social Discord: Glabay
 * @since 2026-05-07
 */
public abstract class Avatar extends Mob {
    public Avatar(Vec2i position, int width, int height, GameMap currentMap) {
        super(position.getX(), position.getY(), width, height, currentMap);
    }

    public void setAvatarTexture(BufferedImage texture) {
        this.texture.setImage(texture);
    }
}

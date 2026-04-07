package world;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.mygdx.game.TheEmotionalPlague;

public class ShadowElias extends Sprite {
    private float timer;
    private boolean isActive = false;

    public ShadowElias() {
    }

    public void spawn(Vector2 position, TextureRegion currentFrame, boolean isFacingRight) {
        this.setPosition(position.x, position.y);

        this.setRegion(currentFrame);
        this.setSize(currentFrame.getRegionWidth() / TheEmotionalPlague.PPM, currentFrame.getRegionHeight() / TheEmotionalPlague.PPM);

        this.setFlip(!isFacingRight, false);

        // --- THE 70% DETAILED SHADOW ---
        // 0.3F RGB makes him very dark, but keeps his drawn details visible!
        // 0.7F Alpha sets the exact 70% opacity you wanted.
        this.setColor(0.3F, 0.3F, 0.3F, 0.7F);

        this.isActive = true;
        this.timer = 0.4F; // Fades out in 0.2 seconds
    }

    public void update(float dt) {
        if (this.isActive) {
            this.timer -= dt;

            // Fades smoothly starting from your 70% maximum opacity
            this.setAlpha((this.timer / 0.4F) * 0.7F);

            if (this.timer <= 0.0F) {
                this.isActive = false;
            }
        }
    }

    public boolean isActive() {
        return this.isActive;
    }
}

package tools;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.game.TheEmotionalPlague;

public class ScreenFader {
    private Texture blackTexture;
    private float alpha;
    private float fadeSpeed;

    public boolean isFadingOut; // true = going to black, false = revealing screen
    public boolean isFinished;

    public ScreenFader(boolean startBlack, float speed) {
        // Generates a 1x1 black pixel purely through code
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        blackTexture = new Texture(pixmap);
        pixmap.dispose();

        this.fadeSpeed = speed;
        this.isFinished = false;

        if (startBlack) {
            alpha = 1f;          // Start fully black
            isFadingOut = false; // We want to fade IN (reveal the game)
        } else {
            alpha = 0f;          // Start fully clear
            isFadingOut = true;  // We want to fade OUT (go to black)
        }
    }

    public void update(float dt) {
        if (isFinished) return;

        if (isFadingOut) {
            alpha += fadeSpeed * dt;
            if (alpha >= 1f) {
                alpha = 1f;
                isFinished = true;
            }
        } else {
            alpha -= fadeSpeed * dt;
            if (alpha <= 0f) {
                alpha = 0f;
                isFinished = true;
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (alpha > 0) {
            Color c = batch.getColor();
            // Apply the transparency
            batch.setColor(c.r, c.g, c.b, alpha);
            // Stretch the 1x1 black pixel over the entire virtual screen
            batch.draw(blackTexture, 0, 0, TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT);
            batch.setColor(c); // Reset color so we don't accidentally turn everything else black
        }
    }

    // Call this when Elias touches the item to trigger the transition
    public void fadeToBlack() {
        isFadingOut = true;
        isFinished = false;
    }

    public void dispose() {
        blackTexture.dispose();
    }
}

package com.mygdx.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import screens.MainMenuScreen; // Ensure this matches your folder structure

public class TheEmotionalPlague extends Game {

    // --- GAME CONSTANTS ---
    // Virtual resolution (16:9). Keeps pixel art scaling perfectly.
    public static final int V_WIDTH = 320;
    public static final int V_HEIGHT = 180;

    // Pixels Per Meter for Box2D physics scaling
    public static final float PPM = 100f;

    // --- SHARED RESOURCES ---
    // We only create one SpriteBatch to prevent memory leaks.
    public SpriteBatch batch;

    @Override
    public void create() {
        batch = new SpriteBatch();

        // Starts the game by handing control to the Main Menu
        this.setScreen(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        // Tells LibGDX to render the currently active screen
        super.render();
    }

    @Override
    public void dispose() {
        // Clean up memory when the game closes
        batch.dispose();
        if (screen != null) {
            screen.dispose();
        }
    }
}

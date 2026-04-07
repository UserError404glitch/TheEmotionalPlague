package ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.game.TheEmotionalPlague;

public class HUD {

    // The Stage acts as a blank canvas for UI elements
    public Stage stage;
    private Viewport viewport;

    // UI Elements
    private Label mapNameLabel;
    private Label abilityLabel;

    public HUD(SpriteBatch batch, int currentLevel) {
        // Create a new camera specifically for the UI so it doesn't move with Elias
        viewport = new FitViewport(TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT, new OrthographicCamera());
        stage = new Stage(viewport, batch);

        // A Table aligns items perfectly on the screen without needing exact X/Y coordinates
        Table table = new Table();
        table.top(); // Push the table to the top of the screen
        table.setFillParent(true); // Make the table the size of the stage

        // Set up the default LibGDX font in White
        BitmapFont font = new BitmapFont();
        // Scale the font down slightly so it fits our pixel-art screen
        font.getData().setScale(0.5f);
        Label.LabelStyle fontStyle = new Label.LabelStyle(font, Color.WHITE);

        // Determine what text to show based on the level
        String mapTitle = "Unknown Region";
        String unlockedAbilities = "Jump";

        if (currentLevel == 1) {
            mapTitle = "Map 1: The Gray Numbness";
        } else if (currentLevel == 2) {
            mapTitle = "Map 2: The Red Rage";
            unlockedAbilities = "Jump | Wall Climb";
        } else if (currentLevel == 3) {
            mapTitle = "Map 3: The Blue Drowning";
            unlockedAbilities = "Jump | Wall Climb | Air Dash";
        } else if (currentLevel == 4) {
            mapTitle = "Map 4: The Golden Rot";
            unlockedAbilities = "Jump | Climb | Dash | Double Jump";
        }

        // Create the Labels
        mapNameLabel = new Label(mapTitle, fontStyle);
        abilityLabel = new Label("Abilities: " + unlockedAbilities, fontStyle);

        // Add the labels to the table
        table.add(mapNameLabel).expandX().padTop(5).left().padLeft(5);
        table.add(abilityLabel).expandX().padTop(5).right().padRight(5);

        // Add the table to the stage
        stage.addActor(table);
    }

    // Clean up memory
    public void dispose() {
        stage.dispose();
    }
}

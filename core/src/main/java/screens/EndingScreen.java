package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.game.TheEmotionalPlague;
import ui.TypewriterLabel;

public class EndingScreen implements Screen {

    private TheEmotionalPlague game;
    private Stage stage;
    private Viewport viewport;

    private Texture endingImage;
    private TypewriterLabel dialogueLabel;
    private Label continueLabel;

    public EndingScreen(TheEmotionalPlague game) {
        this.game = game;

        viewport = new FitViewport(TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT, new OrthographicCamera());
        stage = new Stage(viewport, game.batch);

        // IMPORTANT: Create an image called "bg_ending.png" in your assets folder for this!
        try {
            endingImage = new Texture("bg_ending.png");
        } catch (Exception e) {
            System.out.println("Waiting for bg_ending.png to be added to assets.");
        }

        Table table = new Table();
        table.setFillParent(true);
        table.center();

        BitmapFont font = new BitmapFont();
        font.getData().setScale(0.6f);
        Label.LabelStyle style = new Label.LabelStyle(font, Color.WHITE);

        String finalQuote = "For the first time in ten years, the gears stopped grinding.\n\nI am breathing again.";

        dialogueLabel = new TypewriterLabel(finalQuote, style);
        dialogueLabel.setAlignment(Align.center);

        BitmapFont smallFont = new BitmapFont();
        smallFont.getData().setScale(0.4f);
        Label.LabelStyle smallStyle = new Label.LabelStyle(smallFont, Color.GOLD);
        continueLabel = new Label("Click to return to Main Menu", smallStyle);
        continueLabel.addAction(Actions.forever(Actions.sequence(Actions.fadeOut(1f), Actions.fadeIn(1f))));

        table.add(dialogueLabel).width(TheEmotionalPlague.V_WIDTH - 40).padBottom(30).row();
        table.add(continueLabel).align(Align.center);
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.justTouched()) {
            if (dialogueLabel.isFinished()) {
                // --- NEW: WIPE THE SAVE FILE ---
                // This creates a brand new, empty save file starting at Map 1
                tools.SaveManager.SaveData resetData = new tools.SaveManager.SaveData();
                tools.SaveManager.saveGame(resetData);

                // Return to the title screen.
                game.setScreen(new MainMenuScreen(game));
                dispose();
            } else {
                dialogueLabel.skipTyping();
            }
        }

        // ... (the rest of your render code stays exactly the same)

        stage.act(delta);
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (endingImage != null) {
            game.batch.setProjectionMatrix(stage.getCamera().combined);
            game.batch.begin();
            game.batch.setColor(0.5f, 0.5f, 0.5f, 1f);
            game.batch.draw(endingImage, 0, 0, TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT);
            game.batch.setColor(Color.WHITE);
            game.batch.end();
        }

        stage.draw();
    }

    @Override public void resize(int width, int height) { viewport.update(width, height); }
    @Override public void dispose() {
        stage.dispose();
        if (endingImage != null) endingImage.dispose();
    }
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}

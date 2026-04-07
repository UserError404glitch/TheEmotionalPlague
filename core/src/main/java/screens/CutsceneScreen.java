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
import tools.StoryDatabase;
import ui.TypewriterLabel;

public class CutsceneScreen implements Screen {

    private TheEmotionalPlague game;
    private Stage stage;
    private Viewport viewport;

    // --- NEW: ROUTING VARIABLES ---
    private String cutsceneID;
    private int levelContext;

    private int currentPage;
    private int totalPages;

    private Texture backgroundImage;
    private TypewriterLabel dialogueLabel;
    private Label continueLabel;

    // --- THE MASTER CONSTRUCTOR ---
    public CutsceneScreen(TheEmotionalPlague game, String cutsceneID, int levelContext, int pageIndex) {
        this.game = game;
        this.cutsceneID = cutsceneID;
        this.levelContext = levelContext;
        this.currentPage = pageIndex;

        viewport = new FitViewport(TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT, new OrthographicCamera());
        stage = new Stage(viewport, game.batch);

        String currentQuote = "";
        String currentImageName = "";

        // --- 1. THE CONTENT ROUTER ---
        if (cutsceneID.equals("prologue")) {
            totalPages = 5;
            currentQuote = StoryDatabase.getPrologueQuotes()[currentPage];
            currentImageName = StoryDatabase.getPrologueImages()[currentPage];
        }
        else if (cutsceneID.equals("Item_Leo")) {
            totalPages = 3;
            currentQuote = StoryDatabase.getLeoIntroQuotes()[currentPage];
            currentImageName = ""; // Left blank so it loads NO image!
        }
        else if (cutsceneID.startsWith("Item_")) {
            // It's an item inspection from the workshop!
            totalPages = 1;
            currentImageName = cutsceneID.toLowerCase() + ".png";
            currentQuote = StoryDatabase.getItemQuote(cutsceneID);
        }
        else if (cutsceneID.startsWith("map")) {
            // It's the end of an action map!
            totalPages = 1;
            currentQuote = StoryDatabase.getCutsceneQuote(levelContext);
            currentImageName = "bg_" + levelContext + ".png";
        }

        // --- 2. LOAD THE BACKGROUND (If there is one) ---
        if (!currentImageName.equals("")) {
            try {
                backgroundImage = new Texture("backgrounds/" + currentImageName);
            } catch (Exception e) {
                System.out.println("Missing cutscene image: " + currentImageName);
            }
        }

        // --- 3. UI TABLE ALIGNMENT ---
        Table table = new Table();
        table.setFillParent(true);

        // If it is Leo, push the text to the bottom of the screen like an RPG!
        if (cutsceneID.equals("Item_Leo")) {
            table.bottom().padBottom(50);
        } else {
            table.center(); // Everything else stays perfectly centered
        }

        BitmapFont font = new BitmapFont();
        font.getData().setScale(0.6f);
        Label.LabelStyle style = new Label.LabelStyle(font, Color.WHITE);

        dialogueLabel = new TypewriterLabel(currentQuote, style);
        dialogueLabel.setAlignment(Align.center);

        BitmapFont smallFont = new BitmapFont();
        smallFont.getData().setScale(0.4f);
        Label.LabelStyle smallStyle = new Label.LabelStyle(smallFont, Color.LIGHT_GRAY);
        continueLabel = new Label("Click to continue...", smallStyle);
        continueLabel.addAction(Actions.forever(Actions.sequence(Actions.fadeOut(1f), Actions.fadeIn(1f))));

        table.add(dialogueLabel).width(TheEmotionalPlague.V_WIDTH - 40).padBottom(30).row();
        table.add(continueLabel).align(Align.center);
        stage.addActor(table);
    }

    // --- BACKWARDS COMPATIBILITY CONSTRUCTORS ---
    public CutsceneScreen(TheEmotionalPlague game, int mapIndex) {
        this(game, "map" + mapIndex + "_end", mapIndex, 0);
    }
    public CutsceneScreen(TheEmotionalPlague game, String cutsceneID, int levelContext) {
        this(game, cutsceneID, levelContext, 0);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.justTouched()) {
            if (dialogueLabel.isFinished()) {

                if (currentPage < totalPages - 1) {
                    // Next slide
                    game.setScreen(new CutsceneScreen(game, cutsceneID, levelContext, currentPage + 1));
                } else {
                    // --- DESTINATION ROUTER ---
                    if (cutsceneID.equals("Item_Leo")) {
                        // After talking to Leo, the tragedy strikes! Load the prologue.
                        game.setScreen(new CutsceneScreen(game, "prologue", 0, 0));
                    }
                    else if (cutsceneID.equals("prologue")) {
                        game.setScreen(new PlayScreen(game, 1)); // Prologue goes to Map 1
                    }
                    else if (cutsceneID.startsWith("map") || cutsceneID.startsWith("Item_")) {
                        // End of Maps AND Item Inspections BOTH go back to the Workshop!
                        game.setScreen(new WorkshopScreen(game, levelContext));
                    }
                }
                dispose();
            } else {
                dialogueLabel.skipTyping();
            }
        }

        stage.act(delta);
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (backgroundImage != null) {
            game.batch.setProjectionMatrix(stage.getCamera().combined);
            game.batch.begin();
            game.batch.setColor(0.4f, 0.4f, 0.4f, 1f); // Darken image so text pops
            game.batch.draw(backgroundImage, 0, 0, TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT);
            game.batch.setColor(Color.WHITE);
            game.batch.end();
        }

        stage.draw();
    }

    @Override public void resize(int width, int height) { viewport.update(width, height); }
    @Override public void dispose() {
        stage.dispose();
        if (backgroundImage != null) backgroundImage.dispose();
    }
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}

package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.game.TheEmotionalPlague;
import tools.SaveManager;

public class MainMenuScreen implements Screen {

    private TheEmotionalPlague game;
    private Stage stage;
    private Viewport viewport;
    private SaveManager.SaveData currentSave;

    private Table mainTable;
    private Table optionsTable;

    private Preferences prefs;
    private int volume;
    private int musicVolume;
    private boolean isFullscreen;

    private Texture backgroundTexture;
    private BitmapFont titleFont;
    private BitmapFont optionFont;

    public MainMenuScreen(final TheEmotionalPlague game) {
        this.game = game;
        viewport = new FitViewport(TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT, new OrthographicCamera());
        stage = new Stage(viewport);
        stage.setDebugAll(false);
        Gdx.input.setInputProcessor(stage);

        try {
            backgroundTexture = new Texture(Gdx.files.internal("main_menu_bg.png"));
            backgroundTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

            Image backgroundImage = new Image(backgroundTexture);
            backgroundImage.setFillParent(true);
            stage.addActor(backgroundImage);

        } catch (Exception e) {
            System.out.println("Could not find main_menu_bg.png in assets!");
        }

        currentSave = SaveManager.loadGame();

        // Load saved preferences
        prefs = Gdx.app.getPreferences("EmotionalPlagueSettings");
        volume = prefs.getInteger("volume", 100);
        musicVolume = prefs.getInteger("musicVolume", 100);
        isFullscreen = prefs.getBoolean("fullscreen", false);

        // Options Title Font
        titleFont = new BitmapFont(Gdx.files.internal("fonts/font.fnt"));
        titleFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        titleFont.getData().setScale(0.2f);
        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.valueOf("ffaa00"));

        // YOUR adjustment: kept exactly at 0.12f
        optionFont = new BitmapFont(Gdx.files.internal("fonts/font.fnt"));
        optionFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        optionFont.getData().setScale(0.12f);
        Label.LabelStyle normalStyle = new Label.LabelStyle(optionFont, Color.WHITE);

        // --- MAIN MENU TABLE ---
        mainTable = new Table();
        mainTable.setFillParent(true);
        // YOUR adjustment: kept exactly at left 22, bottom -30
        mainTable.left().padLeft(22).padBottom(-30);

        Label newGameLabel = new Label("New Game", normalStyle);
        Label continueLabel = new Label("Continue (Map " + currentSave.currentMapIndex + ")", normalStyle);
        Label optionsLabel = new Label("Options", normalStyle);
        Label exitLabel = new Label("Exit", normalStyle);

        addHoverEffect(newGameLabel, "New Game");
        addHoverEffect(continueLabel, "Continue (Map " + currentSave.currentMapIndex + ")");
        addHoverEffect(optionsLabel, "Options");
        addHoverEffect(exitLabel, "Exit");

        mainTable.add(newGameLabel).left().padBottom(10).row();
        if (currentSave.currentMapIndex > 1) {
            mainTable.add(continueLabel).left().padBottom(10).row();
        }
        mainTable.add(optionsLabel).left().padBottom(10).row();
        mainTable.add(exitLabel).left().padBottom(10).row();

        // --- OPTIONS TABLE ---
        optionsTable = new Table();
        optionsTable.setFillParent(true);
        // YOUR adjustment: matches main menu perfectly
        optionsTable.left().padLeft(22).padBottom(-30);
        optionsTable.setVisible(false);

        Label optionsTitle = new Label("-- OPTIONS --", titleStyle);
        final Label volumeLabel = new Label("Master Volume: " + volume + "%", normalStyle);
        final Label musicLabel = new Label("Music Volume: " + musicVolume + "%", normalStyle);
        final Label fullscreenLabel = new Label("Fullscreen: " + (isFullscreen ? "ON" : "OFF"), normalStyle);
        Label backLabel = new Label("Back", normalStyle);

        addHoverEffect(volumeLabel, "Master Volume: " + volume + "%");
        addHoverEffect(musicLabel, "Music Volume: " + musicVolume + "%");
        addHoverEffect(fullscreenLabel, "Fullscreen: " + (isFullscreen ? "ON" : "OFF"));
        addHoverEffect(backLabel, "Back");

        optionsTable.add(optionsTitle).left().padBottom(30).row();
        optionsTable.add(volumeLabel).left().padBottom(10).row();
        optionsTable.add(musicLabel).left().padBottom(10).row();
        optionsTable.add(fullscreenLabel).left().padBottom(10).row();
        optionsTable.add(backLabel).left().padTop(20).row();

        stage.addActor(mainTable);
        stage.addActor(optionsTable);

        // --- LISTENERS ---
        newGameLabel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                SaveManager.SaveData newData = new SaveManager.SaveData();
                newData.currentMapIndex = 1;
                SaveManager.saveGame(newData);

                // --- START PHASE 1: THE PLAYABLE PAST ---
                // This drops you directly into workshop1.tmx with Leo!
                game.setScreen(new WorkshopScreen(game, 0));
                dispose();
            }
        });

        if (currentSave.currentMapIndex > 1) {
            continueLabel.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    // --- CONTINUE GAME ROUTING ---
                    // If you saved on Map 2, this drops you into Workshop 2
                    // so you can read lore or prep before exiting the door to Map 2.
                    game.setScreen(new WorkshopScreen(game, currentSave.currentMapIndex - 1));
                    dispose();
                }
            });
        }

        optionsLabel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                mainTable.setVisible(false);
                optionsTable.setVisible(true);
            }
        });

        backLabel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                optionsTable.setVisible(false);
                mainTable.setVisible(true);
            }
        });

        exitLabel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // --- OPTIONS SETTINGS LISTENERS ---
        volumeLabel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                volume += 25;
                if (volume > 100) volume = 0;
                String newText = "Master Volume: " + volume + "%";
                volumeLabel.setText("> " + newText);

                volumeLabel.getListeners().clear();
                addHoverEffect(volumeLabel, newText);
                volumeLabel.addListener(this);

                prefs.putInteger("volume", volume);
                prefs.flush();
            }
        });

        musicLabel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                musicVolume += 25;
                if (musicVolume > 100) musicVolume = 0;
                String newText = "Music Volume: " + musicVolume + "%";
                musicLabel.setText("> " + newText);

                musicLabel.getListeners().clear();
                addHoverEffect(musicLabel, newText);
                musicLabel.addListener(this);

                prefs.putInteger("musicVolume", musicVolume);
                prefs.flush();
            }
        });

        fullscreenLabel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                isFullscreen = !isFullscreen;
                String newText = "Fullscreen: " + (isFullscreen ? "ON" : "OFF");
                fullscreenLabel.setText("> " + newText);

                fullscreenLabel.getListeners().clear();
                addHoverEffect(fullscreenLabel, newText);
                fullscreenLabel.addListener(this);

                prefs.putBoolean("fullscreen", isFullscreen);
                prefs.flush();

                if (isFullscreen) {
                    Graphics.DisplayMode mode = Gdx.graphics.getDisplayMode();
                    Gdx.graphics.setFullscreenMode(mode);
                } else {
                    Gdx.graphics.setWindowedMode(1280, 720);
                }
            }
        });
    }

    private void addHoverEffect(final Label label, final String originalText) {
        label.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                label.setColor(Color.valueOf("ffaa00"));
                label.setText("> " + originalText);
            }
            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                label.setColor(Color.WHITE);
                label.setText(originalText);
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (titleFont != null) titleFont.dispose();
        if (optionFont != null) optionFont.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}

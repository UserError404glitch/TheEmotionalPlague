package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.game.TheEmotionalPlague;

import tools.B2WorldCreator;
import tools.WorldContactListener;
import ui.HUD;
import world.Player;

public class PlayScreen implements Screen {
    private TheEmotionalPlague game;
    private OrthographicCamera gamecam;
    private Viewport gamePort;
    private int currentLevel;
    private boolean levelCleared = false;

    // Tiled Map variables
    private TmxMapLoader maploader;
    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;

    // Physics
    private World world;
    private Box2DDebugRenderer b2dr;
    private Player player;

    private float spawnX;
    private float spawnY;

    // Visuals & UI
    private Texture backgroundTexture;
    private HUD hud;

    public PlayScreen(TheEmotionalPlague game, int level) {
        this.game = game;
        this.currentLevel = level;

        gamecam = new OrthographicCamera();
        gamePort = new FitViewport(400 / TheEmotionalPlague.PPM, 208 / TheEmotionalPlague.PPM, gamecam);

        // Load the map
        maploader = new TmxMapLoader();
        map = maploader.load("maps/map" + level + ".tmx");
        renderer = new OrthogonalTiledMapRenderer(map, 1 / TheEmotionalPlague.PPM);

        // DYNAMIC SPAWN POINT LOGIC
        try {
            MapLayer spawnLayer = map.getLayers().get("Spawns");
            MapObject spawnObject = spawnLayer.getObjects().get("PlayerSpawn");
            Rectangle spawnRectangle = ((RectangleMapObject) spawnObject).getRectangle();

            spawnX = spawnRectangle.getX() / TheEmotionalPlague.PPM;
            spawnY = spawnRectangle.getY() / TheEmotionalPlague.PPM;
            System.out.println("Spawn point found at: " + spawnX + ", " + spawnY);
        } catch (Exception e) {
            System.out.println("WARNING: No 'PlayerSpawn' object found in 'Spawns' layer! Defaulting to 100, 100.");
            spawnX = 100 / TheEmotionalPlague.PPM;
            spawnY = 100 / TheEmotionalPlague.PPM;
        }

        // Physics world setup
        world = new World(new Vector2(0, -5), true);
        world.setContactListener(new WorldContactListener());
        b2dr = new Box2DDebugRenderer();

        new B2WorldCreator(world, map);

        player = new Player(world, level);
        player.b2body.setTransform(spawnX, spawnY, 0);

        hud = new HUD(game.batch, level);

        try {
            backgroundTexture = new Texture("backgrounds/bg_" + level + ".png");
        } catch (Exception e) {
            backgroundTexture = null;
        }
    }

    public void handleInput(float dt) {
        // --- 1. THE "PRESS Q" INTERACTION SYSTEM ---
        // --- 1. THE SMART "PRESS Q" ITEM INSPECT SYSTEM ---
        // Uses nearbyItem instead of the old boolean!
        if (player.nearbyItem != null && Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            game.setScreen(new CutsceneScreen(game, player.nearbyItem, currentLevel));
            dispose();
            return;
        }

        // --- 2. EXIT DOOR SYSTEM ---
        if (player.isNearExitDoor) {
            player.currentState = Player.State.FINISHED;
        }

        // --- ORIGINAL MOVEMENT LOGIC ---
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            player.jump();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            player.dash();
        }

        if (player.wallJumpTimer <= 0) {
            float maxSpeed = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ? 1f : 0.7f;
            float impulse  = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ? 0.3f : 0.15f;

            if (Gdx.input.isKeyPressed(Input.Keys.D) && player.b2body.getLinearVelocity().x <= maxSpeed) {
                player.b2body.applyLinearImpulse(new Vector2(impulse, 0), player.b2body.getWorldCenter(), true);
            }
            if (Gdx.input.isKeyPressed(Input.Keys.A) && player.b2body.getLinearVelocity().x >= -maxSpeed) {
                player.b2body.applyLinearImpulse(new Vector2(-impulse, 0), player.b2body.getWorldCenter(), true);
            }

            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)
                && player.currentState != Player.State.DASHING
                && !Gdx.input.isKeyJustPressed(Input.Keys.E)) {

                player.b2body.setLinearVelocity(0, player.b2body.getLinearVelocity().y);
            }
        }
    }

    public void update(float dt) {
        handleInput(dt);
        world.step(1/60f, 6, 2);
        player.update(dt);

        // --- THE RESPAWN FIX ---
        if (player.currentState == Player.State.DEAD) {
            player.b2body.setLinearVelocity(0, 0);
            player.b2body.setTransform(spawnX, spawnY, 0);
            player.currentState = Player.State.STANDING;
        }

        gamecam.zoom = 1.2f;

        gamecam.position.x = player.b2body.getPosition().x;
        gamecam.position.y = player.b2body.getPosition().y;
        gamecam.update();
    }

    @Override
    public void render(float delta) {
        update(delta);

        if (player.currentState == Player.State.FINISHED && !levelCleared) {
            levelCleared = true;

            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    // --- THE ONLY CHANGE: Now it loads the CutsceneScreen first! ---
                    // It passes a tag like "map1_end" so the cutscene knows what to show.
                    game.setScreen(new CutsceneScreen(game, "map" + currentLevel + "_end", currentLevel));
                    dispose();
                }
            });
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(gamecam.combined);
        game.batch.begin();
        if (backgroundTexture != null) {
            game.batch.draw(backgroundTexture,
                gamecam.position.x - (gamePort.getWorldWidth() / 2),
                gamecam.position.y - (gamePort.getWorldHeight() / 2),
                gamePort.getWorldWidth(), gamePort.getWorldHeight());
        }
        game.batch.end();

        renderer.setView(gamecam);
        renderer.render();

        game.batch.setProjectionMatrix(gamecam.combined);
        game.batch.begin();
        player.draw(game.batch);
        game.batch.end();

        b2dr.render(world, gamecam.combined);

        game.batch.setProjectionMatrix(hud.stage.getCamera().combined);
        hud.stage.draw();
    }

    @Override public void resize(int width, int height) { gamePort.update(width, height); }
    @Override public void show() { }
    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { }

    @Override
    public void dispose() {
        map.dispose();
        renderer.dispose();
        world.dispose();
        b2dr.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        hud.dispose();
    }
}

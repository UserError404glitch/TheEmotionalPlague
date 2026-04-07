package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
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
import tools.SaveManager;
import tools.WorldContactListener;
import world.Player;

public class WorkshopScreen implements Screen {
    private TheEmotionalPlague game;
    private OrthographicCamera gamecam;
    private Viewport gamePort;
    private boolean levelCleared = false;
    private int currentLevel;

    // Physics & Map
    private TmxMapLoader maploader;
    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;
    private World world;
    private Box2DDebugRenderer b2dr;
    private Player player;

    private float spawnX;
    private float spawnY;

    // UI
    private BitmapFont font;
    private int nextMapIndex;
    private OrthographicCamera uiCam;

    public WorkshopScreen(TheEmotionalPlague game, int completedMapIndex) {
        this.game = game;
        this.currentLevel = completedMapIndex;
        this.nextMapIndex = completedMapIndex + 1;

        gamecam = new OrthographicCamera();
        gamePort = new FitViewport(400 / TheEmotionalPlague.PPM, 208 / TheEmotionalPlague.PPM, gamecam);

        // UI Camera for text
        uiCam = new OrthographicCamera();
        uiCam.setToOrtho(false, TheEmotionalPlague.V_WIDTH, TheEmotionalPlague.V_HEIGHT);
        font = new BitmapFont();
        font.setColor(Color.GOLD);
        font.getData().setScale(0.6f);

        // --- DYNAMIC WORKSHOP LOADING ---
        int workshopNum = completedMapIndex + 1;
        if (workshopNum > 4) workshopNum = 4; // Failsafe

        maploader = new TmxMapLoader();
        map = maploader.load("maps/workshop" + workshopNum + ".tmx");
        renderer = new OrthogonalTiledMapRenderer(map, 1 / TheEmotionalPlague.PPM);

        // --- SPAWN LOGIC ---
        try {
            MapLayer spawnLayer = map.getLayers().get("Spawns");
            MapObject spawnObject = spawnLayer.getObjects().get("PlayerSpawn");
            Rectangle spawnRectangle = ((RectangleMapObject) spawnObject).getRectangle();

            spawnX = spawnRectangle.getX() / TheEmotionalPlague.PPM;
            spawnY = spawnRectangle.getY() / TheEmotionalPlague.PPM;
        } catch (Exception e) {
            System.out.println("WARNING: No 'PlayerSpawn' object found! Defaulting to 100, 100.");
            spawnX = 100 / TheEmotionalPlague.PPM;
            spawnY = 100 / TheEmotionalPlague.PPM;
        }

        // Physics
        world = new World(new Vector2(0, -5), true);
        world.setContactListener(new WorldContactListener());
        b2dr = new Box2DDebugRenderer();
        new B2WorldCreator(world, map);

        // --- UPDATE AND SAVE PROGRESS ---
        if (completedMapIndex < 4) {
            tools.SaveManager.SaveData save = tools.SaveManager.loadGame();
            save.currentMapIndex = this.nextMapIndex;

            if (completedMapIndex == 1) {
                save.canDoubleJump = true;
                System.out.println("Unlocked: Double Jump!");
            } else if (completedMapIndex == 2) {
                save.canWallClimb = true;
                System.out.println("Unlocked: Wall Cling!");
            } else if (completedMapIndex == 3) {
                save.canDash = true;
                System.out.println("Unlocked: Dash!");
            }

            tools.SaveManager.saveGame(save);
        }

        // --- THE FIX: Spawn Elias with the correct level context! ---
        player = new Player(world, completedMapIndex);
        player.b2body.setTransform(spawnX, spawnY, 0);
    }

    public void handleInput(float dt) {
        // --- 1. THE SMART "PRESS Q" ITEM INSPECT SYSTEM (CRASH FIXED!) ---
        if (player.nearbyItem != null && Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            // We use postRunnable to safely delay the screen change until the physics step is done!
            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    game.setScreen(new CutsceneScreen(game, player.nearbyItem, currentLevel));
                    dispose();
                }
            });
            return;
        }

        // --- 2. THE NEW "PRESS Q" EXIT DOOR SYSTEM ---
        if (player.isNearExitDoor && Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            player.currentState = Player.State.FINISHED;
        }

        // --- ORIGINAL JUMP & DASH ---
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

        if (player.currentState == Player.State.FINISHED && !levelCleared) {
            levelCleared = true;

            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    if (nextMapIndex <= 4) {
                        // Go straight to the next Action Map!
                        game.setScreen(new PlayScreen(game, nextMapIndex));
                    } else {
                        game.setScreen(new EndingScreen(game));
                    }
                    dispose();
                }
            });
            return;
        }

        gamecam.position.x = player.b2body.getPosition().x;
        gamecam.position.y = player.b2body.getPosition().y;
        gamecam.update();
    }

    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0.15f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        renderer.setView(gamecam);
        renderer.render();

        game.batch.setProjectionMatrix(gamecam.combined);
        game.batch.begin();
        player.draw(game.batch);
        game.batch.end();

        b2dr.render(world, gamecam.combined);

        // --- UI TEXT RENDERING ---
        game.batch.setProjectionMatrix(uiCam.combined);
        game.batch.begin();

        // 1. Check if near an item
        if (player.nearbyItem != null) {
            String displayName = player.nearbyItem.replace("Item_", "");

            // --- THE FIX: Custom text for Leo ---
            if (displayName.equals("Leo")) {
                font.draw(game.batch, "Press 'Q' to Talk to " + displayName, 20, 200);
            } else {
                font.draw(game.batch, "Press 'Q' to Inspect " + displayName, 20, 200);
            }
        }
        // 2. Check if near the door
        else if (player.isNearExitDoor) {
            font.draw(game.batch, "Press 'Q' to exit to Map " + nextMapIndex, 20, 200);
        }

        // Your original ability unlock texts
        if (currentLevel == 2) {
            font.draw(game.batch, "Ability Unlocked: Double Jump", 20, 180);
        } else if (currentLevel == 3) {
            font.draw(game.batch, "Ability Unlocked: Wall Cling", 20, 180);
        } else if (currentLevel == 4) {
            font.draw(game.batch, "Ability Unlocked: Dash", 20, 180);
        }

        game.batch.end();
    }

    @Override public void resize(int width, int height) { gamePort.update(width, height); }
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        map.dispose();
        renderer.dispose();
        world.dispose();
        b2dr.dispose();
        font.dispose();
    }
}

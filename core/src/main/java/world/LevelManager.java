package world;


import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.TheEmotionalPlague;
import tools.B2WorldCreator;

public class LevelManager {

    // --- MAP RESOURCES --
    private TmxMapLoader maploader;
    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;
    private World world;
    private com.badlogic.gdx.graphics.glutils.ShapeRenderer shapeRenderer;

    // --- STORY PROGRESSION ---
    // 1=Gray (Silence), 2=Red (Anger), 3=Blue (Drowning), 4=Gold (Rot)
    public int currentMapIndex = 1;

    public LevelManager(World world) {
        this.world = world;
        maploader = new TmxMapLoader();
        shapeRenderer = new com.badlogic.gdx.graphics.glutils.ShapeRenderer();
        // When the game starts, load the Gray map by default.
        loadMap(currentMapIndex);
    }

    // This is the "Cartridge Swapper"
    public void loadMap(int level) {
        // 1. Memory Management: Destroy the old map so the game doesn't lag/crash
        if (map != null) {
            map.dispose();
            renderer.dispose();
        }

        try {
            TmxMapLoader mapLoader = new TmxMapLoader();
            // 2. Load the new map.
            map = mapLoader.load("maps/map" + level + ".tmx");

            // 3. Set up the renderer and scale it to our Box2D physics (PPM)
            renderer = new OrthogonalTiledMapRenderer(map, 1 / TheEmotionalPlague.PPM);

            // 4. THE MAGIC TRICK: Pass the newly loaded map to the B2WorldCreator!
            new B2WorldCreator(world, map);

        } catch (Exception e) {
            // This prevents the game from crashing if the map file is missing
            System.out.println("Greybox Note: Waiting for 'map" + level + ".tmx' to be created in assets.");
            e.printStackTrace();
        }
    }

    // Call this inside your PlayScreen's render loop to actually draw the background
    public void render(OrthographicCamera camera) {
        if (renderer != null) {
            renderer.setView(camera);
            renderer.render();
        }

        // ---> ADD THIS TO DRAW PLACEHOLDER GRAPHICS <---
        if (map != null && map.getLayers().get("Ground") != null) {
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(com.badlogic.gdx.graphics.Color.DARK_GRAY); // Solid Gray Blocks!

            for (com.badlogic.gdx.maps.MapObject object : map.getLayers().get("Ground").getObjects()) {
                com.badlogic.gdx.math.Rectangle rect = ((com.badlogic.gdx.maps.objects.RectangleMapObject) object).getRectangle();
                shapeRenderer.rect(rect.x / TheEmotionalPlague.PPM, rect.y / TheEmotionalPlague.PPM,
                    rect.width / TheEmotionalPlague.PPM, rect.height / TheEmotionalPlague.PPM);
            }
            shapeRenderer.end();
        }
    }

    // Clean up when the game completely closes
    public void dispose() {
        if (map != null) map.dispose();
        if (renderer != null) renderer.dispose();
    }
}

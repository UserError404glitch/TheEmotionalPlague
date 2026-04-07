package tools;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;

public class AssetLoader {
    // The Manager handles the heavy lifting of loading files from your assets folder
    public static AssetManager manager = new AssetManager();

    // Call this inside the create() method of your TheEmotionalPlague.java
    public static void load() {

        manager.finishLoading(); // Forces the game to wait until everything is loaded
    }

    public static void dispose() {
        manager.dispose();
    }
}

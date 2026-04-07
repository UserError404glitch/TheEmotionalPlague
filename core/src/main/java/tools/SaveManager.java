package tools;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

public class SaveManager {

    // The name of the file that will be saved to the player's computer
    private static final String SAVE_FILE = "emotional_plague_save.json";

    // --- THE DATA BLUEPRINT ---
    // This inner class holds the exact variables we want to save
    public static class SaveData {
        public int currentMapIndex = 1;      // Starts at Map 1 (Gray)
        public boolean canWallClimb = false; // The Clench
        public boolean canDash = false;      // The Spark
        public boolean canDoubleJump = false;// The Gasp
    }

    // --- SAVE METHOD ---
    public static void saveGame(SaveData data) {
        Json json = new Json();
        // Convert the SaveData object into a neat JSON string
        String jsonString = json.prettyPrint(data);

        // Gdx.files.local saves it to a safe folder on the user's OS
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(jsonString, false);

        System.out.println("Game Saved Successfully!");
    }

    // --- LOAD METHOD ---
    public static SaveData loadGame() {
        FileHandle file = Gdx.files.local(SAVE_FILE);

        if (file.exists()) {
            Json json = new Json();
            // Read the JSON string and turn it back into Java variables
            return json.fromJson(SaveData.class, file.readString());
        } else {
            // If the player has never played before, return a brand new, empty save
            return new SaveData();
        }
    }
}

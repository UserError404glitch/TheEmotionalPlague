package tools;

public class StoryDatabase {

    // --- MAP 1 (THE PROLOGUE SLIDESHOW) ---
    public static String[] getPrologueQuotes() {
        return new String[] {
            "We weren't just brothers. We were the gears of the same machine. One couldn't tick without the other.",
            "When the machine broke, I didn't scream. I didn't mourn. I simply... stopped.",
            "Ten years of silence. Ten years of holding my breath. I thought I was being strong. I didn't realize I was building a tomb.",
            "The Plague isn't a sickness from the outside. It is the rot of the unspoken. It has finally come to claim its architect.",
            "I am the silence you kept. I am the gears you broke. Climb, Elias... or be buried by what you hide."
        };
    }

    public static String[] getPrologueImages() {
        return new String[] {
            "intro_1.png", // The golden flashback
            "intro_2.png", // The rainy funeral
            "intro_3.png", // The dusty desk
            "intro_4.png", // The black oil reflection
            "intro_5.png"  // The gray abyss fall
        };
    }

    // --- LEO'S INTRO DIALOGUE (Workshop 1) ---
    public static String[] getLeoIntroQuotes() {
        return new String[] {
            "\"Elias! You're finally up. I was starting to think I'd have to finish the clock tower by myself.\"",
            "\"You know I can't reach the upper gears without you hoisting me up. I'm counting on you, big brother.\"",
            "\"If we get the core assembly secured today, the whole city will be in sync. Let's go make history.\""
        };
    }

    // --- MAPS 2, 3, AND 4 (SINGLE QUOTES) ---
    public static String getCutsceneQuote(int mapIndex) {
        switch (mapIndex) {
            case 1:
                return "\"The wasteland is vast, and the gravity is crushing. But I have to keep moving forward.\"";
            case 2:
                return "\"I broke every gear we ever touched. I thought if I destroyed our work, I could destroy the hole you left in me.\n\nNow, the shards are all I have to climb.\"";
            case 3:
                return "\"You tried to reach out, and I closed every door. I let the memory of us drown in the dark.\n\nNow, the water is rising to claim me.\"";
            case 4:
                return "\"The monster at the top of the tower has my face. I built this beautiful golden cage to stay safe...\n\nbut all I did was give the rot a place to grow.\"";
            default:
                return "\"Climb, Elias... or be buried by what you hide.\"";
        }
    }

    // --- NEW: WORKSHOP MEMORY ITEMS ---
    // Returns the exact lore text based on what item Elias touches!
    public static String getItemQuote(String itemID) {
        switch (itemID) {
            case "Item_Wrench":
                return "The rusted wrench. We checked the scaffolding bolts three times. Almost three times.";
            case "Item_Watch":
                return "Leo's pocket watch. Ten years of silence. The clock stopped the day he fell.";
            case "Item_Blueprint":
                return "The Master Clockwork Blueprint. The machine broke, but his design was flawless.";
            case "Item_Photo":
                return "We were the gears of the same machine. Now I'm just a broken piece.";
            default:
                return "An old, painful memory.";
        }
    }
}

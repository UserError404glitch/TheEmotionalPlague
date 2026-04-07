package ui;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class TypewriterLabel extends Label {

    // --- TYPING VARIABLES ---
    private CharSequence fullText;
    private float typeTimer;
    private float charDisplaySpeed = 0.05f; // How fast each letter appears (0.05 seconds)
    private int charIndex;
    private boolean isFinishedTyping;

    // Constructor
    public TypewriterLabel(CharSequence text, LabelStyle style) {
        super("", style); // Start with a blank string on the screen

        this.fullText = text;
        this.typeTimer = 0;
        this.charIndex = 0;
        this.isFinishedTyping = false;

        // This makes sure long text wraps to the next line instead of going off-screen
        this.setWrap(true);
    }

    // The 'act' method is called 60 times a second by the LibGDX Stage
    @Override
    public void act(float delta) {
        super.act(delta);

        // If we haven't finished typing the word yet...
        if (!isFinishedTyping) {
            typeTimer += delta;

            // When the timer passes our speed limit, reveal the next letter!
            if (typeTimer >= charDisplaySpeed) {
                typeTimer = 0; // Reset the timer
                charIndex++;   // Move to the next letter

                // Update the text on the screen
                this.setText(fullText.subSequence(0, charIndex));

                // Check if we reached the end of the sentence
                if (charIndex >= fullText.length()) {
                    isFinishedTyping = true;
                }
            }
        }
    }

    // --- UTILITY METHODS ---

    // If the player clicks, instantly show all the text
    public void skipTyping() {
        this.setText(fullText);
        this.charIndex = fullText.length();
        this.isFinishedTyping = true;
    }

    public boolean isFinished() {
        return isFinishedTyping;
    }
}

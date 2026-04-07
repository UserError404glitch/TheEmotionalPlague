package ui;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class LorePopup extends Table {
    private Label contentLabel;

    public LorePopup(String loreText) {
        // Create the style for the popup text
        BitmapFont font = new BitmapFont();
        Label.LabelStyle style = new Label.LabelStyle(font, Color.GOLD);

        contentLabel = new Label(loreText, style);
        contentLabel.setWrap(true);

        // Add the text to this table and center it
        this.add(contentLabel).width(200).center();
        this.setFillParent(true);
        this.center();
    }
}

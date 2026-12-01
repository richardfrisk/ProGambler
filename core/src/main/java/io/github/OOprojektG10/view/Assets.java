package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Assets {

    private static final int cardWidth = 4, cardHeight = 4;
    private Texture spriteSheet;
    private Texture background;
    List<Texture> textureList = new ArrayList<>();
    private final Map<String, TextureRegion[]> suits = new HashMap<>();
    public BitmapFont font = new BitmapFont();


    public void load() {
        background = loadTexture("PokerTableBackground2.png");

        loadSpriteSheet("Clubs", "Cards-debug-Clubs.png");
        loadSpriteSheet("Diamonds", "Cards-debug-Diamonds.png");
        loadSpriteSheet("Hearts", "Cards-debug-Hearts.png");
        loadSpriteSheet("Spades", "Cards-debug-Spades.png");
    }


    public Texture loadTexture(String filename){
        Texture texture = new Texture(filename);
        textureList.add(texture);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        return texture;
    }

    public void loadSpriteSheet(String suit, String filename) {
        spriteSheet = new Texture(filename);
        spriteSheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        textureList.add(spriteSheet);
        TextureRegion[][] cardGrid = TextureRegion.split(spriteSheet,
            spriteSheet.getWidth() / cardWidth,
            spriteSheet.getHeight() / cardHeight);
        TextureRegion[] cardFlat = new TextureRegion[cardWidth * cardHeight];
        int index = 0;
        for (int i = 0; i < cardHeight; i++) {
            for (int j = 0; j < cardWidth; j++) {
                cardFlat[index++] = cardGrid[i][j];
            }

        } suits.put(suit, cardFlat);
    }

    public Texture getBackground(){
        return background;
    }

    public TextureRegion getCard(String suit, int rank){
        return suits.get(suit)[rank - 2];
    }

    public void dispose(){
        for (Texture texture: textureList){
            texture.dispose();
        }
        font.dispose();
    }

}

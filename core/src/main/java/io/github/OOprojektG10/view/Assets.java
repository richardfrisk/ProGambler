package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Assets {

    private static final int cardRow = 4, cardColon = 4;
    private static final int playerRow = 1, playerColon = 6;
    private Texture cardSheet;
    private Texture playerSheet;
    private Texture background;
    List<Texture> textureList = new ArrayList<>();
    private final Map<String, TextureRegion[]> suits = new HashMap<>();
    public BitmapFont font = new BitmapFont();


    public void load() {
        background = loadTexture("PokerTableBackground2.png");

        loadPLayerSheet("players_sheet");

        loadCardSheet("Clubs", "Cards-debug-Clubs.png");
        loadCardSheet("Diamonds", "Cards-debug-Diamonds.png");
        loadCardSheet("Hearts", "Cards-debug-Hearts.png");
        loadCardSheet("Spades", "Cards-debug-Spades.png");
    }


    public Texture loadTexture(String filename){
        Texture texture = new Texture(filename);
        textureList.add(texture);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        return texture;
    }

    public void loadCardSheet(String suit, String filename) {
        cardSheet = new Texture(filename);
        cardSheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        textureList.add(cardSheet);
        TextureRegion[][] cardGrid = TextureRegion.split(cardSheet,
            cardSheet.getWidth() / cardRow,
            cardSheet.getHeight() / cardColon);
        TextureRegion[] cardFlat = new TextureRegion[cardRow * cardColon];
        int index = 0;
        for (int i = 0; i < cardRow; i++) {
            for (int j = 0; j < cardColon; j++) {
                cardFlat[index++] = cardGrid[i][j];
            }
        } suits.put(suit, cardFlat);
    }

    public void loadPLayerSheet(String filename) {
        playerSheet = new Texture(filename);
        playerSheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textureList.add(playerSheet);
        TextureRegion[][] playerGrid = TextureRegion.split(playerSheet, 32, 40 / playerColon);
        TextureRegion[] playerFlat = new TextureRegion[playerRow * playerColon];

        int index = 0;
        for (int i = 0; i < playerRow; i++) {
            for (int j = 0; j < playerColon; j++) {
                playerFlat[index++] = playerGrid[i][j];
            }

        players.put(1, playerFlat);

        }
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

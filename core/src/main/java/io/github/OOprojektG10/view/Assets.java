package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import io.github.OOprojektG10.model.Player;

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
    private Texture BigBlindCoin;
    private Texture SmallBlindCoin;
    List<Texture> textureList = new ArrayList<>();
    private final Map<String, TextureRegion[]> suits = new HashMap<>();
    private TextureRegion[] playerSprites;
    public BitmapFont bigFont = new BitmapFont();
    public BitmapFont smallFont = new BitmapFont();
    public Skin skin = new Skin(Gdx.files.internal("Skins/Vhs/vhs-ui.json"));
    public Texture turnCoin;
    public Texture cheatSheet;
    public Texture endGameScreen;



    public void load() {
        background = loadTexture("PokerTableBackgroundWatercolour.png");
        BigBlindCoin = loadTexture("Sprites/BigBlind.png");
        SmallBlindCoin = loadTexture("Sprites/SmallBlind.png");
        turnCoin = loadTexture("Sprites/turn_circle_white.png");
        cheatSheet = loadTexture("poker_hands_8bit_hd.png");
        endGameScreen = loadTexture("game_over.png");

        //turnCoin.getTextureData().setScale(0.5f);
        bigFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        smallFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        smallFont.getData().setScale(0.5f);
        loadPLayerSheet("Sprites/players_sheet.png");
        loadCardSheet("Clubs", "Sprites/Clubs.png");
        loadCardSheet("Diamonds", "Sprites/Diamonds.png");
        loadCardSheet("Hearts", "Sprites/Hearts.png");
        loadCardSheet("Spades", "Sprites/spades.png");
    }


    public Texture loadTexture(String filename){
        Texture texture = new Texture(filename);
        textureList.add(texture);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        return texture;
    }

    public void loadCardSheet(String suit, String filename) {
        cardSheet = new Texture(filename);
        //cardSheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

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
        TextureRegion[][] playerGrid = TextureRegion.split(playerSheet,
            playerSheet.getWidth() / playerColon,
            playerSheet.getHeight() / playerRow);
        TextureRegion[] playerFlat = new TextureRegion[playerRow * playerColon];

        int index = 0;
        for (int i = 0; i < playerRow; i++) {
            for (int j = 0; j < playerColon; j++) {
                playerFlat[index++] = playerGrid[i][j];
            }

        } playerSprites = playerFlat;
    }

    public Texture getEndGameScreen(){return endGameScreen;}

    public TextureRegion getplayers(int player){
        return playerSprites[player];
    }

    public Texture getTurnCoin(){
        return turnCoin;
    }

    public Texture getBackground(){
        return background;
    }

    public Texture getBigBlindCoin() {return BigBlindCoin;}

    public Texture getSmallBlindCoin() {return SmallBlindCoin;}

    public TextureRegion getCard(String suit, int rank){
        return suits.get(suit)[rank - 2];
    }

    public Texture getCheatSheet(){return cheatSheet;}

    public void dispose(){
        for (Texture texture: textureList){
            texture.dispose();

        }
        smallFont.dispose();
        bigFont.dispose();
    }

}

package io.github.OOprojektG10.view.screens;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.DrawActions;
import io.github.OOprojektG10.view.IScreen;
import io.github.OOprojektG10.view.ViewFloats;

import java.util.ArrayList;
import java.util.List;

public class DrawGameScreen implements IScreen {

    ArrayList<float[]> positions = new ArrayList<>();

    private ViewFloats floats;
    private Assets assets;
    private GameModel dealer;
    private boolean debug = false;



    public DrawGameScreen(Assets assets, GameModel gameModel){
        positions.add(new float[]{125f, 15f});
        positions.add(new float[]{-10f, 85f});
        positions.add(new float[]{15f, 125f});
        positions.add(new float[]{85f, 130f});
        positions.add(new float[]{165f, 130f});
        positions.add(new float[]{230f, 125f});
        positions.add(new float[]{250f, 85f});

        this.assets = assets;
        this.dealer = gameModel;
    }

    public void drawEverything(SpriteBatch spritebatch){

        drawBackground(spritebatch, dealer);
        drawRiver(spritebatch, dealer.getRiver());
        drawHand(spritebatch, dealer);
        drawPlayers(spritebatch, dealer);

        drawBalance(spritebatch, dealer);
        drawPot(spritebatch, dealer);
        drawCurrentBet(spritebatch, dealer);
        drawActions(spritebatch, dealer);

        drawBlinds(spritebatch, dealer);
        drawCurrPlayer(spritebatch, dealer);

        if (debug){
            drawDebug(spritebatch, dealer);
        }

        drawEndScreen(spritebatch);


    }

    public void drawEndScreen(SpriteBatch batch){
        if (dealer.isGameOver()){
            batch.draw(assets.getEndGameScreen(), 80, 50);
        }
    }
    public void drawRiver(SpriteBatch batch, ArrayList<Card> cards) {

        float startX = ViewFloats.riverPosX;
        float y = ViewFloats.riverPosY;
        float cardHeight = 28f;
        float cardWidth = cardHeight * 20f / 28f;
        float spacing = 5f;

        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            float x = startX + i * (cardWidth + spacing);

            batch.draw(assets.getCard(card.getSuit(), card.translateRankToInt()), x, y, cardWidth, cardHeight);
        }
}

    public void drawHand(Batch batch, GameModel gm){
        Player player = gm.getPlayers().get(0);
        Card[] hand = player.get_hand();

        if (hand == null || hand.length == 0) {
            return;
        }

        Card c1 = player.get_hand()[0];
        Card c2 = player.get_hand()[1];

        TextureRegion c1Texture = assets.getCard(c1.getSuit(), c1.translateRankToInt());
        TextureRegion c2Texture = assets.getCard(c2.getSuit(), c2.translateRankToInt());

        float cardWidth = 31f;
        float cardHeight = 42f;
        float gap = 5f;
        float startX = (320f - (2f * cardWidth + gap)) / 2f;

        batch.draw(c1Texture, startX, 20f, cardWidth, cardHeight);
        batch.draw(c2Texture, startX + cardWidth + gap, 20f, cardWidth, cardHeight);
    }

    public void drawBackground(SpriteBatch batch, GameModel model) {

        batch.draw(assets.getBackground(), 0, 0, 320f, 180f);

    }

    public void drawPlayers(SpriteBatch batch, GameModel model) {

        for (int i = 1; i < model.getPlayers().size(); i++) {
            batch.draw(assets.getplayers(i - 1), positions.get(i)[0] + 20, positions.get(i)[1] + 10);

        }
    }

    public void drawCurrPlayer(Batch batch, GameModel gm){

        batch.draw(assets.getTurnCoin(), positions.get(gm.getCurrentPlayer())[0] + 30,
            positions.get(gm.getCurrentPlayer())[1], 28, 20);

    }
    public void drawPot(Batch batch, GameModel gm) {
        String text = "Pot: " + gm.getPot();
        assets.bigFont.draw(batch, text, 0f, 30f);
    }
    // Rita ut blind coins (Erik)
    public void drawBlinds(Batch batch, GameModel gm){
        int BigBlindPos = gm.getBlindCoinPos();
        int smallBlindPos = gm.getSmallBlindPos();
        float[] bigPos = positions.get(BigBlindPos);
        float[] smallPos = positions.get(smallBlindPos);

        batch.draw(assets.getBigBlindCoin(),
            bigPos[0], bigPos[1], 16f, 16f);    //fick ändra size, var inte samma scale

        batch.draw(assets.getSmallBlindCoin(),
            smallPos[0], smallPos[1], 30f, 30f);
    }

    public void drawCurrentBet(Batch batch, GameModel gm) {
        String text = "Current bet: " + gm.getCurrentBet();
        assets.bigFont.draw(batch, text, 0f, 15f);
    }

    public void drawBalance(Batch batch, GameModel gm) {
        List<Player> players = gm.getPlayers();

        GlyphLayout layout = new GlyphLayout();

        for (int i = 0; i < players.size(); i++) {
            String text = "Chips:" + players.get(i).get_chipCount();
            layout.setText(assets.smallFont, text);

            float x = positions.get(i)[0];
            float centeredX = x + layout.width / 2f;
            assets.smallFont.draw(batch, text, centeredX, positions.get(i)[1] + 10);
        }
    }

    public void drawActions(SpriteBatch batch, GameModel gm){
        DrawActions actions = new DrawActions(batch, assets.smallFont);

        for (int i = 1; i < gm.getPlayers().size(); i++) {
            actions.draw(gm.getPlayers().get(i), positions.get(i)[0] + 30, positions.get(i)[1]);
        }
    }

    public void drawDebug(Batch batch, GameModel gm) {
        for (int i = 1; i < gm.getPlayers().size(); i++) {
            Player p = gm.getPlayers().get(i);
            String text = "Difficulty: " + p.getDifficulty() + "\nState: " + p.get_stateString();
            assets.smallFont.draw(batch, text, positions.get(i)[0] + 10, positions.get(i)[1] - 10);
        }
    }

    public void toggleDebug() {
        debug = !debug;
    }
}

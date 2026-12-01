package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;

import java.util.ArrayList;

public class DrawScreen {

    private Assets assets;

    public DrawScreen(Assets assets){

        this.assets = assets;
    }

    public void drawRiver(SpriteBatch batch, ArrayList<Card> cards) {

        float startX = 100f;
        float y = 77f;
        float cardHeight = 28f;
        float cardWidth = cardHeight * 20f / 28f;
        float spacing = 5f;

        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            float x = startX + i * (cardWidth + spacing);

            batch.draw(assets.getCard(card.getSuit(), card.translateRankToInt()), x, y, cardWidth, cardHeight);
        }
}

    public void drawHand(){

    }

    public void drawBackground(SpriteBatch batch, GameModel model){

        batch.draw(assets.getBackground(), 0, 0, 320f, 180f);

    }

    public void drawPot(){

    }

    public void drawPlayers(SpriteBatch batch, GameModel model){
        float startX = 100f;
        float y = 77f;
        float cardHeight = 28f;
        float cardWidth = cardHeight * 20f / 28f;
        float spacing = 5f;

        for (int i = 0; i < model.getPlayers().size(); i++) {
                
            float x = startX + i * (cardWidth + spacing);

            batch.draw(assets.getCard(card.getSuit(), card.translateRankToInt()), x, y, cardWidth, cardHeight);
        }

    }

    public void drawRaiseButton(){

    }

    public void drawCallButton(){

    }
    public void drawBalance(Batch batch, GameModel gm){
        ArrayList<float[]> positions = new ArrayList<>();
        positions.add(new float[]{125f, 25f});
        positions.add(new float[]{10f, 85f});
        positions.add(new float[]{35f, 125f});
        positions.add(new float[]{85f, 150f});
        positions.add(new float[]{165f, 150f});
        positions.add(new float[]{230f, 125f});
        positions.add(new float[]{250f, 85f});

        ArrayList<Player> players = gm.getPlayers();

        BitmapFont font = new BitmapFont();

        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        //font.setScale(10);

        for (int i = 0; i < players.size(); i++) {
            String text = "Chips:" + players.get(i).get_chipCount();
            font.draw(batch, text, positions.get(i)[0], positions.get(i)[1]);
        }
    }
    public void drawfoldbutton(){

    }


}

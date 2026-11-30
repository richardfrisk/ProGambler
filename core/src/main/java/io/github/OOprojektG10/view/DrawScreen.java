package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.OOprojektG10.model.Card;

import java.util.ArrayList;

public class DrawScreen {

    private Assets assets;

    public DrawScreen(Assets assets){

        this.assets = assets;
    }

    public void drawRiver(SpriteBatch batch, ArrayList<Card> cards) {

        float startX = 100f;
        float y = 57f;
        float cardHeight = 48f;
        float cardWidth = cardHeight * 32f / 48f;
        float spacing = 0.25f;

        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            float x = startX + i * (cardWidth + spacing);

            batch.draw(assets.getCard(card.getSuit(), card.translateRankToInt()), x, y, cardWidth, cardHeight);
        }
}

    public void drawHand(){

    }

    public void drawBackground(SpriteBatch batch){

        batch.draw(assets.getBackground(), 0, 0);

    }

    public void drawPot(){

    }

    public void drawPlayers(){

    }

    public void drawRaiseButton(){

    }

    public void drawCallButton(){

    }
    public void drawBalance(){

    }
    public void drawfoldbutton(){

    }


}

package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;

import java.util.ArrayList;

public class DrawScreen {

    ArrayList<float[]> positions = new ArrayList<>();

    private Assets assets;

    public DrawScreen(Assets assets){
        positions.add(new float[]{125f, 15f});
        positions.add(new float[]{-10f, 85f});
        positions.add(new float[]{15f, 125f});
        positions.add(new float[]{85f, 150f});
        positions.add(new float[]{165f, 150f});
        positions.add(new float[]{230f, 125f});
        positions.add(new float[]{250f, 85f});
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

        batch.draw(c1Texture, 125f - c1Texture.getRegionWidth(), 30f);
        batch.draw(c2Texture, 125f - c2Texture.getRegionWidth(), 30f);
    }

    public void drawBackground(SpriteBatch batch, GameModel model) {

        batch.draw(assets.getBackground(), 0, 0, 320f, 180f);

    }

    public void drawPot() {

    }

    public void drawPlayers(SpriteBatch batch, GameModel model) {

        for (int i = 1; i < model.getPlayers().size(); i++) {
            batch.draw(assets.getplayers(i - 1), positions.get(i)[0] + 20, positions.get(i)[1] + 10);

        }

    }

    public void drawRaiseButton(Batch batch) {
        TextButton raiseButton = new TextButton("Raise", assets.skin);

        raiseButton.setPosition(220f, 10f);
        raiseButton.setTransform(true);
        raiseButton.setScale(0.1f);

        raiseButton.draw(batch, 1f);
    }

    public void drawCallButton() {
    }

    public void drawPot(Batch batch, GameModel gm) {
        String text = "Pot: " + gm.getPot();
        assets.bigFont.draw(batch, text, 0f, 25f);
    }

    public void drawBalance(Batch batch, GameModel gm) {
        ArrayList<Player> players = gm.getPlayers();

        //font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        GlyphLayout layout = new GlyphLayout();

        for (int i = 0; i < players.size(); i++) {
            String text = "Chips:" + players.get(i).get_chipCount();
            layout.setText(assets.smallFont, text);

            float x = positions.get(i)[0];
            float centeredX = x + layout.width / 2f;
            assets.smallFont.draw(batch, text, centeredX, positions.get(i)[1]);
        }
    }


    public void drawfoldbutton(){

    }

    public void drawActions(SpriteBatch batch, GameModel gm){
        DrawActions actions = new DrawActions(batch, assets.smallFont);

        for (int i = 1; i < gm.getPlayers().size(); i++) {
            actions.draw(gm.getPlayers().get(i), positions.get(i)[0], positions.get(i)[1]);
        }
    }

}

package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;

import java.util.ArrayList;

import static com.badlogic.gdx.Input.Keys.BUTTON_Y;

public class DrawScreen {

    ArrayList<float[]> positions = new ArrayList<>();

    // These dimensions are in the 320 x 180 viewport's world units.  A taller
    // button gives the default font enough room above and below the label.
    public static final float BUTTON_WIDTH = 60f;
    public static final float BUTTON_HEIGHT = 20f;
    public static final float BUTTON_Y = 3f;

    // X-koordinater för respektive knapp.
    public static final float CALL_X = 55f;
    public static final float RAISE_X = 130f;
    public static final float FOLD_X = 205f;

    private Assets assets;

    public DrawScreen(Assets assets){
        positions.add(new float[]{125f, 30f});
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

        batch.draw(c1Texture, 90f - c1Texture.getRegionWidth()/2f, 30f);
        batch.draw(c2Texture, 90f + c2Texture.getRegionWidth()/2f, 30f);
    }

    public void drawBackground(SpriteBatch batch, GameModel model) {

        batch.draw(assets.getBackground(), 0, 0, 320f, 180f);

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

    // Ritar CALL, RAISE och FOLD.
    // clickedButton anger vilken knapp som ska visas i ljusare färg.
    public void drawButtonBackgrounds(ShapeRenderer shapes, int clickedButton) {

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // CALL: Ljusare grön när knappen trycks.
        if (clickedButton == 1) {
            shapes.setColor(0.35f, 0.85f, 0.50f, 1f);
        } else {
            shapes.setColor(0.15f, 0.55f, 0.30f, 1f);
        }

        shapes.rect(CALL_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);

        // RAISE: Ljusare orange när knappen trycks.
        if (clickedButton == 2) {
            shapes.setColor(1f, 0.70f, 0.30f, 1f);
        } else {
            shapes.setColor(0.75f, 0.45f, 0.10f, 1f);
        }

        shapes.rect(RAISE_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);

        // FOLD: Ljusare röd när knappen trycks.
        if (clickedButton == 3) {
            shapes.setColor(1f, 0.40f, 0.40f, 1f);
        } else {
            shapes.setColor(0.65f, 0.15f, 0.15f, 1f);
        }

        shapes.rect(FOLD_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);

        shapes.end();

    }

    public void drawButtonLabels(SpriteBatch batch) {
        drawCenteredButtonLabel(batch, "CALL", CALL_X);
        drawCenteredButtonLabel(batch, "RAISE", RAISE_X);
        drawCenteredButtonLabel(batch, "FOLD", FOLD_X);
    }

    private void drawCenteredButtonLabel(SpriteBatch batch, String text, float buttonX) {
        GlyphLayout layout = new GlyphLayout(assets.bigFont, text);
        float x = buttonX + (BUTTON_WIDTH - layout.width) / 2f;
        float y = BUTTON_Y + (BUTTON_HEIGHT + layout.height) / 2f;
        assets.bigFont.draw(batch, layout, x, y);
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

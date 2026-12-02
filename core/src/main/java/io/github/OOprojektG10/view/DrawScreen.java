
package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.*;

import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;

import java.util.ArrayList;

public class DrawScreen {

    ArrayList<float[]> positions = new ArrayList<>();

    private Assets assets;

    // Bestämmer knapparnas storlek och placering.
    public static final float BUTTON_WIDTH = 55f;
    public static final float BUTTON_HEIGHT = 14f;
    public static final float BUTTON_Y = 2f;

    // X-koordinater för respektive knapp.
    public static final float CALL_X = 65f;
    public static final float RAISE_X = 132f;
    public static final float FOLD_X = 199f;

    public DrawScreen(Assets assets) {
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

            batch.draw(
                assets.getCard(card.getSuit(), card.translateRankToInt()),
                x, y, cardWidth, cardHeight
            );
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

    public void drawPlayers(SpriteBatch batch, GameModel model) {

        for (int i = 1; i < model.getPlayers().size(); i++) {
            batch.draw(
                assets.getplayers(i - 1),
                positions.get(i)[0] + 20,
                positions.get(i)[1] + 10
            );
        }
    }

    // Ritar CALL, RAISE och FOLD.
    // clickedButton anger vilken knapp som ska visas i ljusare färg.
    public void drawButtons(
        ShapeRenderer shapes,
        SpriteBatch batch,
        int clickedButton
    ) {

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

        // Ritar knapptexterna ovanpå knapparna.
        batch.begin();

        assets.font.getData().setScale(0.7f);
        assets.font.setColor(Color.WHITE);

        assets.font.draw(batch, "CALL", CALL_X + 13f, BUTTON_Y + 10f);
        assets.font.draw(batch, "RAISE", RAISE_X + 10f, BUTTON_Y + 10f);
        assets.font.draw(batch, "FOLD", FOLD_X + 13f, BUTTON_Y + 10f);

        batch.end();

        // Återställer fontens färg och storlek.
        assets.font.setColor(Color.WHITE);
        assets.font.getData().setScale(0.5f);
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
     // ÄNDRING/NY FUNKTION
    // Visar vilken spelare som har turen.

    // Visar vilken spelare som har turen.
    public void drawTurnIndicator(Batch batch, GameModel gm) {

        int currentPlayer = gm.getCurrentPlayer();

        // Kontrollerar att spelarindexet är giltigt.
        if (currentPlayer < 0 || currentPlayer >= gm.getPlayers().size()) {
            return;
        }

        assets.font.getData().setScale(0.6f);
        assets.font.setColor(Color.GREEN);

        String text;
        float centerX;
        float y;

        if (currentPlayer == 0) {
            // Den mänskliga spelarens tur.
            text = "DIN TUR";
            centerX = 125f;
            y = 62f;

        } else {
            // En annan spelares tur.
            text = "DERAS TUR";

            // Hämtar spelarens position och bildstorlek.
            float playerX = positions.get(currentPlayer)[0] + 20f;
            float playerY = positions.get(currentPlayer)[1] + 10f;

            TextureRegion playerSprite = assets.getplayers(currentPlayer - 1);

            // Beräknar mitten av spelarbilden.
            centerX = playerX + playerSprite.getRegionWidth() / 2f;

            // Placerar texten ovanför spelarens avatar.
            y = playerY + playerSprite.getRegionHeight() + 3f;
        }

        // Beräknar textens bredd för att centrera den.
        GlyphLayout layout = new GlyphLayout();
        layout.setText(assets.font, text);

        // Hindrar texten från att hamna utanför skärmens kanter.
        float textX = centerX - layout.width / 2f;
        textX = Math.max(2f, Math.min(
            textX,
            ViewFloats.screenWidth - layout.width - 2f
        ));

        assets.font.draw(batch, text, textX, y);

        // Återställer fontens utseende.
        assets.font.setColor(Color.WHITE);
        assets.font.getData().setScale(0.5f);
    }
    public void drawActions(SpriteBatch batch, GameModel gm){
        DrawActions actions = new DrawActions(batch, assets.smallFont);

        for (int i = 1; i < gm.getPlayers().size(); i++) {
            actions.draw(gm.getPlayers().get(i), positions.get(i)[0], positions.get(i)[1]);
        }
    }

}

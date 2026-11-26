package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.GameModel;

public class DrawPanel {

    Assets assets = new Assets();
    //behöver nåt objekt att operera på som parameter?
    private SpriteBatch spritebatch;
    private Sprite sprite;
    private OrthographicCamera camera;
    private GameModel dealer;
    private Batch batch;
    private TextureRegion cardTexture;
    FitViewport viewport;

    public DrawPanel(GameModel model) {
        this.dealer = model;
    }

    public void create() {
        assets.load();
        spritebatch = new SpriteBatch();
        viewport = new FitViewport(8, 5);
        cardTexture = new TextureRegion(assets.loadSuit("spades", 8));
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }


    public void render() {

        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spritebatch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();

        spritebatch.draw(cardTexture, 0, 0);

        batch.end();


    }

    private void draw() {


        //for (Card c : dealer.getRiver()) {
        //spritebatch.draw(assets.getCardSprite(c.getSuit(), c.translateRankToInt()));
    }


    public void dispose() {

        //texture = sprite.getTexture();
        //texture.dispose();

        //batch.dispose();


    }
}

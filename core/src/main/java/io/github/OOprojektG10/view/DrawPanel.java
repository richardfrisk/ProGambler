package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.OOprojektG10.model.GameModel;

public class DrawPanel {
    private Assets assets;
    private DrawScreen screen;
    private SpriteBatch spritebatch;
    private GameModel dealer;
    private ViewFloats viewFloats;

    FitViewport viewport;


    public DrawPanel(GameModel model) {
        this.dealer = model;
        //dealer.testView();
    }
    public void create() {
        spritebatch = new SpriteBatch();
        viewport = new FitViewport(320f, 180f);
        assets = new Assets();
        assets.load();

        screen = new DrawScreen(assets);


    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);

    }


    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        spritebatch.setProjectionMatrix(viewport.getCamera().combined);

        spritebatch.begin();

        screen.drawBackground(spritebatch, dealer);
        screen.drawRiver(spritebatch, dealer.getRiver());
        screen.drawHand(spritebatch, dealer);
        screen.drawPlayers(spritebatch, dealer);

        screen.drawBalance(spritebatch, dealer);
        screen.drawPot(spritebatch, dealer);
        screen.drawActions(spritebatch, dealer);

        screen.drawRaiseButton(spritebatch);

        spritebatch.end();

    }

    public void dispose() {

        assets.dispose();
        spritebatch.dispose();


    }
}

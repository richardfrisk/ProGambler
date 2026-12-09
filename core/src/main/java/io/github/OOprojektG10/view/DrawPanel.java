package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.GameModel;

public class DrawPanel {
    private Assets assets;
    private DrawScreen screen;
    private SpriteBatch spritebatch;
    private Stage stage;
    private GameModel dealer;
    private GameController controller;
    private ViewFloats viewFloats;

    FitViewport viewport;


    public DrawPanel(GameModel model, GameController controller) {
        this.dealer = model;
        this.controller = controller;
        //dealer.testView();
    }
    public void create() {
        spritebatch = new SpriteBatch();
        viewport = new FitViewport(320f, 180f);
        stage = new Stage(viewport);
        controller.addButtonsTo(stage);
        Gdx.input.setInputProcessor(stage);
        assets = new Assets();
        assets.load();

        screen = new DrawScreen(assets);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
        stage.getViewport().update(width, height, true);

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
        screen.drawCurrentBet(spritebatch, dealer);
        screen.drawActions(spritebatch, dealer);

        screen.drawBlinds(spritebatch, dealer);
        screen.drawDebug(spritebatch, dealer);
        screen.drawCurrPlayer(spritebatch, dealer);

        controller.updateSlider();
        controller.drawRaiseAmount(spritebatch);


        spritebatch.end();

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

    }

    public void dispose() {

        assets.dispose();
        spritebatch.dispose();
        stage.dispose();


    }
}

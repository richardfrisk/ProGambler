
package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.GameController;

public class DrawPanel {

    private Assets assets;
    private TableView table;
    private DrawScreen screen;
    private SpriteBatch spritebatch;
    private GameModel dealer;

    // ÄNDRING 1: Referens till GameController.
    private GameController controller;

    FitViewport viewport;

    // ändring 2: Konstruktorn tar nu emot både Model och Controller.
    public DrawPanel(GameModel model, GameController controller) {
        this.dealer = model;
        this.controller = controller;
    }

    public void create() {
        spritebatch = new SpriteBatch();
        viewport = new FitViewport(320f, 180f);
        assets = new Assets();
        assets.load();

        screen = new DrawScreen(assets);
        table = new TableView(assets);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void render() {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        spritebatch.setProjectionMatrix(viewport.getCamera().combined);

        spritebatch.begin();

        table.draw(spritebatch, dealer);
        screen.drawRiver(spritebatch, dealer.getRiver());

        spritebatch.end();
    }

    public void dispose() {
        assets.dispose();
        spritebatch.dispose();
    }
}

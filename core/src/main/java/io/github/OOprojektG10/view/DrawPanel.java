package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.view.screens.DrawEndScreen;
import io.github.OOprojektG10.view.screens.DrawGameScreen;
import io.github.OOprojektG10.view.screens.DrawMainMenu;

public class DrawPanel {
    private Assets assets;

    private IScreen screen;

    private SpriteBatch spritebatch;
    private Stage stage;
    private GameModel dealer;
    private GameController controller;

    private ViewFloats viewFloats;

    private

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

        //gameScreen = new DrawGameScreen(assets, dealer);
        screen = new DrawMainMenu();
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

        tempController();

        screen.drawEverything(spritebatch);
        //mainMenu.drawEverything(spritebatch);

        spritebatch.end();

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

    }

    private void tempController() {

        controller.updateSlider();
        controller.drawRaiseAmount(spritebatch);
    }

    private void setScreen(IScreen screen) {
        this.screen = screen;
    }

    public void dispose() {

        assets.dispose();
        spritebatch.dispose();
        stage.dispose();


    }
}

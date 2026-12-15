package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.OOprojektG10.controller.EndGameController;
import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.controller.IController;
import io.github.OOprojektG10.controller.MainMenuController;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import io.github.OOprojektG10.view.screens.DrawGameScreen;
import io.github.OOprojektG10.view.screens.DrawMainMenu;

import java.util.function.IntConsumer;

public class DrawPanel {
    private Assets assets;

    private IScreen screen;
    private IController controller;
    IntConsumer onStart;

    private SpriteBatch spritebatch;
    private Stage stage;
    private GameModel dealer;
    //private GameController gameController;

    private FitViewport viewport;

    private String difficulty;


    public DrawPanel(IntConsumer onStart) {
        this.onStart = onStart;
        //dealer.testView();
    }
    public void create() {
        spritebatch = new SpriteBatch();
        viewport = new FitViewport(ViewFloats.screenWidth, ViewFloats.screenHeight);
        stage = new Stage(viewport);
        changeScreenButtonsTo(new MainMenuController(onStart));
        Gdx.input.setInputProcessor(stage);
        assets = new Assets();
        assets.load();

        //gameScreen = new DrawGameScreen(assets, dealer);
        screen = new DrawMainMenu(assets);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
        stage.getViewport().update(width, height, true);

    }


    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        spritebatch.setProjectionMatrix(viewport.getCamera().combined);

        if (dealer != null && dealer.isGameOver() && !(controller instanceof EndGameController)){
            changeScreenButtonsTo(new EndGameController(onStart));
        }

        spritebatch.begin();

        controller.update(spritebatch);

        screen.drawEverything(spritebatch);
        //mainMenu.drawEverything(spritebatch);

        if (controller instanceof GameController) {
            drawDebug();
        }

        spritebatch.end();

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

    }

    public void changeScreenButtonsTo(IController controller){
        this.controller = controller;
        stage.clear();
        controller.addButtonsTo(stage);
    }

    private void setScreen(IScreen screen) {
        this.screen = screen;
    }

    public void dispose() {

        assets.dispose();
        spritebatch.dispose();
        stage.dispose();


    }

    public void drawDebug(){
        assets.smallFont.draw(spritebatch, getDifficulty(), 0, 40);
    }

    public void startGame(GameModel gm) {
        this.dealer = gm;
        GameController gameController = new GameController(dealer, new BettingManager(dealer));
        gameController.create();
        gameController.setDifficulty(getDifficulty());

        setScreen(new DrawGameScreen(assets, dealer));
        changeScreenButtonsTo(gameController);
    }

    public String getDifficulty() {
        return controller.getDifficulty();
    }
}

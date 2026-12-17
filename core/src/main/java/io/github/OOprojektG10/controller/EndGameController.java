package io.github.OOprojektG10.controller;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.ViewFloats;


public class EndGameController implements IController{

    TextButton endGameButton;

    Runnable onBackToMenu;

    String difficulty;

    public EndGameController(Runnable onBackToMenu) {
        this.onBackToMenu = onBackToMenu;
        create();
    }

    public void create() {
        Assets assets = new Assets();
        assets.load();

        this.endGameButton = new TextButton("Main Menu", assets.skin);
        endGameButton.setTransform(true);
        endGameButton.setScale(ControllerFloats.menuButtonScale);
        endGameButton.setPosition(
            (ViewFloats.screenWidth - endGameButton.getWidth() * endGameButton.getScaleX()) / 2,
            ViewFloats.screenHeight - 120);

        endGameButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onBackToMenu.run();
            }
        });

    }
    public void addButtonsTo(Stage stage) {

        stage.addActor(endGameButton);
    }

    @Override
    public void update(Batch batch){

    }

    @Override
    public String getDifficulty() {
        return difficulty;
    }

    @Override
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }


}




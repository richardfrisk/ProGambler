package io.github.OOprojektG10.controller;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.ViewFloats;

import java.util.function.IntConsumer;

public class EndGameController implements IController{

    private Assets assets;

    TextButton endGameButton;

    IntConsumer onStart;

    String difficulty;

    public EndGameController(IntConsumer onStart) {
        this.onStart = onStart;
        create();
    }

    public void create() {
        assets = new Assets();
        assets.load();

        this.endGameButton = new TextButton("Start new Game", assets.skin);
        endGameButton.setTransform(true);
        endGameButton.setScale(0.4f);
        endGameButton.setPosition(
            (ViewFloats.screenWidth - endGameButton.getWidth() * endGameButton.getScaleX()) / 2,
            ViewFloats.screenHeight - 120);

        endGameButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onStart.accept(6);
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




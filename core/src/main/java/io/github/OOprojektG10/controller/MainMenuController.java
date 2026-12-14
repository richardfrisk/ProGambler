package io.github.OOprojektG10.controller;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.ViewFloats;

public class MainMenuController implements IController{
    private Assets assets;

    TextButton startGameButton;


    public MainMenuController() {
        create();
    }

    public void create() {
        assets = new Assets();
        assets.load();

        this.startGameButton = new TextButton("Start Game", assets.skin);
        startGameButton.setTransform(true);
        startGameButton.setScale(0.4f);
        startGameButton.setPosition(
            (ViewFloats.screenWidth - startGameButton.getWidth() * startGameButton.getScaleX()) / 2,
            ViewFloats.screenHeight - 30);

        startGameButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {

            }
        });


    }
    public void addButtonsTo(Stage stage) {
        stage.addActor(startGameButton);
    }

    @Override
    public void update(Batch batch){

    }
}

package io.github.OOprojektG10.controller;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.ViewFloats;

public class MainMenuController implements IController{
    private Assets assets;

    TextButton startGameButton;

    ButtonGroup<CheckBox> difficultyButtons;

    Runnable onStart;
    String difficulty;


    public MainMenuController(Runnable onStart) {
        this.onStart = onStart;
        create();
        setDifficulty(getDifficulty());
    }

    public void create() {
        assets = new Assets();
        assets.load();

        this.startGameButton = new TextButton("Start Game", assets.skin);

        startGameButton.setTransform(true);
        startGameButton.setScale(0.4f);
        startGameButton.setPosition(
            (ViewFloats.screenWidth - startGameButton.getWidth() * startGameButton.getScaleX()) / 2,
            ViewFloats.screenHeight - 60);

        startGameButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onStart.run();
            }
        });




        difficultyButtons = new ButtonGroup<>();
        initializeRadioButtons();
        difficultyButtons.setMaxCheckCount(1);
        difficultyButtons.setMinCheckCount(1); // Keep one option selected
        difficultyButtons.setChecked(difficultyButtons.getButtons().get(1).getName());
    }

    private void initializeRadioButtons(){
        CheckBox easy = new CheckBox("Easy", assets.skin);
        CheckBox medium = new CheckBox("Medium", assets.skin);
        CheckBox hard = new CheckBox("Hard", assets.skin);

        easy.setTransform(true);
        medium.setTransform(true);
        hard.setTransform(true);

        easy.setScale(0.4f);
        medium.setScale(0.4f);
        hard.setScale(0.4f);

        easy.setName("Easy");
        medium.setName("Medium");
        hard.setName("Hard");

        float x = (ViewFloats.screenWidth - medium.getWidth() * medium.getScaleX()) / 2;
        float y = ViewFloats.screenHeight - 80;

        easy.setPosition(x - 50, y);
        medium.setPosition(x, y);
        hard.setPosition(x + 65, y);

        difficultyButtons.add(easy, medium, hard);
    }

    public void addButtonsTo(Stage stage) {
        stage.addActor(startGameButton);
        for (CheckBox b : difficultyButtons.getButtons()) {
            stage.addActor(b);
        }
    }

    @Override
    public String getDifficulty() {
        return difficultyButtons.getChecked().getName();
    }

    @Override
    public void setDifficulty(String string) {
        this.difficulty = string;
    }

    @Override
    public void update(Batch batch){

    }
}

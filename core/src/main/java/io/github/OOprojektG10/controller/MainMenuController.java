package io.github.OOprojektG10.controller;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.ViewFloats;

import java.util.function.IntConsumer;

public class MainMenuController implements IController{
    private Assets assets;

    TextButton startGameButton;
    TextButton quitButton;
    ButtonGroup<CheckBox> difficultyButtons;
    Slider playerCount;

    IntConsumer onStart;
    String difficulty;


    public MainMenuController(IntConsumer onStart) {
        this.onStart = onStart;
        create();
        setDifficulty(getDifficulty());
    }

    public void create() {
        assets = new Assets();
        assets.load();

        this.startGameButton = new TextButton("Start Game", assets.skin);

        startGameButton.setTransform(true);
        startGameButton.setScale(ControllerFloats.menuButtonScale);
        startGameButton.setPosition(
            (ViewFloats.screenWidth - startGameButton.getWidth() * startGameButton.getScaleX()) / 2,
            ViewFloats.screenHeight - 60);

        startGameButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onStart.accept(Math.round(playerCount.getValue()));
            }
        });


        playerCount = new Slider(2,6,1, false, assets.skin);
        Slider.SliderStyle style = new Slider.SliderStyle(playerCount.getStyle());
        style.background = assets.skin.newDrawable("progressbar", 0f, 0f, 0f, 0.2f);
        style.background.setMinHeight(6f);
        style.knob.setMinSize(10f, 9f);

        playerCount.setStyle(style);
        playerCount.setSize(ControllerFloats.playerSliderWidth, ControllerFloats.playerSliderHeight);
        playerCount.setPosition((ViewFloats.screenWidth - playerCount.getWidth() * playerCount.getScaleX()) / 2,
            ViewFloats.screenHeight - 120);


        difficultyButtons = new ButtonGroup<>();
        initializeRadioButtons();
        difficultyButtons.setMaxCheckCount(1);
        difficultyButtons.setMinCheckCount(1); // Keep one option selected
        difficultyButtons.setChecked(difficultyButtons.getButtons().get(1).getName());

        this.quitButton = new TextButton("Exit", assets.skin);

        quitButton.setTransform(true);
        quitButton.setScale(ControllerFloats.menuButtonScale);
        quitButton.setPosition(
            (ViewFloats.screenWidth - quitButton.getWidth() * quitButton.getScaleX()) / 2,
            playerCount.getY() - 40);

        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.exit(0);
            }
        });
    }

    private void initializeRadioButtons(){
        CheckBox easy = new CheckBox("Easy", assets.skin);
        CheckBox medium = new CheckBox("Medium", assets.skin);
        CheckBox hard = new CheckBox("Hard", assets.skin);

        easy.setTransform(true);
        medium.setTransform(true);
        hard.setTransform(true);

        easy.setScale(ControllerFloats.menuButtonScale);
        medium.setScale(ControllerFloats.menuButtonScale);
        hard.setScale(ControllerFloats.menuButtonScale);

        easy.setName("Easy");
        medium.setName("Medium");
        hard.setName("Hard");

        float x = (ViewFloats.screenWidth - medium.getWidth() * medium.getScaleX()) / 2;
        float y = (startGameButton.getY() + playerCount.getY()) / 2;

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
        stage.addActor(playerCount);
        stage.addActor(quitButton);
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
        String text = "Opponents: " + Math.round(playerCount.getValue());
        assets.smallFont.draw(batch, text,
            playerCount.getX() + 30,
            playerCount.getY() + 12);
    }
}

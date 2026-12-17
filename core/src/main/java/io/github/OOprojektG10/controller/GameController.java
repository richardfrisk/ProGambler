package io.github.OOprojektG10.controller;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import io.github.OOprojektG10.view.Assets;

public class GameController implements IController {

    private final GameModel model;
    private final BettingManager bettingManager;
    private Assets assets;

    TextButton raiseButton;
    TextButton callButton;
    TextButton foldButton;
    TextButton allInButton;

    TextButton cheatSheetButton;
    Image cheatSheetImage;

    Slider raiseAmountSlider;

    private String difficulty;

    public GameController(GameModel model, BettingManager bettingManager) {
        this.model = model;
        this.bettingManager = bettingManager;

        // model.addObserver(this); // Förutsätter att gamemodell implementerar addObserver
    }

    public void create() {
        assets = new Assets();
        assets.load();

        this.raiseButton = new TextButton("Raise", assets.skin);
        this.callButton = new TextButton("Call", assets.skin);
        this.foldButton = new TextButton("Fold", assets.skin);
        this.allInButton = new TextButton("All in", assets.skin);

        this.cheatSheetImage = new Image(assets.getCheatSheet());
        this.cheatSheetButton = new TextButton("Cheat Sheet", assets.skin);


        this.raiseAmountSlider = new Slider(0,0,1, false, assets.skin);
        updateSlider();


        raiseButton.setPosition(ControllerFloats.raiseButtonX, ControllerFloats.raiseButtonY);
        raiseButton.setTransform(true);
        raiseButton.setScale(ControllerFloats.gameButtonScale);

        callButton.setPosition(ControllerFloats.callButtonX + raiseButton.getMaxWidth(), ControllerFloats.callButtonY);
        callButton.setTransform(true);
        callButton.setScale(ControllerFloats.gameButtonScale);

        foldButton.setPosition(ControllerFloats.foldButtonX, ControllerFloats.foldButtonY);
        foldButton.setTransform(true);
        foldButton.setScale(ControllerFloats.gameButtonScale);

        allInButton.setPosition(ControllerFloats.allInButtonX, ControllerFloats.allInButtonY);
        allInButton.setTransform(true);
        allInButton.setScale(ControllerFloats.gameButtonScale);

        cheatSheetButton.setPosition(ControllerFloats.cheatSheetButtonX, ControllerFloats.cheatSheetButtonY);
        cheatSheetButton.setTransform(true);
        cheatSheetButton.setScale(ControllerFloats.gameButtonScale);

        cheatSheetImage.setPosition(ControllerFloats.cheatSheetImageX, ControllerFloats.cheatSheetImageY);
        cheatSheetImage.setSize(ControllerFloats.cheatSheetWidth, ControllerFloats.cheatSheetHeight);
        cheatSheetImage.setVisible(false);

        Slider.SliderStyle style = new Slider.SliderStyle(raiseAmountSlider.getStyle());
        style.background = assets.skin.newDrawable("progressbar", 0f, 0f, 0f, 0.5f);
        style.background.setMinHeight(6f);
        style.knob.setMinSize(10f, 10f);

        raiseAmountSlider.setStyle(style);
        raiseAmountSlider.setSize(ControllerFloats.raiseSliderWidth, ControllerFloats.raiseSliderHeight);
        raiseAmountSlider.setPosition(ControllerFloats.raiseSliderX, ControllerFloats.raiseSliderY);


        raiseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (raiseButton.isDisabled()){
                    return;
                }
                playerRaises(Math.round(raiseAmountSlider.getValue()));
            }
        });

        callButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                playerCalls();
            }
        });
        foldButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                playerFolds();
            }
        });
        allInButton.addListener(new ClickListener() {
            @Override
                public void clicked(InputEvent event, float x, float y){
                if (allInButton.isDisabled()){
                    return;
                }
                playerAllIn();
            }
        });
        cheatSheetButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                cheatSheetMenu();
            }
        });

    }

    public void cheatSheetMenu(){
        cheatSheetImage.setVisible(!cheatSheetImage.isVisible());
    }



    public void updateSlider(){
        Player currUser = model.getPlayers().getFirst();
        boolean currTurn = currUser == getCurrentPlayer();

        int minBet = Math.max(model.getBigBlind() * 2, model.getCurrentBet() * 2);
        int maxBet = currUser.get_chipCount() + currUser.contribution;

        if (maxBet < minBet && maxBet > model.getCurrentBet()){
            minBet = maxBet;
        }

        boolean canUserRaise = currTurn && maxBet > model.getCurrentBet();

        if (canUserRaise){
            raiseAmountSlider.setRange(minBet, maxBet);
        }
        else{
            raiseAmountSlider.setRange(0, 0);
        }
        raiseAmountSlider.setDisabled(!canUserRaise);
        raiseButton.setDisabled(!canUserRaise);
        allInButton.setDisabled(!canUserRaise);
    }

    public void drawRaiseAmount(Batch batch) {
        String text = "" + Math.round(raiseAmountSlider.getValue());// - model.getPlayers().get(0).contribution);
        assets.smallFont.draw(batch, text, raiseAmountSlider.getX(), raiseAmountSlider.getY() + 16);
    }

    private Player getCurrentPlayer() {
        if (model.getPlayers().isEmpty()) {
            return null;
        }

        int index = model.getCurrentPlayer();

        if (index < 0 || index >= model.getPlayers().size()) {
            return null;
        }

        Player player = model.getPlayers().get(index);

        if (!player.get_stateString().equals("Unplayed")) {
            return null;
        }

        return player;
    }

    public void playerCalls() {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }
        if (model.getPlayers().getFirst() != getCurrentPlayer()){
            return;}
        // Om spelaren inte behöver betala något ska den checka.
        Move action = player.contribution == model.getCurrentBet()
            ? Move.CHECK
            : Move.CALL;

        bettingManager.act(player, action, 0);
    }

    public void playerRaises(int amount) {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }
        if (model.getPlayers().getFirst() != getCurrentPlayer()){
            return;}
        if (amount <= model.getCurrentBet()) {
            return;
        }

        bettingManager.act(player, Move.RAISE, amount);
    }

    public void playerAllIn(){
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }
        if (model.getPlayers().getFirst() != getCurrentPlayer()){
            return;}

        bettingManager.act(player, Move.ALLIN, 0);
    }

    public void playerFolds() {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }
        if (model.getPlayers().getFirst() != getCurrentPlayer()){
            return;}
        bettingManager.act(player, Move.FOLD, 0);
    }

    @Override
    public void addButtonsTo(Stage stage) {
        stage.addActor(raiseButton);
        stage.addActor(callButton);
        stage.addActor(foldButton);
        stage.addActor(raiseAmountSlider);
        stage.addActor(allInButton);
        stage.addActor(cheatSheetButton);
        stage.addActor(cheatSheetImage);
    }

    @Override
    public void update(Batch batch){
        updateSlider();
        drawRaiseAmount(batch);
    }

    @Override
    public String getDifficulty(){
        return difficulty;
    }

    @Override
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}

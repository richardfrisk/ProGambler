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


        raiseButton.setPosition(200f, 10f);
        raiseButton.setTransform(true);
        raiseButton.setScale(0.3f);

        callButton.setPosition(242f + raiseButton.getMaxWidth(), 10f);
        callButton.setTransform(true);
        callButton.setScale(0.3f);

        foldButton.setPosition(273f, 10f);
        foldButton.setTransform(true);
        foldButton.setScale(0.3f);

        allInButton.setPosition(242f, 25f);
        allInButton.setTransform(true);
        allInButton.setScale(0.3f);

        cheatSheetButton.setPosition(242f, 165);
        cheatSheetButton.setTransform(true);
        cheatSheetButton.setScale(0.3f);

        cheatSheetImage.setPosition(260f, 90);
        //bredd blir höjd x 0.869 (jag rita inte bilden så lite skumma förhållanden)
        cheatSheetImage.setSize(58.223f, 70);
        cheatSheetImage.setVisible(false);

        Slider.SliderStyle style = new Slider.SliderStyle(raiseAmountSlider.getStyle());
        style.background = assets.skin.newDrawable("progressbar", 0f, 0f, 0f, 0.5f);
        style.background.setMinHeight(6f);
        style.knob.setMinSize(10f, 10f);

        raiseAmountSlider.setStyle(style);
        raiseAmountSlider.setSize(32f, 10f);
        raiseAmountSlider.setPosition(206f, 20f);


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
        Player currUser = model.getPlayers().get(0);
        boolean currTurn = currUser == getCurrentPlayer();

        int minBet = Math.max(model.getBigBlind() * 2, model.getCurrentBet() * 2);
        int maxBet = currUser.get_chipCount() + currUser.contribution;

        //om du ej har råd att höja och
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
    }

    public void drawRaiseAmount(Batch batch) {
        String text = "Raise amount: \n" + Math.round(raiseAmountSlider.getValue());
        assets.smallFont.draw(batch, text, 200f, 45f);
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
        if (model.getPlayers().get(0) != getCurrentPlayer()){
            return;}
        // Om spelaren inte behöver betala något ska den checka.
        Move action = player.contribution == model.getCurrentBet()
            ? Move.CHECK
            : Move.CALL;

        bettingManager.act(player, action, 0);

        //onGameUpdated(GameEvent.PLAYER_CALLED);
    }

    public void playerRaises(int amount) {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }
        if (model.getPlayers().get(0) != getCurrentPlayer()){
            return;}
        if (amount <= model.getCurrentBet()) {
            return;
        }

        bettingManager.act(player, Move.RAISE, amount);


        //onGameUpdated(GameEvent.PLAYER_RAISED);
    }

    public void playerAllIn(){
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }
        if (model.getPlayers().get(0) != getCurrentPlayer()){
            return;}

        bettingManager.act(player, Move.ALLIN, 0);
        //onGameUpdated(GameEvent.PLAYER_ALLIN);
    }

    public void playerFolds() {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }
        if (model.getPlayers().get(0) != getCurrentPlayer()){
            return;}
        bettingManager.act(player, Move.FOLD, 0);

        //onGameUpdated(GameEvent.PLAYER_FOLDED);
    }

/*
    @Override      // DENNA SWITCH SATSEN SKA UPPDATERA GAMEVIEW SENARE ÄR TANKEN
    public void onGameUpdated(GameEvent event) {
        switch (event){
            case PLAYER_RAISED:
                System.out.println("Spelare raisar");
                break;

            case PLAYER_CALLED:
                System.out.println("Spelare callar");
                break;

            case PLAYER_FOLDED:
                System.out.println("Spelare foldar");
                break;

            case PLAYER_ALLIN:
                System.out.println("Spelare gick ALLIN");
                break;

            case GAME_ENDED:
                System.out.println("Spelet är över");
                break;

            case ROUND_CHANGED:
                System.out.println("Ny runda");
                break;
        }

    }

 */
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
}

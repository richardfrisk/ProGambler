package io.github.OOprojektG10.controller;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.DrawScreen;

public class GameController implements GameObserver {

    private GameModel model;
    private Assets assets;

    TextButton raiseButton;
    TextButton callButton;
    TextButton foldButton;

    Slider raiseAmountSlider;
    private int lastRaisePlayerIndex = -1;
    private int lastRaiseStreet = -1;
    private int lastRaiseCurrentBet = Integer.MIN_VALUE;
    private int lastRaiseMinimum = Integer.MIN_VALUE;
    private int lastRaiseMaximum = Integer.MIN_VALUE;
    private boolean raiseAvailable;


    public GameController(GameModel model) {
        this.model = model;


        // model.addObserver(this); // Förutsätter att gamemodell implementerar addObserver
    }

    public void create() {
        assets = new Assets();
        assets.load();

        this.raiseButton = new TextButton("Raise", assets.skin);
        this.callButton = new TextButton("Call", assets.skin);
        this.foldButton = new TextButton("Fold", assets.skin);

<<<<<<< Updated upstream
        if (model.getCurrentBet() * 2 < model.getPlayers().get(0).get_chipCount()) {
            this.raiseAmountSlider = new Slider(model.getCurrentBet() * 2,
                model.getPlayers().get(0).get_chipCount(),
                10, false, assets.skin);
        } else {
            this.raiseAmountSlider = new Slider(0,
                model.getPlayers().get(0).get_chipCount(),
                10, false, assets.skin);
        }

=======
        this.raiseAmountSlider = new Slider(0, 0, 10, false, assets.skin);
>>>>>>> Stashed changes

        raiseButton.setPosition(200f, 10f);
        raiseButton.setTransform(true);
        raiseButton.setScale(0.2f);

        callButton.setPosition(240f + raiseButton.getMaxWidth(), 10f);
        callButton.setTransform(true);
        callButton.setScale(0.2f);

        foldButton.setPosition(273f, 10f);
        foldButton.setTransform(true);
        foldButton.setScale(0.2f);

        Slider.SliderStyle style = new Slider.SliderStyle(raiseAmountSlider.getStyle());
        style.background = assets.skin.newDrawable("white", 0f, 0f, 0f, 0.5f);
        style.background.setMinHeight(6f);
        style.knob.setMinSize(10f, 10f);

        raiseAmountSlider.setStyle(style);
        raiseAmountSlider.setSize(36f, 10f);
        raiseAmountSlider.setPosition(200f, 31f);
        updateRaiseSlider();


        raiseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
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

    }

    public void drawRaiseAmount(Batch batch) {
        updateRaiseSlider();
        String text = raiseAvailable
            ? "Raise amount: " + Math.round(raiseAmountSlider.getValue())
            : "Raise unavailable";
        assets.smallFont.draw(batch, text, 200f, 47f);
    }

    private void updateRaiseSlider() {
        Player player = getCurrentPlayer();
        if (player == null) {
            disableRaiseSlider();
            return;
        }

        int currentPlayerIndex = model.getCurrentPlayer();
        int street = model.getRiver().size();
        int currentBet = model.getCurrentBet();
        int minRaise = Math.max(currentBet, model.getBigBlind()) * 2;
        int maxRaise = player.get_chipCount() + player.contribution;

        if (maxRaise < minRaise) {
            disableRaiseSlider();
            return;
        }

        boolean shouldReset = currentPlayerIndex != lastRaisePlayerIndex
            || street != lastRaiseStreet
            || currentBet != lastRaiseCurrentBet
            || minRaise != lastRaiseMinimum
            || maxRaise != lastRaiseMaximum;

        if (shouldReset) {
            raiseAmountSlider.setRange(minRaise, maxRaise);
            raiseAmountSlider.setValue(minRaise);
            lastRaisePlayerIndex = currentPlayerIndex;
            lastRaiseStreet = street;
            lastRaiseCurrentBet = currentBet;
            lastRaiseMinimum = minRaise;
            lastRaiseMaximum = maxRaise;
        }

        raiseAvailable = true;
        raiseAmountSlider.setDisabled(false);
        raiseButton.setDisabled(false);
    }

    private void disableRaiseSlider() {
        raiseAmountSlider.setRange(0, 0);
        raiseAmountSlider.setValue(0);
        raiseAmountSlider.setDisabled(true);
        raiseButton.setDisabled(true);
        raiseAvailable = false;
        lastRaisePlayerIndex = -1;
        lastRaiseStreet = -1;
        lastRaiseCurrentBet = Integer.MIN_VALUE;
        lastRaiseMinimum = Integer.MIN_VALUE;
        lastRaiseMaximum = Integer.MIN_VALUE;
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

        if (player instanceof Bot) {
            return null;
        }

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

        // Om spelaren inte behöver betala något ska den checka.
        Move action = player.contribution == model.getCurrentBet()
            ? Move.CHECK
            : Move.CALL;

        model.act(player, action, 0);

        onGameUpdated(GameEvent.PLAYER_CALLED);
    }

    public void playerRaises(int amount) {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }

        int minRaise = Math.max(model.getCurrentBet(), model.getBigBlind()) * 2;
        int maxRaise = player.get_chipCount() + player.contribution;
        if (amount < minRaise || amount > maxRaise) {
            throw new IllegalArgumentException("Raise must be between "
                + minRaise + " and " + maxRaise);
        }

        model.act(player, Move.RAISE, amount);

        onGameUpdated(GameEvent.PLAYER_RAISED);
    }

    public void playerFolds() {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }

        model.act(player, Move.FOLD, 0);

        onGameUpdated(GameEvent.PLAYER_FOLDED);
    }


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

            case GAME_ENDED:
                System.out.println("Spelet är över");
                break;

            case ROUND_CHANGED:
                System.out.println("Ny runda");
                break;
        }

    }

    public void addButtonsTo(Stage stage) {
        stage.addActor(raiseButton);
        stage.addActor(callButton);
        stage.addActor(foldButton);
        stage.addActor(raiseAmountSlider);
    }
}

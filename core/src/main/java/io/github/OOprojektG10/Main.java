package io.github.OOprojektG10;

import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.controller.IController;
import io.github.OOprojektG10.controller.MainMenuController;
import io.github.OOprojektG10.model.*;
import com.badlogic.gdx.ApplicationAdapter;
import io.github.OOprojektG10.model.botstates.Advanced;import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import io.github.OOprojektG10.model.botstates.Easy;
import io.github.OOprojektG10.model.botstates.Advanced;
import io.github.OOprojektG10.view.DrawPanel;

import java.util.ArrayList;
import java.util.List;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    DrawPanel draw = new DrawPanel(this::startGame);
    ArrayList<Difficulty> dif;

    @Override
    public void create() {
        draw.create();
    }

    public void startGame() {
        createBotList();
        GameModel model = new GameModel(1000, new Deck(), dif, 10);
        BettingManager bMan = new BettingManager(model);
        draw.startGame(model);
    }

    public void resize(int width, int height) {
        draw.resize(width, height);
    }

    @Override
    public void render() {draw.render();}

    @Override
    public void dispose() {draw.dispose();}

    private void createBotList() {
        switch (draw.getDifficulty()) {
            case "Easy" -> {
                dif = new ArrayList<>(List.of(
                    Difficulty.Easy, Difficulty.Easy, Difficulty.Easy, Difficulty.Easy, Difficulty.Easy, Difficulty.Easy
                ));
            }
            case "Medium" -> {
                dif = new ArrayList<>(List.of(
                    Difficulty.Easy, Difficulty.Easy, Difficulty.Medium, Difficulty.Medium, Difficulty.Hard, Difficulty.Hard
                ));
            }
            case "Hard" -> {
                dif = new ArrayList<>(List.of(
                    Difficulty.Medium, Difficulty.Hard, Difficulty.Hard, Difficulty.Hard, Difficulty.Expert, Difficulty.Expert
                ));
            }
        }
    }
}

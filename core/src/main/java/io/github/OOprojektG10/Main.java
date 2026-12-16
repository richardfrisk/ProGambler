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
import java.util.Random;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    DrawPanel draw = new DrawPanel(this::startGame);
    ArrayList<Difficulty> dif = new ArrayList<>();

    @Override
    public void create() {
        draw.create();
    }

    public void startGame(int playerCount) {
        createBotList(playerCount);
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

    private void createBotList(int playerCount) {
        dif.clear(); //då nytt spel startas så tar man bort settings för bottar så man kan byta
        ArrayList<Difficulty> easyDif = new ArrayList<>(List.of(
            Difficulty.Easy, Difficulty.Easy, Difficulty.Easy, Difficulty.Easy, Difficulty.Easy, Difficulty.Easy
        ));;
        ArrayList<Difficulty> mediumDif = new ArrayList<>(List.of(
            Difficulty.Easy, Difficulty.Easy, Difficulty.Medium, Difficulty.Medium, Difficulty.Hard, Difficulty.Hard
        ));;
        ArrayList<Difficulty> hardDif = new ArrayList<>(List.of(
            Difficulty.Medium, Difficulty.Hard, Difficulty.Hard, Difficulty.Hard, Difficulty.Expert, Difficulty.Expert
        ));;

        switch (draw.getDifficulty()) {
            case "Easy" -> {
                for (int i = 0; i < playerCount; i++) {
                    int rand = new Random().nextInt(0, easyDif.size());
                    dif.add(easyDif.get(rand));
                }
            }
            case "Medium" -> {
                for (int i = 0; i < playerCount; i++) {
                    int rand = new Random().nextInt(0, mediumDif.size());
                    dif.add(mediumDif.get(rand));
                }
            }
            case "Hard" -> {
                for (int i = 0; i < playerCount; i++) {
                    int rand = new Random().nextInt(0, hardDif.size());
                    dif.add(hardDif.get(rand));
                }
            }
        }
    }
}

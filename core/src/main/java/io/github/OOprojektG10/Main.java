package io.github.OOprojektG10;

import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.*;
import com.badlogic.gdx.ApplicationAdapter;
import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import io.github.OOprojektG10.model.botstates.Easy;
import io.github.OOprojektG10.model.botstates.Hard;
import io.github.OOprojektG10.model.botstates.Medium;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.DrawPanel;

import java.util.ArrayList;
import java.util.List;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    ArrayList<Player> players = new ArrayList<>(List.of(
        new Player(1000),
        new Bot(1000, new Easy()),
        new Bot(1000, new Easy()),
        new Bot(1000, new Medium()),
        new Bot(1000, new Medium()),
        new Bot(1000, new Hard()),
        new Bot(1000, new Hard())
        ));

    GameModel model = new GameModel(1000, new Deck(), players, 10);
    BettingManager bMan = new BettingManager(model);
    GameController controller = new GameController(model, bMan);
    DrawPanel draw = new DrawPanel(model, controller);

    @Override
    public void create() {
        controller.create();
        draw.create();
    }

    public void resize(int width, int height) {
        draw.resize(width, height);
    }

    @Override
    public void render() {draw.render();}

    @Override
    public void dispose() {draw.dispose();}

}

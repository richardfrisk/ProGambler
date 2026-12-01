package io.github.OOprojektG10;

import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;
import com.badlogic.gdx.ApplicationAdapter;
import io.github.OOprojektG10.view.DrawPanel;

import java.util.ArrayList;
import java.util.List;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    ArrayList<Player> players = new ArrayList<>(List.of(
        new Player(1000),
        new Player(1000),
        new Player(1000),
        new Player(1000),
        new Player(1000),
        new Player(1000),
        new Player(1000)
        ));

    GameModel model = new GameModel(1000, new Deck(), players, 200);
    DrawPanel draw = new DrawPanel(model);

    @Override
    public void create() {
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

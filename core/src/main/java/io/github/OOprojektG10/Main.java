
package io.github.OOprojektG10;

import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.GameController;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.view.DrawPanel;

import com.badlogic.gdx.ApplicationAdapter;

import java.util.ArrayList;
import java.util.List;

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

    // Skapa modellen
    GameModel model = new GameModel(
        1000, new Deck(), players, 200
    );

    // Skapa controllern och koppla den till modellen.
    GameController controller = new GameController(model);

    // Skicka modellen och controllern till View.
    DrawPanel draw = new DrawPanel(model, controller);

    @Override
    public void create() {
        draw.create();
    }

    @Override
    public void resize(int width, int height) {
        draw.resize(width, height);
    }

    @Override
    public void render() {
        draw.render();
    }

    @Override
    public void dispose() {
        draw.dispose();
    }
}

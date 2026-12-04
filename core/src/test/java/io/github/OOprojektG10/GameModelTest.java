package io.github.OOprojektG10;

import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GameModelTest {
    GameModel model;
    ArrayList<Player> players = new ArrayList<>(
        List.of(new Player(1000), new Player(1000),
            new Player(1000), new Player(1000), new Player(1000))
    );

    @BeforeEach
    void setUp() {
        model = new GameModel(1000, new Deck(), players, 100);
    }

    @Test
    void botsWaitForTheirScheduledTurn() throws InterruptedException {
        ArrayList<Player> botPlayers = new ArrayList<>(
            List.of(new Bot(1000), new Bot(1000), new Bot(1000))
        );
        GameModel botModel = new GameModel(1000, new Deck(), botPlayers, 100);

        try {
            Player scheduledBot = botPlayers.get(botModel.getCurrentPlayer());

            botModel.updateBotTurn();
            assertNull(scheduledBot.get_lastmove());

            Thread.sleep(800);
            botModel.updateBotTurn();
            assertNotNull(scheduledBot.get_lastmove());
        } finally {
            botModel.dispose();
        }
    }
}

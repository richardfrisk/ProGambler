package io.github.OOprojektG10.controller;

import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Human;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

class GameModelTest {

    @Test
    void createsHumanAndConfiguredBotPlayers() {
        GameModel model = new GameModel(
            1000,
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );

        assertEquals(2, model.getPlayers().size());
        assertInstanceOf(Human.class, model.getPlayers().get(0));
        assertInstanceOf(Bot.class, model.getPlayers().get(1));
    }

    @Test
    void resetLastActionsClearsMoveAndAmountForEveryPlayer() {
        GameModel model = new GameModel(
            1000,
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
        Player player = model.getPlayers().get(0);
        player.call(75);

        model.resetLastActions();

        assertNull(player.get_lastmove());
        assertEquals(0, player.getLastActionAmount());
    }
}

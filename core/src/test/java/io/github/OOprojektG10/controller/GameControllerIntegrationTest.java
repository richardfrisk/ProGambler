package io.github.OOprojektG10.controller;

import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameControllerIntegrationTest {

    @Test
    void controllerAndBettingManagerCheckWhenNoChipsAreDue() {
        TestGame game = createGame(0);

        game.controller.playerCalls();

        assertEquals(Move.CHECK, game.player.get_lastmove());
        assertEquals("Played", game.player.get_stateString());
    }

    @Test
    void controllerAndBettingManagerCallForTheOutstandingAmount() {
        TestGame game = createGame(100);
        int chipsBefore = game.player.get_chipCount();

        game.controller.playerCalls();

        assertEquals(Move.CALL, game.player.get_lastmove());
        assertEquals(100, game.player.getLastActionAmount());
        assertEquals(100, game.player.contribution);
        assertEquals(chipsBefore - 100, game.player.get_chipCount());
    }

    @Test
    void controllerAndBettingManagerRaiseToRequestedAmount() {
        TestGame game = createGame(100);
        int chipsBefore = game.player.get_chipCount();

        game.controller.playerRaises(200);

        assertEquals(Move.RAISE, game.player.get_lastmove());
        assertEquals(200, game.player.getLastActionAmount());
        assertEquals(200, game.player.contribution);
        assertEquals(200, game.model.getCurrentBet());
        assertEquals(chipsBefore - 200, game.player.get_chipCount());
    }

    @Test
    void controllerAndBettingManagerFoldWithoutChangingChips() {
        TestGame game = createGame(100);
        int chipsBefore = game.player.get_chipCount();
        int contributionBefore = game.player.contribution;

        game.controller.playerFolds();

        assertEquals(Move.FOLD, game.player.get_lastmove());
        assertEquals("Folded", game.player.get_stateString());
        assertEquals(chipsBefore, game.player.get_chipCount());
        assertEquals(contributionBefore, game.player.contribution);
    }

    private TestGame createGame(int currentBet) {
        GameModel model = new StableGameModel();
        Player player = model.getPlayers().get(0);
        player.contribution = 0;
        model.setCurrentBet(currentBet);
        BettingManager bettingManager = new BettingManager(model);

        return new TestGame(model, player, new GameController(model, bettingManager));
    }

    private static class StableGameModel extends GameModel {
        StableGameModel() {
            super(1000, new Deck(), new ArrayList<>(List.of(Difficulty.Easy)), 100);
            getTablePostitions().setCurrentPlayer(0);
        }

        @Override
        public void advancePlayer() {
        }

        @Override
        public void handleActed() {
        }
    }

    private static class TestGame {
        private final GameModel model;
        private final Player player;
        private final GameController controller;

        TestGame(GameModel model, Player player, GameController controller) {
            this.model = model;
            this.player = player;
            this.controller = controller;
        }
    }
}

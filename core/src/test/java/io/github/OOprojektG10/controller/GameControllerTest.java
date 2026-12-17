package io.github.OOprojektG10.controller;

import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GameControllerTest {

    @Test
    void playerCallsChecksWhenContributionMatchesCurrentBet() {
        ControllerFixture fixture = createFixture(0);

        fixture.controller.playerCalls();

        assertSame(fixture.player, fixture.bettingManager.actedPlayer);
        assertEquals(Move.CHECK, fixture.bettingManager.action);
        assertEquals(0, fixture.bettingManager.amount);
    }

    @Test
    void playerCallsCallsWhenThereIsAnOutstandingBet() {
        ControllerFixture fixture = createFixture(50);

        fixture.controller.playerCalls();

        assertSame(fixture.player, fixture.bettingManager.actedPlayer);
        assertEquals(Move.CALL, fixture.bettingManager.action);
        assertEquals(0, fixture.bettingManager.amount);
    }

    @Test
    void playerRaisesToRequestedAmount() {
        ControllerFixture fixture = createFixture(50);

        fixture.controller.playerRaises(100);

        assertSame(fixture.player, fixture.bettingManager.actedPlayer);
        assertEquals(Move.RAISE, fixture.bettingManager.action);
        assertEquals(100, fixture.bettingManager.amount);
    }

    @Test
    void playerCannotRaiseToOrBelowCurrentBet() {
        ControllerFixture fixture = createFixture(50);

        fixture.controller.playerRaises(50);

        assertNull(fixture.bettingManager.actedPlayer);
    }

    @Test
    void playerFoldsThroughBettingManager() {
        ControllerFixture fixture = createFixture(50);

        fixture.controller.playerFolds();

        assertSame(fixture.player, fixture.bettingManager.actedPlayer);
        assertEquals(Move.FOLD, fixture.bettingManager.action);
        assertEquals(0, fixture.bettingManager.amount);
    }

    private ControllerFixture createFixture(int currentBet) {
        GameModel model = new GameModel(
            1000,
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
        Player player = model.getPlayers().get(0);
        model.getTablePostitions().setCurrentPlayer(0);
        player.contribution = 0;
        model.setCurrentBet(currentBet);

        RecordingBettingManager bettingManager = new RecordingBettingManager(model);
        return new ControllerFixture(
            player,
            bettingManager,
            new GameController(model, bettingManager)
        );
    }

    private static class RecordingBettingManager extends BettingManager {
        private Player actedPlayer;
        private Move action;
        private int amount;

        RecordingBettingManager(GameModel model) {
            super(model);
        }

        @Override
        public void act(Player player, Move action, int amount) {
            this.actedPlayer = player;
            this.action = action;
            this.amount = amount;
        }
    }

    private static class ControllerFixture {
        private final Player player;
        private final RecordingBettingManager bettingManager;
        private final GameController controller;

        ControllerFixture(
            Player player,
            RecordingBettingManager bettingManager,
            GameController controller
        ) {
            this.player = player;
            this.bettingManager = bettingManager;
            this.controller = controller;
        }
    }
}

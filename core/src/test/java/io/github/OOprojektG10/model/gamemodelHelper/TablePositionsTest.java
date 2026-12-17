package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TablePositionsTest {

    @Test
    void initializesBlindAndCurrentPlayerWithinTableBounds() {
        TablePositions positions = new TablePositions(createModel());

        assertTrue(positions.getBlindCoinPos() >= 0);
        assertTrue(positions.getBlindCoinPos() < 2);
        assertEquals((positions.getBlindCoinPos() + 1) % 2, positions.getCurrentPlayer());
    }

    @Test
    void dealerPositionCanBeUpdated() {
        TablePositions positions = new TablePositions(createModel());

        positions.setDealerPos(1);

        assertEquals(1, positions.getDealerPos());
    }

    @Test
    void blindPositionCanBeUpdated() {
        TablePositions positions = new TablePositions(createModel());

        positions.setBlindCoinPos(1);

        assertEquals(1, positions.getBlindCoinPos());
    }

    @Test
    void currentPlayerCanBeUpdated() {
        TablePositions positions = new TablePositions(createModel());

        positions.setCurrentPlayer(0);

        assertEquals(0, positions.getCurrentPlayer());
    }

    private GameModel createModel() {
        return new GameModel(
            1000,
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
    }
}

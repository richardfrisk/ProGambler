package io.github.OOprojektG10.controller;

import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.Human;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {
    private Player player;

    @BeforeEach
    void setUp() {
        player = player = new Human(3000);
    }

    @Test
    void foldRecordsActionAndFoldedState() {
        player.fold();

        assertEquals(Move.FOLD, player.get_lastmove());
        assertEquals("Folded", player.get_stateString());
    }

    @Test
    void callDeductsChipsAndRecordsAmountAndAction() {
        int paid = player.call(200);

        assertEquals(200, paid);
        assertEquals(2800, player.get_chipCount());
        assertEquals(200, player.contribution);
        assertEquals(200, player.getLastActionAmount());
        assertEquals(Move.CALL, player.get_lastmove());
        assertEquals("Played", player.get_stateString());
    }

    @Test
    void secondCallDoesNotDeductMoreChipsAfterPlayerHasActed() {
        player.call(200);
        int chipsAfterFirstCall = player.get_chipCount();

        int paid = player.call(3000);

        assertEquals(-1, paid);
        assertEquals(chipsAfterFirstCall, player.get_chipCount());
    }

    @Test
    void raiseByDeductsChipsAndRecordsAmountAndAction() {
        int paid = player.raiseBy(200);

        assertEquals(200, paid);
        assertEquals(2800, player.get_chipCount());
        assertEquals(200, player.contribution);
        assertEquals(200, player.getLastActionAmount());
        assertEquals(Move.RAISE, player.get_lastmove());
        assertEquals("Played", player.get_stateString());
    }

    @Test
    void secondRaiseDoesNotDeductMoreChipsAfterPlayerHasActed() {
        player.raiseBy(200);
        int chipsAfterFirstRaise = player.get_chipCount();

        int paid = player.raiseBy(3000);

        assertEquals(-1, paid);
        assertEquals(chipsAfterFirstRaise, player.get_chipCount());
    }

    @Test
    void checkRecordsActionWithoutChangingChipCount() {
        player.check();

        assertEquals(3000, player.get_chipCount());
        assertEquals(0, player.getLastActionAmount());
        assertEquals(Move.CHECK, player.get_lastmove());
        assertEquals("Played", player.get_stateString());
    }

    @Test
    void addChipsIncreasesStackAndRejectsNegativeAmounts() {
        player.add_chips(200);

        assertEquals(3200, player.get_chipCount());

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> player.add_chips(-200)
        );

        assertTrue(exception.getMessage().contains("negative"));
        assertEquals(3200, player.get_chipCount());
    }

    @Test
    void setHandMakesBothCardsAvailable() {
        Card firstCard = new Card("A", "Spades");
        Card secondCard = new Card("K", "Hearts");

        player.set_hand(firstCard, secondCard);

        assertArrayEquals(new Card[]{firstCard, secondCard}, player.get_hand());
    }
}

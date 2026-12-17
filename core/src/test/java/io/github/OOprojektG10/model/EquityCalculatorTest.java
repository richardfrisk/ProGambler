package io.github.OOprojektG10.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EquityCalculatorTest {

    // Hämtar kort från en vanlig kortlek så att vi får giltiga och unika kort.
    private final List<Card> cards = new Deck().getCards();

    // Spelarens två privata kort.
    private final Card[] hand = {
        cards.get(0),
        cards.get(1)
    };

    // Skapar ett tomt bord.
    private final ArrayList<Card> emptyBoard = new ArrayList<>();

    // Skapar ett bord med tre gemensamma kort (Flop).
    private final ArrayList<Card> flop = new ArrayList<>(
        cards.subList(2, 5)
    );

    // Skapar ett färdigt bord med fem gemensamma kort (River).
    private final ArrayList<Card> river = new ArrayList<>(
        cards.subList(2, 7)
    );

    @Test
    void estimateWithNoOpponents() {
        double equity = EquityCalculator.estimate(
            hand, emptyBoard, 0, 100
        );

        // Utan motståndare ska spelaren alltid vinna.
        assertEquals(1.0, equity, 0.0001);
    }

    @Test
    void estimateWithOneOpponent() {
        double equity = EquityCalculator.estimate(
            hand, emptyBoard, 1, 100
        );

        // Equity ska alltid ligga mellan 0 och 1.
        assertTrue(equity >= 0.0 && equity <= 1.0);
    }

    @Test
    void estimateWithMultipleOpponents() {
        double equity = EquityCalculator.estimate(
            hand, emptyBoard, 5, 100
        );

        // Kontrollera att flera motståndare kan simuleras.
        assertTrue(equity >= 0.0 && equity <= 1.0);
    }

    @Test
    void estimateWithEmptyBoard() {
        double equity = EquityCalculator.estimate(
            hand, emptyBoard, 1, 100
        );

        // Alla fem gemensamma kort ska kompletteras.
        assertTrue(equity >= 0.0 && equity <= 1.0);
    }

    @Test
    void estimateWithFlop() {
        double equity = EquityCalculator.estimate(
            hand, flop, 1, 100
        );

        // Två gemensamma kort ska kompletteras.
        assertTrue(equity >= 0.0 && equity <= 1.0);
    }

    @Test
    void estimateWithRiver() {
        double equity = EquityCalculator.estimate(
            hand, river, 1, 100
        );

        // Inga fler gemensamma kort behöver dras.
        assertTrue(equity >= 0.0 && equity <= 1.0);
    }

    @Test
    void estimateWithZeroSimulations() {
        // Noll simuleringar ska inte accepteras.
        assertThrows(IllegalArgumentException.class, () ->
            EquityCalculator.estimate(
                hand, emptyBoard, 1, 0
            )
        );
    }
}

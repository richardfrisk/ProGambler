package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Card;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HandEvaluatorTest {

    private final HandEvaluator evaluator = new HandEvaluator();

    @Test
    void evaluatesAllPokerHandCategories() {
        assertHand("High card", 1,
            card("2", "Clubs"), card("5", "Diamonds"), card("7", "Hearts"),
            card("9", "Spades"), card("J", "Clubs"));
        assertHand("Pair", 2,
            card("2", "Clubs"), card("2", "Diamonds"), card("7", "Hearts"),
            card("9", "Spades"), card("J", "Clubs"));
        assertHand("Two pair", 3,
            card("2", "Clubs"), card("2", "Diamonds"), card("7", "Hearts"),
            card("7", "Spades"), card("J", "Clubs"));
        assertHand("Three of a kind", 4,
            card("2", "Clubs"), card("2", "Diamonds"), card("2", "Hearts"),
            card("9", "Spades"), card("J", "Clubs"));
        assertHand("Straight", 5,
            card("2", "Clubs"), card("3", "Diamonds"), card("4", "Hearts"),
            card("5", "Spades"), card("6", "Clubs"));
        assertHand("Flush", 6,
            card("2", "Hearts"), card("5", "Hearts"), card("7", "Hearts"),
            card("9", "Hearts"), card("J", "Hearts"));
        assertHand("Full house", 7,
            card("2", "Clubs"), card("2", "Diamonds"), card("2", "Hearts"),
            card("5", "Spades"), card("5", "Clubs"));
        assertHand("Four of a kind", 8,
            card("2", "Clubs"), card("2", "Diamonds"), card("2", "Hearts"),
            card("2", "Spades"), card("5", "Clubs"));
        assertHand("Straight flush", 9,
            card("5", "Hearts"), card("6", "Hearts"), card("7", "Hearts"),
            card("8", "Hearts"), card("9", "Hearts"));
        assertHand("Royal flush", 10,
            card("10", "Hearts"), card("J", "Hearts"), card("Q", "Hearts"),
            card("K", "Hearts"), card("A", "Hearts"));
    }

    @Test
    void recognizesAceLowStraight() {
        Score score = evaluateFive(
            card("A", "Clubs"), card("2", "Diamonds"), card("3", "Hearts"),
            card("4", "Spades"), card("5", "Clubs")
        );

        assertEquals("Straight", score.getName());
        assertEquals(5, score.getWeight());
        assertEquals(5, score.getValue());
    }

    @Test
    void evaluatesSixAndSevenCardHands() {
        Card[] sixCards = {
            card("A", "Spades"), card("K", "Spades"),
            card("Q", "Spades"), card("J", "Spades"),
            card("10", "Spades"), card("2", "Clubs")
        };
        Card[] sevenCards = {
            card("A", "Spades"), card("K", "Spades"),
            card("Q", "Spades"), card("J", "Spades"),
            card("10", "Spades"), card("2", "Clubs"), card("3", "Diamonds")
        };

        Score sixCardScore = evaluateMany(sixCards);
        Score sevenCardScore = evaluateMany(sevenCards);

        assertNotNull(sixCardScore);
        assertNotNull(sevenCardScore);
        assertTrue(sixCardScore.getWeight() >= 1 && sixCardScore.getWeight() <= 10);
        assertTrue(sevenCardScore.getWeight() >= 1 && sevenCardScore.getWeight() <= 10);
    }

    @Test
    void determinesHighestWeightedAndHighestValueWinnersIncludingTies() {
        ArrayList<Score> scores = new ArrayList<>(List.of(
            new Score("Pair", 2, 200),
            new Score("Straight", 5, 6),
            new Score("Straight", 5, 5),
            new Score("Straight", 5, 6),
            new Score("Flush", 6, 10)
        ));

        ArrayList<Integer> winners = evaluator.determineWiningHand(scores);

        assertEquals(List.of(4), winners);
    }

    @Test
    void returnsAllPlayersWhenBestScoresAreEqual() {
        ArrayList<Score> scores = new ArrayList<>(List.of(
            new Score("Straight", 5, 8),
            new Score("Straight", 5, 8),
            new Score("Pair", 2, 300)
        ));

        assertEquals(List.of(0, 1), evaluator.determineWiningHand(scores));
    }

    @Test
    void returnsNoWinnersForEmptyScoreList() {
        assertTrue(evaluator.determineWiningHand(new ArrayList<>()).isEmpty());
    }

    @Test
    void aLowerScoreIsNotAWinningHand() {
        ArrayList<Score> scores = new ArrayList<>(List.of(
            new Score("Flush", 6, 100),
            new Score("Straight", 5, 1000)
        ));

        assertEquals(List.of(0), evaluator.determineWiningHand(scores));
        assertFalse(evaluator.determineWiningHand(scores).contains(1));
    }

    private void assertHand(String expectedName, int expectedWeight, Card... cards) {
        Score score = evaluateFive(cards);
        assertEquals(expectedName, score.getName());
        assertEquals(expectedWeight, score.getWeight());
    }

    private Score evaluateFive(Card... cards) {
        return evaluator.getHandValue(
            new Card[]{cards[0], cards[1]},
            new ArrayList<>(List.of(cards[2], cards[3], cards[4]))
        );
    }

    private Score evaluateMany(Card[] cards) {
        return evaluator.getHandValue(
            new Card[]{cards[0], cards[1]},
            new ArrayList<>(List.of(cards).subList(2, cards.length))
        );
    }

    private Card card(String rank, String suit) {
        return new Card(rank, suit);
    }
}

package io.github.OOprojektG10.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardTest {

    @Test
    void exposesRankAndSuitProvidedToConstructor() {
        Card card = new Card("A", "Spades");

        assertEquals("A", card.getRank());
        assertEquals("Spades", card.getSuit());
    }

    @Test
    void translatesNumberAndFaceCardRanksToNumericValues() {
        assertEquals(2, new Card("2", "Clubs").translateRankToInt());
        assertEquals(10, new Card("10", "Diamonds").translateRankToInt());
        assertEquals(11, new Card("J", "Hearts").translateRankToInt());
        assertEquals(12, new Card("Q", "Spades").translateRankToInt());
        assertEquals(13, new Card("K", "Clubs").translateRankToInt());
        assertEquals(14, new Card("A", "Diamonds").translateRankToInt());
    }

    @Test
    void returnsZeroForUnknownRank() {
        assertEquals(0, new Card("invalid", "Spades").translateRankToInt());
    }

    @Test
    void formatsRankAndSuitAsText() {
        assertEquals("A + Spades", new Card("A", "Spades").toString());
    }
}

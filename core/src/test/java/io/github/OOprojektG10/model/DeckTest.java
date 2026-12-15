package io.github.OOprojektG10.model;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeckTest {

    @Test
    void startsWithFiftyTwoDistinctCards() {
        Deck deck = new Deck();

        assertEquals(52, deck.getCardsRemaining());
        assertEquals(52, cardKeys(deck).size());
    }

    @Test
    void drawingCardReturnsCardAndReducesRemainingCount() {
        Deck deck = new Deck();

        Card drawnCard = deck.drawCard();

        assertNotNull(drawnCard);
        assertEquals(51, deck.getCardsRemaining());
    }

    @Test
    void drawingFromEmptyDeckThrowsException() {
        Deck deck = new Deck();
        for (int i = 0; i < 52; i++) {
            deck.drawCard();
        }

        assertEquals(0, deck.getCardsRemaining());
        assertThrows(IllegalStateException.class, deck::drawCard);
    }

    @Test
    void shufflePreservesAllCards() {
        Deck deck = new Deck();
        Set<String> cardsBeforeShuffle = cardKeys(deck);

        deck.shuffle();

        assertEquals(cardsBeforeShuffle, cardKeys(deck));
        assertEquals(52, deck.getCardsRemaining());
    }

    @Test
    void returnedCardListCanBeChangedWithoutChangingDeck() {
        Deck deck = new Deck();

        deck.getCards().clear();

        assertEquals(52, deck.getCardsRemaining());
    }

    private Set<String> cardKeys(Deck deck) {
        return deck.getCards().stream()
            .map(card -> card.getRank() + ":" + card.getSuit())
            .collect(Collectors.toSet());
    }
}

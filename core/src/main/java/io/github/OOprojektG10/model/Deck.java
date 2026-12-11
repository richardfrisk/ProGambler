package io.github.OOprojektG10.model;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Deck {

    private List<Card> cards;

    public Deck() {
        cards = new ArrayList<>();

        String[] suits = {
            "Hearts", "Diamonds", "Clubs", "Spades"
        };

        String[] ranks = {
            "2", "3", "4", "5", "6", "7",
            "8", "9", "10", "J", "Q", "K", "A"
        };

        for (String suit : suits) {
            for (String rank : ranks) {
                cards.add(new Card(rank, suit));
            }
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card drawCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("No cards left in deck");
        }

        return cards.remove(cards.size() - 1);
    }

    public int getCardsRemaining() {
        return cards.size();
    }

    public List<Card> getCards(){
        return new ArrayList<Card>(cards);
    }
}


package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Card;

import java.util.*;

public class HandEvaluator {

    public void HandEvaluator(){

    }

    public Score getHandValue(Card[] hand, ArrayList<Card> river){
        ArrayList<Card> hand7 = new ArrayList<>(river);
        hand7.addAll(Arrays.asList(hand));
        Score bestHand = new Score("", 0, 0);
        ArrayList<Card> hand5 = new ArrayList<>();

        if(hand7.size() == 5){
            return handEval(hand7);
        }

        if( hand7.size() == 6) {
            for (int i = 0; i < hand7.size(); i++) {

                hand5.clear();

                for (int k = 0; k < hand7.size(); k++) {
                    if (k != i) {
                        hand5.add(hand7.get(k));
                    }
                }

                Score handValue = handEval(hand5);

                if (handValue.getWeight() > bestHand.getWeight()
                    || (handValue.getWeight() == bestHand.getWeight()
                    && handValue.getValue() > bestHand.getValue())) {
                    bestHand = handValue;
                }
            }
        }

        for (int i = 0; i < hand7.size(); i++) {
            for (int j = i + 1; j < hand7.size(); j++) {

                hand5.clear();

                for (int k = 0; k < hand7.size(); k++) {
                    if (k != i && k != j) {
                        hand5.add(hand7.get(k));
                    }
                }

                Score handValue = handEval(hand5);

                if (handValue.getWeight() > bestHand.getWeight()
                    || (handValue.getWeight() == bestHand.getWeight()
                    && handValue.getValue() > bestHand.getValue())) {
                    bestHand = handValue;
                }
            }
        }

        return bestHand;
    }

    private Score handEval(ArrayList<Card> hand) {
        HashMap<Integer, Integer> counts = new HashMap<>();
        for (Card c : hand) {
            int r = c.translateRankToInt();
            counts.put(r, counts.getOrDefault(r, 0) + 1);
        }

        // distinct ranks: most frequent first, then highest first
        ArrayList<Integer> ordered = new ArrayList<>(counts.keySet());
        ordered.sort((a, b) -> {
            int diff = counts.get(b) - counts.get(a);
            return diff != 0 ? diff : b - a;
        });

        boolean isFlush = true;
        String firstSuit = hand.get(0).getSuit();
        for (Card card : hand) {
            if (!firstSuit.equals(card.getSuit())) {
                isFlush = false;
            }
        }

        int straightHigh = -1;
        if (counts.size() == 5) {
            int high = ordered.get(0);   // all counts are 1, so this is highest first
            int low = ordered.get(4);
            if (high - low == 4) {
                straightHigh = high;
            } else if (high == 14 && ordered.get(1) == 5 && low == 2) {
                straightHigh = 5;        // wheel: A-2-3-4-5
            }
        }

        // a straight is decided only by its high card
        if (straightHigh != -1) {
            ordered = new ArrayList<>(List.of(straightHigh));
        }

        int value = 0;
        for (int r : ordered) {
            value = value * 15 + r;
        }

        long pairs = counts.values().stream().filter(n -> n == 2).count();

        if (isFlush && straightHigh == 14)      return new Score("Royal flush", 10, straightHigh);
        if (isFlush && straightHigh != -1)      return new Score("Straight flush", 9, straightHigh);
        if (counts.containsValue(4))            return new Score("Four of a kind", 8, value);
        if (counts.containsValue(3) && pairs == 1) return new Score("Full house", 7, value);
        if (isFlush)                            return new Score("Flush", 6, value);
        if (straightHigh != -1)                 return new Score("Straight", 5, straightHigh);
        if (counts.containsValue(3))            return new Score("Three of a kind", 4, value);
        if (pairs == 2)                         return new Score("Two pair", 3, value);
        if (pairs == 1)                         return new Score("Pair", 2, value);
        return new Score("High card", 1, value);
    }

    public ArrayList<Integer> determineWiningHand(ArrayList<Score> hands){
        ArrayList<Score> bestHands = new ArrayList<Score>();
        ArrayList<Integer> winingPlayers = new ArrayList<>();
        bestHands.add(new Score("", 0, 0));

        for (int i = 0; i < hands.size(); i++) {
            if (hands.get(i).getWeight()> bestHands.get(0).getWeight()){
                bestHands.clear();
                bestHands.add(hands.get(i));
                winingPlayers.clear();
                winingPlayers.add(i);
            } else if (hands.get(i).getWeight() == bestHands.get(0).getWeight()) {
                if (bestHands.get(0).getValue()< hands.get(i).getValue()){
                    bestHands.clear();
                    bestHands.add(hands.get(i));
                    winingPlayers.clear();
                    winingPlayers.add(i);
                } else if (bestHands.get(0).getValue()== hands.get(i).getValue()){
                    bestHands.add(hands.get(i));
                    winingPlayers.add(i);
                }
            }
        }

        return winingPlayers;
    }
}

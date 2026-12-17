package io.github.OOprojektG10.model;

import io.github.OOprojektG10.model.gamemodelHelper.HandEvaluator;
import io.github.OOprojektG10.model.gamemodelHelper.Score;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class EquityCalculator {
    private EquityCalculator(){}

    public static double estimate(Card[] hand, ArrayList<Card> board, int nrOfOpponentes, int simulations){

        if (simulations <= 0) {
            throw new IllegalArgumentException("Number of simulations must be greater than zero");
        }

        HandEvaluator evaluator = new HandEvaluator();
        List<Card> deck = new ArrayList<>(new Deck().getCards());
        deck.removeAll(Arrays.stream(hand).toList());
        deck.removeAll(board);

        double wins = 0;
        for (int i = 0; i < simulations; i++) {
            Collections.shuffle(deck);
            int next = 0;

            List<Card> fullBoard = new ArrayList<>(board);
            while (fullBoard.size() < 5) fullBoard.add(deck.get(next++));
            Score myScore;
            myScore = evaluator.getHandValue(hand, new ArrayList<>(fullBoard));

            boolean beaten = false;
            boolean tied = false;
            ArrayList<Score> hands = new ArrayList<>();
            hands.add(myScore);
            for (int o = 0; o < nrOfOpponentes; o++) {
                List<Card> oppHand = List.of(deck.get(next++), deck.get(next++));
                Score oppScore;
                oppScore = evaluator.getHandValue(oppHand.toArray(new Card[0]), new ArrayList<>(fullBoard));
                hands.add(oppScore);
            }
            ArrayList<Integer> winers = evaluator.determineWiningHand(hands);
            if(winers.contains(0)){
                if (winers.size()>1){
                    wins += 1.0 / winers.size();
                }
                else{
                    wins += 1;
                }
            }
        }
        return wins / simulations;
    }
}

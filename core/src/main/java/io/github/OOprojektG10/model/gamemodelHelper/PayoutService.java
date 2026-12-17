package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;

import java.util.ArrayList;
import java.util.List;

public class PayoutService {
    private final HandEvaluator handEval = new HandEvaluator();
    private final GameModel gm;

    public PayoutService(GameModel gm) {
        this.gm = gm;
    }

    // May be useful in the future
    private Score getHandValue(Card[] hand){
        return(handEval.getHandValue(hand, gm.getRiver()));
    }

    public ArrayList<Player> getWinner(List<Player> players){
        ArrayList<Integer> winningPlayers;
        ArrayList<Player> winningPlayer = new ArrayList<>();
        ArrayList<Score> hands = new ArrayList<>();
        for (Player value : players) {
            hands.add(handEval.getHandValue(value.get_hand(), gm.getRiver()));
        }
        winningPlayers = handEval.determineWiningHand(hands);
        for (Integer player : winningPlayers) {
            winningPlayer.add(players.get(player));
        }
        return winningPlayer;
    }

    public void payOut() {
        if(gm.activePlayersCount() == 1){
            ArrayList<Player> active = gm.getActivePlayers();
            active.get(0).add_chips(gm.getPot());
        }
        else if (gm.activePlayersCount() > 1) {
            ArrayList<Player> winners = getWinner(gm.getActivePlayers());
            for (int i = 0; i < winners.size(); i++) {
                winners.get(i).add_chips(gm.getPot()/winners.size());
            }
        }

    }
}

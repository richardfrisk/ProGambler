package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;

public class RoundManager {
    private GameModel gm;
    private TablePositions tablePositions;

    public RoundManager(GameModel gm){
        this.gm = gm;
        this.tablePositions = new TablePositions(this.gm);
    }

    public void startNewStreet() {
        for (Player player : gm.getPlayers()) {
            player.contribution = 0;
        }

        gm.playedPlayersToUnplayed();
        gm.resetLastActions();
        gm.setCurrentBet(0);
        tablePositions.setCurrentPlayer((gm.getDealerPos() + 1) % gm.getPlayers().size());
        if (!gm.getPlayerStateString(gm.getCurrentPlayer()).equals("Unplayed")) {
            gm.advancePlayer();
        }
    }


    public void dealCards(){
        for (Player player : gm.getPlayers()){
            if (!player.get_stateString().equals("OUT")){
                Card c1 = gm.drawCard();
                Card c2 = gm.drawCard();

                player.set_hand(c1, c2);

            }
        }
    }
}

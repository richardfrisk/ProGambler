package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;

public class BettingManager {
   private final GameModel gm;

   public BettingManager(GameModel gm){
       this.gm = gm;
   }


    public void act(Player caller, Move action, int raiseTo) {
        if (!caller.get_stateString().equals("Unplayed") || !caller.equals(gm.getPlayers().get(gm.getCurrentPlayer()))){
            return;
        }

        if (!gm.getPlayerStateString(gm.getCurrentPlayer()).equals("Unplayed")){
            gm.advancePlayer();
        }
        Player p = gm.getPlayers().get(gm.getCurrentPlayer());

        int amountToCall = gm.getCurrentBet() - p.contribution;

        switch (action){
            case FOLD -> PlayerFold(p);
            case CHECK -> PlayerCheck(caller, raiseTo, amountToCall, p);
            case CALL -> PlayerCall(caller, raiseTo, amountToCall, p);
            case RAISE -> PlayerRaise(caller, raiseTo, p);
            case ALLIN -> PlayerAllIn(p);
            default -> throw new RuntimeException("Invalid action, in act()");
        }
        gm.handleActed();
    }

    private void PlayerFold(Player p) {
        p.fold();
        gm.advancePlayer();
    }

    private void PlayerAllIn(Player p){

       PlayerRaise(p, p.get_chipCount() + p.contribution, p);
    }

    private void PlayerCheck(Player caller, int raiseTo, int amountToCall, Player p) {
        if (amountToCall == 0){
            p.check();
            gm.advancePlayer();
        } else {
            act(caller, Move.CALL, raiseTo);
        }
    }

    private void PlayerCall(Player caller, int raiseTo, int amountToCall, Player p) {
        if (amountToCall == 0){ act(caller, Move.CHECK, raiseTo);
        } else {
            gm.setContributions(gm.getContributions() + p.call(amountToCall));
            gm.advancePlayer();
        }
    }

    private void PlayerRaise(Player caller, int raiseTo, Player p) {
        if (raiseTo == 0){ act(caller, Move.CHECK, raiseTo); return;}
        if (raiseTo > gm.getCurrentBet()) {
            gm.playedPlayersToUnplayed();
            gm.setContributions(gm.getContributions() + p.raiseBy(raiseTo - p.contribution));
            gm.setCurrentBet(p.contribution);
            gm.advancePlayer();
        } else {
            throw new RuntimeException("Invalid raise amount: " + raiseTo + " by Player " + gm.getCurrentPlayer());
        }
    }
}

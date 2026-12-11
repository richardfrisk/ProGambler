package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;

public class BotRunner {
    private boolean botsRunning = false;
    private GameModel gm;

    public BotRunner(GameModel gm){
        this.gm = gm;
    }

    public void playBots() {
        if (botsRunning) return;          // act() is re-entered by the bots, so don't nest loops
        botsRunning = true;
        try {
            while (true) {
                Player p = gm.getPlayers().get(gm.getCurrentPlayer());
                if (!(p instanceof Bot) || !p.get_stateString().equals("Unplayed")) break;

                int before = gm.getCurrentPlayer();
                ((Bot) p).makeMove(gm, new BettingManager(gm));

                // safety: if the move was rejected, don't loop forever
                if (gm.getCurrentPlayer() == before && p.get_stateString().equals("Unplayed")) break;
            }
        } finally {
            botsRunning = false;
        }
    }
}

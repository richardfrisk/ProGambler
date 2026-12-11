package io.github.OOprojektG10.model.botstates;

import io.github.OOprojektG10.model.*;

public class Medium implements botState {
    GameModel model;
    Bot bot;
    public Medium(GameModel model, Bot bot){
        this.model = model;
        this.bot = bot;
    }
    @Override
    public BotAction decide(){
        BotAction action;
        int simulations = 100;
        int toCall = model.getCurrentBet();
        int potOds = toCall / (model.getPot()+ model.getContributions() + toCall);
        double equity = EquityCalculator.estimate(bot.get_hand(), model.getRiver(), model.getActivePlayers().size()-1,simulations );
        double fairShare = 1.0 / (model.getActivePlayers().size());
        if(equity> fairShare*1.8){
            action = new BotAction(Move.RAISE, 2*toCall);
        } else if (equity > potOds+0.05 || toCall == 0) {
            action = new BotAction(Move.CALL, toCall);
        }
        else {
            action = new BotAction(Move.FOLD, 0);
        }


        return action;
    }
}

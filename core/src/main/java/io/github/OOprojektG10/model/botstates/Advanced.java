package io.github.OOprojektG10.model.botstates;

import io.github.OOprojektG10.model.*;

public class Advanced implements BotState {
    int simulations;
    double aggression;
    double callBuffer;
    public Advanced(int simulations, double aggression, double callBuffer){
        this.aggression = aggression;
        this.simulations = simulations;
        this.callBuffer = callBuffer;
    }
    @Override
    public BotAction decide(GameModel model, Bot bot){
        BotAction action;
        int toCall = model.getCurrentBet();
        int potOds = toCall;
        if((model.getPot()+ model.getContributions() + toCall) != 0){
            potOds = toCall/ (model.getPot()+ model.getContributions() + toCall);
        }
        double equity = EquityCalculator.estimate(bot.get_hand(), model.getRiver(), model.getActivePlayers().size()-1,simulations );
        double fairShare = 1.0 / (model.getActivePlayers().size());
        if(equity> fairShare*aggression && bot.get_chipCount()>= 2*toCall){
            action = new BotAction(Move.RAISE, 2*toCall);
        } else if (equity > potOds+callBuffer || toCall == 0) {
            if(bot.get_chipCount()>= toCall){
                action = new BotAction(Move.CALL, toCall);
            }
            else{
                action = new BotAction(Move.FOLD, 0);
            }

        }
        else {
            action = new BotAction(Move.FOLD, 0);
        }


        return action;
    }

    public int getSimulations(){
        return simulations;
    }
}

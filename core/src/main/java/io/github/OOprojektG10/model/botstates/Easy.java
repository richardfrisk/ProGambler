package io.github.OOprojektG10.model.botstates;

import io.github.OOprojektG10.model.*;

import java.util.ArrayList;

public class Easy implements botState {
    GameModel model;
    Bot bot;
    public Easy(GameModel model, Bot bot){
        this.model = model;
        this.bot = bot;
    }

    @Override
    public BotAction decide() {
        BotAction action;
        int whatMove = (int)(Math.random()*3);
        int raiseTo = Math.max(model.getBigBlind()*2, model.getCurrentBet() * 2);
        int toCall = model.getCurrentBet();
        int cost = raiseTo - bot.contribution;
        switch (whatMove)
        {
            case 0:
                if (toCall <= bot.get_chipCount()) {
                    action = new BotAction(Move.CALL, model.getCurrentBet());
                } else {
                    action = new BotAction(Move.FOLD, 0);
                }
                break;
            case 1:
                action = new BotAction(Move.FOLD, 0);
                break;
            case 2:
                if (cost <= bot.get_chipCount()) {
                    action = new BotAction(Move.RAISE, raiseTo);
                } else if (toCall <= bot.get_chipCount()) {
                    action = new BotAction(Move.CALL, model.getCurrentBet());
                } else {
                    action = new BotAction(Move.FOLD, 0);
                }
                break;
            default:
                action = new BotAction(Move.FOLD, 0);

        }
        return action;
    }
}

package io.github.OOprojektG10.model;

import io.github.OOprojektG10.model.botstates.Advanced;
import io.github.OOprojektG10.model.botstates.Easy;

public class BotFactory {
    public BotFactory(){}

    public static Bot createBot(int chipCount, Difficulty dif){
        Bot bot;
        switch (dif){
            case Easy:
                bot = new Bot(chipCount, new Easy());
                break;

            case Medium:
                bot = new Bot(chipCount, new Advanced(100, 1.8, 0.05));
                break;

            case Hard:
                bot = new Bot(chipCount, new Advanced(500, 1.5, 0));
                break;

            default:
                bot = new Bot(chipCount, new Advanced(2000, 1.4, 0));
                break;
        }

        return bot;
    }
}

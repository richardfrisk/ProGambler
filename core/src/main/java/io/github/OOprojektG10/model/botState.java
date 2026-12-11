package io.github.OOprojektG10.model;

import java.util.ArrayList;

public interface botState {

    // decides on a move for the bot depending on the dificulty
    public BotAction decide (GameModel model, Bot bot);
}

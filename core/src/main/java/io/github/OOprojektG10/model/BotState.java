package io.github.OOprojektG10.model;

public interface BotState {

    // decides on a move for the bot depending on the dificulty
    public BotAction decide (GameModel model, Bot bot);
}

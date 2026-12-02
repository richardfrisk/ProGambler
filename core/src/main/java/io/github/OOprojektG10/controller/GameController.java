package io.github.OOprojektG10.controller;

import io.github.OOprojektG10.controller.GameEvent;
import io.github.OOprojektG10.controller.GameObserver;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;

public class GameController implements GameObserver {

    private final GameModel model;

    public GameController(GameModel model) {
        this.model = model;
    }

    private Player getCurrentPlayer() {
        if (model.getPlayers().isEmpty()) {
            return null;
        }

        int index = model.getCurrentPlayer();

        if (index < 0 || index >= model.getPlayers().size()) {
            return null;
        }

        Player player = model.getPlayers().get(index);

        if (!player.get_stateString().equals("Unplayed")) {
            return null;
        }

        return player;
    }

    public void playerCalls() {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }

        // Om spelaren inte behöver betala något ska den checka.
        Move action = player.contribution == model.getCurrentBet()
            ? Move.CHECK
            : Move.CALL;

        model.act(player, action, 0);

        onGameUpdated(GameEvent.PLAYER_CALLED);
    }

    public void playerRaises(int amount) {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }

        if (amount <= model.getCurrentBet()) {
            throw new IllegalArgumentException(
                "Raise must be greater than the current bet"
            );
        }

        model.act(player, Move.RAISE, amount);

        onGameUpdated(GameEvent.PLAYER_RAISED);
    }

    public void playerFolds() {
        Player player = getCurrentPlayer();

        if (player == null) {
            return;
        }

        model.act(player, Move.FOLD, 0);

        onGameUpdated(GameEvent.PLAYER_FOLDED);
    }

    @Override
    public void onGameUpdated(GameEvent event) {
        switch (event) {
            case PLAYER_RAISED:
                System.out.println("Spelare raisar");
                break;

            case PLAYER_CALLED:
                System.out.println("Spelare callar");
                break;

            case PLAYER_FOLDED:
                System.out.println("Spelare foldar");
                break;

            case GAME_ENDED:
                System.out.println("Spelet är över");
                break;

            case ROUND_CHANGED:
                System.out.println("Ny runda");
                break;
        }
    }
}


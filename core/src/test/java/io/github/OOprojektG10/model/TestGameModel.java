package io.github.OOprojektG10.model;

import java.util.ArrayList;
import java.util.List;

public class TestGameModel extends GameModel {
    private List<Player> testPlayers;

    public TestGameModel(Deck deck, ArrayList<Difficulty> difficulties, int initialBlind) {
        super(deck, difficulties, initialBlind);
        testPlayers = new ArrayList<>(super.getPlayers());
    }

    @Override
    public List<Player> getPlayers() {
        return testPlayers == null ? super.getPlayers() : testPlayers;
    }

    public void replacePlayer(int index, Player player) {
        testPlayers.set(index, player);
    }
}

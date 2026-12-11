package io.github.OOprojektG10.model.playerstates;

import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.PlayerState;

public class Folded implements PlayerState {
    @Override
    public String get_stateString(Player player) {
        return "Folded";
    }

    @Override
    public void fold(Player player) {

    }

    @Override
    public int call(Player player, int bet) {
        return -1;
    }

    @Override
    public void check(Player player) {

    }

    @Override
    public int raise(Player player, int bet) {
        return -1;
    }
}

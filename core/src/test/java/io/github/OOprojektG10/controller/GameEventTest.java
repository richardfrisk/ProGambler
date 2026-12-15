package io.github.OOprojektG10.controller;

import io.github.OOprojektG10.controller.GameEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameEventTest {

    @Test
    void enumContainsSixSupportedEvents() {
        assertEquals(6, GameEvent.values().length);
    }

    @Test
    void playerRaisedEventExists() {
        assertNotNull(GameEvent.PLAYER_RAISED);
    }

    @Test
    void playerCalledEventExists() {
        assertNotNull(GameEvent.PLAYER_CALLED);
    }

    @Test
    void playerFoldedEventExists() {
        assertNotNull(GameEvent.PLAYER_FOLDED);
    }

    @Test
    void playerAllInEventExists() {
        assertNotNull(GameEvent.PLAYER_ALLIN);
    }

    @Test
    void roundChangedEventExists() {
        assertNotNull(GameEvent.ROUND_CHANGED);
    }

    @Test
    void gameEndedEventExists() {
        assertNotNull(GameEvent.GAME_ENDED);
    }
}

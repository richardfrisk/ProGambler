package io.github.OOprojektG10.model.playerstates;

import io.github.OOprojektG10.model.Human;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.PlayerState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PlayerStatesTest {

    @Test
    void coversAllPlayerStateActions() {
        Player foldingPlayer = new Human(1000);
        foldingPlayer.fold();
        assertEquals(Move.FOLD, foldingPlayer.get_lastmove());
        assertEquals("Folded", foldingPlayer.get_stateString());

        Player callingPlayer = new Human(1000);
        assertEquals(200, callingPlayer.call(200));
        assertEquals(Move.CALL, callingPlayer.get_lastmove());
        assertEquals("Played", callingPlayer.get_stateString());
        assertEquals(800, callingPlayer.get_chipCount());
        assertEquals(200, callingPlayer.contribution);

        Player checkingPlayer = new Human(1000);
        checkingPlayer.check();
        assertEquals(Move.CHECK, checkingPlayer.get_lastmove());
        assertEquals("Played", checkingPlayer.get_stateString());
        assertEquals(1000, checkingPlayer.get_chipCount());

        Player raisingPlayer = new Human(1000);
        assertEquals(300, raisingPlayer.raiseBy(300));
        assertEquals(Move.RAISE, raisingPlayer.get_lastmove());
        assertEquals("Played", raisingPlayer.get_stateString());
        assertEquals(700, raisingPlayer.get_chipCount());
        assertEquals(300, raisingPlayer.contribution);

        List<PlayerState> inactiveStates = List.of(new Played(), new Folded(), new Out());
        List<String> expectedStates = List.of("Played", "Folded", "OUT");

        for (int i = 0; i < inactiveStates.size(); i++) {
            Player player = new Human(1000);
            player.set_state(inactiveStates.get(i));

            assertEquals(expectedStates.get(i), player.get_stateString());
            assertEquals(-1, player.call(100));
            assertEquals(-1, player.raiseBy(100));
            player.check();
            player.fold();

            assertEquals(expectedStates.get(i), player.get_stateString());
            assertNull(player.get_lastmove());
            assertEquals(1000, player.get_chipCount());
        }
    }

    @Test
    void humanReportsHumanDifficulty() {
        assertEquals("Human", new Human(1000).getDifficulty());
    }
}

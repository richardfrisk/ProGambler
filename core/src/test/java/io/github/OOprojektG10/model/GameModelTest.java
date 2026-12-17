package io.github.OOprojektG10.model ;

import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Bot;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Human;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import org.junit.jupiter.api.Test;
import io.github.OOprojektG10.model.playerstates.Out;
import io.github.OOprojektG10.model.playerstates.Played;
import io.github.OOprojektG10.model.playerstates.Unplayed;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameModelTest {

    @Test
    void createsHumanAndConfiguredBotPlayers() {
        GameModel model = new GameModel(
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );

        assertEquals(2, model.getPlayers().size());
        assertInstanceOf(Human.class, model.getPlayers().get(0));
        assertInstanceOf(Bot.class, model.getPlayers().get(1));
    }

    @Test
    void resetLastActionsClearsMoveAndAmountForEveryPlayer() {
        GameModel model = new GameModel(
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
        Player player = model.getPlayers().get(0);
        player.call(75);

        model.resetLastActions();

        assertNull(player.get_lastmove());
        assertEquals(0, player.getLastActionAmount());
    }@Test
    void advancePlayerMovesToNextPlayer() {
        GameModel model = createModel();

        model.getPlayers().get(0).set_state(new Unplayed());
        model.getPlayers().get(1).set_state(new Unplayed());

        model.getTablePostitions().setCurrentPlayer(0);

        model.advancePlayer();

        assertEquals(1, model.getCurrentPlayer());
    }

    @Test
    void advancePlayerWrapsAroundAtEndOfTable() {
        GameModel model = createModel();

        model.getPlayers().get(0).set_state(new Unplayed());
        model.getPlayers().get(1).set_state(new Unplayed());

        model.getTablePostitions().setCurrentPlayer(1);

        model.advancePlayer();

        assertEquals(0, model.getCurrentPlayer());
    }

    @Test
    void advancePlayerSkipsOutPlayer() {
        GameModel model = createModel();

        model.getPlayers().get(0).set_state(new Played());
        model.getPlayers().get(1).set_state(new Out());

        model.getTablePostitions().setCurrentPlayer(0);

        model.advancePlayer();

        assertEquals(0, model.getCurrentPlayer());
    }

    @Test
    void drawCardConsumesOneCardFromDeck() {
        Deck deck = new Deck();
        GameModel model = new GameModel(
            deck,
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );

        int cardsBefore = deck.getCardsRemaining();

        model.drawCard();

        assertEquals(cardsBefore - 1, deck.getCardsRemaining());
    }

    @Test
    void setChipsOnTableToZeroResetsContributionsAndCurrentBet() {
        GameModel model = createModel();

        model.setContributions(200);
        model.setCurrentBet(100);

        model.setChipsOnTableToZero();

        assertEquals(0, model.getContributions());
        assertEquals(0, model.getCurrentBet());
        assertEquals(0, model.getPot());
    }

    @Test
    void getPlayerStateStringReturnsCorrectState() {
        GameModel model = createModel();

        model.getPlayers().get(0).set_state(new Out());

        assertEquals("OUT", model.getPlayerStateString(0));
    }

    @Test
    void getActivePlayersExcludesOutPlayers() {
        GameModel model = createModel();

        model.getPlayers().get(0).set_state(new Unplayed());
        model.getPlayers().get(1).set_state(new Out());

        assertEquals(1, model.getActivePlayers().size());
    }

    @Test
    void activePlayersCountOnlyCountsPlayedAndUnplayedPlayers() {
        GameModel model = createModel();

        model.getPlayers().get(0).set_state(new Played());
        model.getPlayers().get(1).set_state(new Out());

        assertEquals(1, model.activePlayersCount());
    }

    @Test
    void getSmallBlindPosReturnsPreviousPlayer() {
        GameModel model = createModel();

        model.getTablePostitions().setBlindCoinPos(0);

        assertEquals(1, model.getSmallBlindPos());
    }

    @Test
    void getSmallBlindPosSkipsOutPlayers() {
        GameModel model = createModel();

        model.getTablePostitions().setBlindCoinPos(0);
        model.getPlayers().get(1).set_state(new Out());

        assertEquals(0, model.getSmallBlindPos());
    }

    @Test
    void handleActedEndsGameWhenOnlyOnePlayerIsActive() {
        GameModel model = createModel();

        model.getPlayers().get(0).set_state(new Played());
        model.getPlayers().get(1).set_state(new Out());
        model.getTablePostitions().setCurrentPlayer(0);

        model.handleActed();

        assertTrue(model.isGameOver());
    }

    @Test
    void handleActedDealsFlopWhenRiverIsEmpty() {
        GameModel model = createModel();

        model.getRiver().clear();

        model.getPlayers().get(0).set_state(new Played());
        model.getPlayers().get(1).set_state(new Played());

        model.getTablePostitions().setDealerPos(1);
        model.getTablePostitions().setCurrentPlayer(0);

        model.handleActed();

        assertEquals(3, model.getRiver().size());
        assertEquals(0, model.getContributions());
    }

    @Test
    void handleActedDealsTurnWhenRiverHasThreeCards() {
        GameModel model = createModel();

        model.getRiver().clear();

        for (int i = 0; i < 3; i++) {
            model.getRiver().add(model.drawCard());
        }

        model.getPlayers().get(0).set_state(new Played());
        model.getPlayers().get(1).set_state(new Played());

        model.getTablePostitions().setDealerPos(1);
        model.getTablePostitions().setCurrentPlayer(0);

        model.handleActed();

        assertEquals(4, model.getRiver().size());
    }

    @Test
    void getPlayersReturnsAnUnmodifiableList() {
        GameModel model = createModel();

        assertThrows(UnsupportedOperationException.class,
            () -> model.getPlayers().set(0, new Human(1000)));
    }

    private GameModel createModel() {
        return new GameModel(
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
    }


}


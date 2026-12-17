package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.playerstates.Folded;
import io.github.OOprojektG10.model.playerstates.Out;
import io.github.OOprojektG10.model.playerstates.Played;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RoundManagerTest {

    @Test
    void dealCardsGivesTwoCardsToEachPlayerAndConsumesDeckCards() {
        Deck deck = new Deck();
        GameModel model = createModel(deck);
        int cardsBeforeDeal = deck.getCardsRemaining();

        new RoundManager(model).dealCards();

        assertEquals(cardsBeforeDeal - model.getPlayers().size() * 2, deck.getCardsRemaining());
        for (Player player : model.getPlayers()) {
            assertNotNull(player.get_hand());
            assertEquals(2, player.get_hand().length);
        }
    }

    @Test
    void dealCardsSkipsPlayersWhoAreOut() {
        Deck deck = new Deck();
        GameModel model = createModel(deck);
        model.getPlayers().get(1).set_state(new Out());
        int cardsBeforeDeal = deck.getCardsRemaining();

        new RoundManager(model).dealCards();

        assertEquals(cardsBeforeDeal - 2, deck.getCardsRemaining());
        assertNotNull(model.getPlayers().get(0).get_hand());
        assertEquals(2, model.getPlayers().get(1).get_hand().length);
    }

    @Test
    void startNewStreetResetsContributionsActionsAndCurrentBet() {
        GameModel model = createModel(new Deck());
        Player human = model.getPlayers().get(0);
        Player bot = model.getPlayers().get(1);
        human.call(20);
        human.contribution = 20;
        bot.contribution = 30;
        bot.set_last_move(Move.RAISE);
        model.setCurrentBet(30);
        model.getTablePostitions().setDealerPos(0);
        model.getTablePostitions().setCurrentPlayer(0);

        new RoundManager(model).startNewStreet();

        assertEquals(0, human.contribution);
        assertEquals(0, bot.contribution);
        assertEquals(0, model.getCurrentBet());
        assertEquals(null, human.get_lastmove());
        assertEquals(null, bot.get_lastmove());
        assertEquals(0, human.getLastActionAmount());
        assertEquals("Unplayed", human.get_stateString());
        assertEquals(1, model.getCurrentPlayer());
    }

    @Test
    void startNewStreetDoesNotResetFoldedPlayers() {
        GameModel model = createModel(new Deck());
        model.getPlayers().get(0).set_state(new Played());
        model.getPlayers().get(1).set_state(new Folded());
        model.getTablePostitions().setDealerPos(0);
        model.getTablePostitions().setCurrentPlayer(0);

        new RoundManager(model).startNewStreet();

        assertEquals("Unplayed", model.getPlayers().get(0).get_stateString());
        assertEquals("Folded", model.getPlayers().get(1).get_stateString());
        assertEquals(0, model.getCurrentPlayer());
    }@Test
    void startNewStreetSkipsOutPlayer() {
        GameModel model = createModel(new Deck());

        Player human = model.getPlayers().get(0);
        Player bot = model.getPlayers().get(1);

        model.getTablePostitions().setDealerPos(1);
        model.getTablePostitions().setCurrentPlayer(0);

        human.set_state(new Out());
        bot.set_state(new Played());

        new RoundManager(model).startNewStreet();

        assertEquals(1, model.getCurrentPlayer());
        assertEquals("OUT", human.get_stateString());
        assertEquals("Unplayed", bot.get_stateString());
    }



    private GameModel createModel(Deck deck) {
        return new GameModel(
            1000,
            deck,
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
    }
}

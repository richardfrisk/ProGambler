package io.github.OOprojektG10.model.gamemodelHelper;

import io.github.OOprojektG10.model.Card;
import io.github.OOprojektG10.model.Deck;
import io.github.OOprojektG10.model.Difficulty;
import io.github.OOprojektG10.model.GameModel;
import io.github.OOprojektG10.model.Player;
import io.github.OOprojektG10.model.playerstates.Folded;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayoutServiceTest {

    @Test
    void selectsPlayerWithBestHand() {
        GameModel model = createModel();
        model.getRiver().clear();
        model.getRiver().addAll(List.of(
            card("2", "Hearts"),
            card("3", "Diamonds"),
            card("4", "Clubs")
        ));
        Player human = model.getPlayers().get(0);
        Player bot = model.getPlayers().get(1);
        human.set_hand(card("5", "Spades"), card("6", "Spades"));
        bot.set_hand(card("A", "Clubs"), card("A", "Diamonds"));

        ArrayList<Player> winners = new PayoutService(model).getWinner(model.getPlayers());

        assertEquals(List.of(human), winners);
    }

    @Test
    void returnsEmptyWinnerListForNoPlayers() {
        GameModel model = createModel();

        assertTrue(new PayoutService(model).getWinner(new ArrayList<>()).isEmpty());
    }

    @Test
    void paysPotToOnlyActivePlayer() {
        GameModel model = createModel();
        Player human = model.getPlayers().get(0);
        Player bot = model.getPlayers().get(1);
        bot.set_state(new Folded());
        int chipsBefore = human.get_chipCount();

        new PayoutService(model).payOut();

        assertEquals(chipsBefore + model.getPot(), human.get_chipCount());
    }

    @Test
    void doesNotChangeStacksWhenThereAreNoActivePlayers() {
        GameModel model = createModel();
        for (Player player : model.getPlayers()) {
            player.set_state(new Folded());
        }
        int[] chipsBefore = model.getPlayers().stream()
            .mapToInt(Player::get_chipCount)
            .toArray();

        new PayoutService(model).payOut();

        for (int i = 0; i < chipsBefore.length; i++) {
            assertEquals(chipsBefore[i], model.getPlayers().get(i).get_chipCount());
        }
    }

    @Test
    void handlesMultipleActivePlayersWithoutChangingStacksWhenPotIsEmpty() {
        GameModel model = createModel();
        int[] chipsBefore = model.getPlayers().stream()
            .mapToInt(Player::get_chipCount)
            .toArray();

        new PayoutService(model).payOut();

        for (int i = 0; i < chipsBefore.length; i++) {
            assertEquals(chipsBefore[i], model.getPlayers().get(i).get_chipCount());
        }
    }

    private GameModel createModel() {
        GameModel model = new GameModel(
            1000,
            new Deck(),
            new ArrayList<>(List.of(Difficulty.Easy)),
            100
        );
        model.getRiver().clear();
        model.getRiver().addAll(List.of(
            card("2", "Hearts"),
            card("3", "Diamonds"),
            card("4", "Clubs")
        ));
        return model;
    }@Test
    void returnsBothPlayersWhenHandsAreTied() {
        GameModel model = createModel();

        model.getRiver().clear();
        model.getRiver().addAll(List.of(
            card("10", "Hearts"),
            card("J", "Hearts"),
            card("Q", "Hearts"),
            card("K", "Hearts"),
            card("A", "Hearts")
        ));

        Player human = model.getPlayers().get(0);
        Player bot = model.getPlayers().get(1);

        human.set_hand(card("2", "Clubs"), card("3", "Clubs"));
        bot.set_hand(card("4", "Diamonds"), card("5", "Diamonds"));

        ArrayList<Player> winners =
            new PayoutService(model).getWinner(model.getPlayers());

        assertEquals(2, winners.size());
        assertTrue(winners.contains(human));
        assertTrue(winners.contains(bot));
    }

    @Test
    void doesNotIncludeFoldedPlayerAmongWinners() {
        GameModel model = createModel();

        Player human = model.getPlayers().get(0);
        Player bot = model.getPlayers().get(1);

        human.set_hand(card("5", "Spades"), card("6", "Spades"));
        bot.set_hand(card("A", "Clubs"), card("A", "Diamonds"));

        bot.set_state(new Folded());

        ArrayList<Player> activePlayers = model.getActivePlayers();

        ArrayList<Player> winners =
            new PayoutService(model).getWinner(activePlayers);

        assertEquals(1, winners.size());
        assertTrue(winners.contains(human));
        assertTrue(!winners.contains(bot));
    }


    private Card card(String rank, String suit) {
        return new Card(rank, suit);
    }
}

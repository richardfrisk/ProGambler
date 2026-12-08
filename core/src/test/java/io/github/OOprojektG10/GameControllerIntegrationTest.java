
package io.github.OOprojektG10;

import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.*;
import io.github.OOprojektG10.model.gamemodelHelper.BettingManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerIntegrationTest {

    @Test
    void controllerAndRealModelCanCheck() {

        // Skapa riktiga spelare
        ArrayList<Player> players = new ArrayList<>();
        players.add(new Player(1000));
        players.add(new Player(1000));
        players.add(new Player(1000));

        // Skapa den riktiga spelmodellen
        GameModel model = new GameModel(
            1000,
            new Deck(),
            players,
            100
        );

        // Skapa den riktiga controllern
        GameController controller = new GameController(model, new BettingManager(model));

        // Spara vilken spelare som ska agera
        Player currentPlayer =
            model.getPlayers().get(model.getCurrentPlayer());

        // Utför handlingen via controllern
        controller.playerCalls();

        // Kontrollera resultatet
        assertEquals(
            Move.CHECK,
            currentPlayer.get_lastmove(),
            "Spelaren skulle ha checkat"
        );

        assertEquals(
            "Played",
            currentPlayer.get_stateString(),
            "Spelaren skulle ha fått state Played"
        );
    }


    @Test
    void controllerAndRealModelCanCall() {

        ArrayList<Player> players = new ArrayList<>();
        players.add(new Player(1000));
        players.add(new Player(1000));
        players.add(new Player(1000));

        GameModel model = new GameModel(
            1000, new Deck(), players, 100
        );

        GameController controller = new GameController(model);

        // Första handlingen startar blindshanteringen.
        controller.playerCalls();

        // Hämta nästa spelare som ska agera.
        Player caller =
            model.getPlayers().get(model.getCurrentPlayer());

        // Spara spelarens chips och tidigare bidrag.
        int chipsBefore = caller.get_chipCount();
        int contributionBefore = caller.contribution;

        // Beräkna hur mycket spelaren faktiskt behöver betala.
        int amountToCall =
            model.getCurrentBet() - contributionBefore;

        // Spelaren synar via controllern.
        controller.playerCalls();

        // Kontrollera att rätt handling utfördes.
        assertEquals(Move.CALL, caller.get_lastmove());
        assertEquals("Played", caller.get_stateString());

        // Spelarens totala bidrag ska motsvara currentBet.
        assertEquals(model.getCurrentBet(), caller.contribution);

        // Kontrollera att endast mellanskillnaden betalades.
        assertEquals(
            chipsBefore - amountToCall,
            caller.get_chipCount()
        );
    }


    @Test
    void controllerAndRealModelCanRaise() {

        ArrayList<Player> players = new ArrayList<>();
        players.add(new Player(1000));
        players.add(new Player(1000));
        players.add(new Player(1000));

        GameModel model = new GameModel(
            1000, new Deck(), players, 100
        );

        GameController controller = new GameController(model);

        // Första handlingen startar blindshanteringen.
        controller.playerCalls();

        // Hämta nästa spelare som ska agera.
        Player raiser =
            model.getPlayers().get(model.getCurrentPlayer());

        int chipsBefore = raiser.get_chipCount();
        int contributionBefore = raiser.contribution;

        // Spelaren höjer till 200.
        int raiseTo = 200;
        int amountToRaise = raiseTo - contributionBefore;

        controller.playerRaises(raiseTo);

        // Kontrollera att spelaren verkligen höjde.
        assertEquals(Move.RAISE, raiser.get_lastmove());
        assertEquals("Played", raiser.get_stateString());

        // Spelarens bidrag ska nu vara 200.
        assertEquals(raiseTo, raiser.contribution);

        // Kontrollera att rätt antal chips drogs.
        assertEquals(
            chipsBefore - amountToRaise,
            raiser.get_chipCount()
        );

        // Kontrollera att modellens aktuella bet uppdaterades.
        assertEquals(raiseTo, model.getCurrentBet());
    }


    @Test
    void controllerAndRealModelCanFold() {

        ArrayList<Player> players = new ArrayList<>();
        players.add(new Player(1000));
        players.add(new Player(1000));
        players.add(new Player(1000));

        GameModel model = new GameModel(
            1000, new Deck(), players, 100
        );

        GameController controller = new GameController(model);

        // Första handlingen startar blindshanteringen.
        controller.playerCalls();

        // Hämta nästa spelare som ska agera.
        Player folder =
            model.getPlayers().get(model.getCurrentPlayer());

        int chipsBefore = folder.get_chipCount();
        int contributionBefore = folder.contribution;

        // Spelaren foldar via controllern.
        controller.playerFolds();

        // Kontrollera att spelaren foldade.
        assertEquals(Move.FOLD, folder.get_lastmove());
        assertEquals("Folded", folder.get_stateString());

        // Fold ska inte dra några ytterligare chips.
        assertEquals(chipsBefore, folder.get_chipCount());

        // Spelarens tidigare bidrag ska vara oförändrat.
        assertEquals(contributionBefore, folder.contribution);
    }

}

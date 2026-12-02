
package io.github.OOprojektG10.model;

import io.github.OOprojektG10.model.playerstates.Unplayed;

import java.util.*;

public class GameModel {

    /*
     * Innehåller pot, kortleken, lyssnar på controller efter knapptryck och botarnas drag
     * funktioner: Deala korten, pull card from kortlek
     * spellogik: dvs spelets gång, vem som vinner, när man går bust
     */

    public int pot;
    public int contributions; // den mängd chips som läggs till i poten i slutet av rundan.
    public int currentBet;

    private int blindCoinPos;
    private int bigBlind;
    private int currentPlayer;

    private HandEvaluator handEval = new HandEvaluator();

    protected ArrayList<Card> river = new ArrayList<Card>();
    private Deck deck;

    protected ArrayList<Player> players; // = new ArrayList<Player>();

    // Håller reda på om mörkarna redan har betalats i den aktuella handen.
    private boolean blindsPaid = false;

    public GameModel(int Starting_Chips, Deck deck, ArrayList<Player> players, int initialBlind) {
        setChipsOnTableToZero();

        if (players == null || players.isEmpty()) {
            throw new IllegalArgumentException("The game needs at least one player");
        }

        this.players = players;
        this.deck = deck;

        blindCoinPos = new Random().nextInt(players.size());
        this.bigBlind = initialBlind;
        currentPlayer = (blindCoinPos + 1) % players.size();
        StartGame(this.deck);
    }

    // Hämtar de gemensamma korten på bordet.
    public ArrayList<Card> getRiver() {
        return (ArrayList<Card>) this.river.clone();
    }

    // Räknar antalet spelare som fortfarande är aktiva.
    public int activePlayersCount(ArrayList<Player> players) {
        int count = 0;

        for (Player p : players) {
            if (p.get_stateString().equals("Played") ||
                p.get_stateString().equals("Unplayed")) {
                count++;
            }
        }

        return count;
    }

    // Hämtar alla spelare som fortfarande är aktiva.
    public ArrayList<Player> getActivePlayers() {
        ArrayList<Player> activePlayers = new ArrayList<>();

        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).isActive()) {
                activePlayers.add(players.get(i));
            }
        }

        return activePlayers;
    }

    // Använder HandEvaluator för att bestämma värdet på en spelares hand.
    private Score getHandValue(Card[] hand) {
        return handEval.getHandValue(hand, this.river);
    }

    // Bestämmer vilka spelare som har den vinnande handen.
    public ArrayList<Player> getWinner(ArrayList<Player> players) {
        ArrayList<Integer> winningPlayers = new ArrayList<>();
        ArrayList<Player> winningPlayer = new ArrayList<>();
        ArrayList<Score> hands = new ArrayList<>();

        for (int i = 0; i < players.size(); i++) {
            hands.add(handEval.getHandValue(players.get(i).get_hand(), this.river));
        }

        winningPlayers = handEval.determineWiningHand(hands);

        for (int i = 0; i < winningPlayers.size(); i++) {
            winningPlayer.add(players.get(winningPlayers.get(i)));
        }

        return winningPlayer;
    }

    // Delar ut två kort till varje spelare som inte är ute ur spelet.
    private void dealCards() {
        for (Player player : this.players) {
            if (!player.get_stateString().equals("OUT")) {
                Card c1 = this.deck.drawCard();
                Card c2 = this.deck.drawCard();

                player.set_hand(c1, c2);
            }
        }
    }

    // Drar ett kort från kortleken.
    private static Card drawCard(Deck d) {
        return d.drawCard();
    }

    // Nollställer potten, bidragen och det aktuella bettet.
    public void setChipsOnTableToZero() {
        pot = 0;
        contributions = 0;
        currentBet = 0;
    }

    // Startar en ny hand och delar ut kort.
    private void StartGame(Deck deck) {
        this.deck = deck;
        deck.shuffle();
        dealCards();
        setChipsOnTableToZero();

        // En ny hand börjar, så mörkarna får betalas igen.
        blindsPaid = false;

        PlayRound();
    }

    // Betalar stora och lilla mörken.
    private void payBlinds() {
        int smallBlindCoin = (blindCoinPos - 1 + players.size()) % players.size();

        contributions += players.get(blindCoinPos).pay_chips(bigBlind);
        contributions += players.get(smallBlindCoin).pay_chips(bigBlind / 2);

        currentBet = bigBlind;
    }

    // Går vidare till nästa spelrunda och lägger ut gemensamma kort.
    private void NextRound() {
        if (river.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                river.add(drawCard(this.deck));
            }
        } else if (river.size() < 5) {
            river.add(drawCard(this.deck));
        } else if (river.size() == 5) {
            EndGame();
            return;
        }

        playedPlayersToUnplayed();

        // Nollställer spelarnas bidrag inför nästa bettingrunda.
        for (Player player : players) {
            player.contribution = 0;
            player.resetLastActionAmount();
        }

        currentBet = 0;
        currentPlayer = (blindCoinPos + 1) % players.size();

        PlayRound();
    }

    // Flyttar dealer-knappen till nästa spelare.
    private void moveBlindCoin() {
        blindCoinPos++;
        blindCoinPos = blindCoinPos % players.size();
    }

    // Ökar storleken på mörkarna.
    private void increaseBlind(int chips) {
        bigBlind += chips;
    }

    // Kontrollerar om rundan är färdig eller om spelet ska fortsätta.
    private void PlayRound() {

        // Om endast en spelare är aktiv vinner den potten.
        if (activePlayersCount(this.players) == 1) {
            pot += contributions;

            ArrayList<Player> activePlayers = getActivePlayers();

            if (!activePlayers.isEmpty()) {
                activePlayers.get(0).add_chips(pot);
            }

            EndGame();
            return;
        }

        // Betala mörkarna endast en gång per hand.
        if (river.isEmpty() && !blindsPaid) {
            payBlinds();
            blindsPaid = true;
        }

        // Om alla spelare har agerat går spelet vidare till nästa runda.
        if (allPlayersHavePlayed(this.players)) {
            pot += contributions;
            NextRound();
        }
    }

    // Kontrollerar om alla spelare har gjort sitt drag.
    private Boolean allPlayersHavePlayed(ArrayList<Player> ps) {
        for (Player p : ps) {
            if (p.get_stateString().equals("Unplayed")) {
                return false;
            }
        }

        return true;
    }

    // Återställer spelare som har spelat så att de kan agera i nästa runda.
    private void playedPlayersToUnplayed() {
        for (Player player : this.players) {
            if (player.get_stateString().equals("Played")) {
                player.set_state(new Unplayed());
            }
        }
    }

    // Hanterar spelarens drag från controllern.
    public void act(Player caller, Move action, int raiseTo) {

        if (caller == null || players.isEmpty()) {
            return;
        }

        if (currentPlayer < 0 || currentPlayer >= players.size()) {
            return;
        }

        // Kontrollerar att det är rätt spelares tur.
        if (!caller.equals(players.get(currentPlayer))) {
            return;
        }

        if (!caller.get_stateString().equals("Unplayed")) {
            return;
        }

        Player p = caller;

        // Räknar ut hur mycket spelaren behöver betala för att syna.
        int amountToCall = currentBet - p.contribution;

        switch (action) {

            case FOLD:
                p.fold();
                advancePlayer();
                break;

            case CHECK:
                if (amountToCall == 0) {
                    p.check();
                    advancePlayer();
                } else {
                    throw new IllegalStateException(
                        "Cannot check when there is a bet to call"
                    );
                }
                break;

            case CALL:
                if (amountToCall == 0) {
                    p.check();
                } else {
                    contributions += p.call(amountToCall);
                }

                advancePlayer();
                break;

            case RAISE:
                if (raiseTo > currentBet) {
                    playedPlayersToUnplayed();

                    int amountToRaise = raiseTo - p.contribution;

                    contributions += p.raiseBy(amountToRaise);
                    currentBet = p.contribution;

                    advancePlayer();
                } else {
                    throw new IllegalArgumentException("Input valid raise amount");
                }
                break;

            default:
                throw new IllegalArgumentException("Invalid action, in act()");
        }

        PlayRound();
    }

    // Flyttar turen till nästa spelare som fortfarande ska agera.
    private void advancePlayer() {
        for (int i = 0; i < players.size(); i++) {
            currentPlayer = (currentPlayer + 1) % players.size();

            if (players.get(currentPlayer).get_stateString().equals("Unplayed")) {
                return;
            }
        }
    }

    // Kontrollerar om det finns några spelare som ännu inte har agerat.
    private boolean noUnplayedPlayers() {
        for (Player p : players) {
            if (p.get_stateString().equals("Unplayed")) {
                return false;
            }
        }

        return true;
    }

    // Hämtar tillståndet för spelaren på ett visst index.
    private String getPlayerStateString(int i) {
        return players.get(i).get_stateString();
    }

    // Hämtar potten.
    public int getPot() {
        return pot;
    }

    // Hämtar spelarnas totala bidrag.
    public int getContributions() {
        return contributions;
    }

    // Hämtar det aktuella bettet.
    public int getCurrentBet() {
        return currentBet;
    }

    // Hämtar positionen för mörken.
    public int getBlindCoinPos() {
        return blindCoinPos;
    }

    // Hämtar storleken på stora mörken.
    public int getBigBlind() {
        return bigBlind;
    }

    // Hämtar indexet för spelaren vars tur det är.
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    // Hämtar dealer-positionen.
    public int getDealerPos() {
        return blindCoinPos;
    }

    // Hämtar alla spelare.
    public ArrayList<Player> getPlayers() {
        return players;
    }

    // Avslutar handen, delar ut potten och startar en ny hand.
    private void EndGame() {

        // Ger potten till vinnaren eller vinnarna.
        if (activePlayersCount(this.players) > 1) {
            ArrayList<Player> winners = getWinner(getActivePlayers());

            if (!winners.isEmpty()) {
                int winnings = pot / winners.size();

                for (Player winner : winners) {
                    winner.add_chips(winnings);
                }
            }
        }

        setChipsOnTableToZero();
        river.clear();

        for (Player player : this.players) {
            if (player.get_stateString().equals("OUT")) {
                continue;
            }

            player.set_state(new Unplayed());
            player.contribution = 0;
            player.resetLastActionAmount();
        }

        moveBlindCoin();
        StartGame(new Deck());
    }

    /*
     * -- DEPRECATED --
     *
     * private static void nextTurn(){
     *     // Byter turen till nästa spelarens tur i listan med ospelade turer.
     *     // Player klassen kan ha en state som heter "Played" vilket indikerar till GameModel
     *     // när rundan är över.
     *     // När alla spelare har en annan state än "Unplayed", gå till nästa runda.
     * }
     *
     * private static void aPlayerRaised(){
     *     // Sätt det nya bettet som måste callas/raisas och lägg till i contributions.
     *     nextTurn();
     * }
     *
     * private static void aPlayerCalled(){
     *     // lägg till bettet i contributions
     *     nextTurn();
     * }
     *
     * private static void aPlayerFolded(){
     *     // sätt dess players state till "folded"
     *     nextTurn();
     * }
     */
}

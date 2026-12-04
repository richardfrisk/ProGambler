package io.github.OOprojektG10.model;

import io.github.OOprojektG10.model.playerstates.Unplayed;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class GameModel {
    private static final long BOT_TURN_DELAY_MILLIS = 4000;

    /* Innehåller pot, kortleken, lyssnar på controller efter knapptryck och botarnas drag
funktioner: Deala korten, pull card from kortlek
spellogik: dvs spelets gång, vem som vinner, när man går bust*/
    private int pot;
    private int contributions; //den mängd chips som läggs till i poten i slutet av rundan.
    private int currentBet;
    private int blindCoinPos;
    private int bigBlind;
    private int currentPlayer;
    private HandEvaluator handEval = new HandEvaluator();
    private final int dealerPos;
    private final ScheduledExecutorService botScheduler =
        Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "bot-turn-scheduler");
            thread.setDaemon(true);
            return thread;
        });
    private final AtomicBoolean botTurnReady = new AtomicBoolean();
    private ScheduledFuture<?> pendingBotTurn;
    private int scheduledBotIndex = -1;
    private boolean botTurnScheduled;
    private boolean disposed;

    private ArrayList<Card> river = new ArrayList<Card>();
    private Deck deck;

    private ArrayList<Player> players; //= new ArrayList<Player>();

    public GameModel(int Starting_Chips, Deck deck, ArrayList<Player> players, int initialBlind){
        setChipsOnTableToZero();
        blindCoinPos = new Random().nextInt(players.size());
        this.bigBlind = initialBlind;
        currentPlayer = (getBlindCoinPos() + 1) % players.size();
        dealerPos = (getBlindCoinPos() - 2 + players.size()) % players.size(); // För att fixa bugg med index som tex -2

        this.deck = deck;
        this.players = players;

        StartGame(this.deck);
    }

    public ArrayList<Card> getRiver() {
        return this.river;
    }

    public int activePlayersCount(ArrayList<Player> players){
        int count = 0;
        for (Player p : players){
            if (p.get_stateString().equals("Played") || p.get_stateString().equals("Unplayed")){
                count++;
            }
        }
        return count;
    }

    public ArrayList<Player> getActivePlayers() {
        ArrayList<Player> activePlayers = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            if(players.get(i).isActive()){
                activePlayers.add(players.get(i));
            }
        }
        return activePlayers;
    }

    private Score getHandValue(Card[] hand){
        return(handEval.getHandValue(hand, this.river));
    }

    public ArrayList<Player> getWinner(ArrayList<Player> players){
        ArrayList<Integer> winningPlayers = new ArrayList<>();
        ArrayList<Player> winningPlayer = new ArrayList<>();
        ArrayList<Score> hands = new ArrayList<Score>();
        for (int i = 0; i < players.size(); i++){
            hands.add(handEval.getHandValue(players.get(i).get_hand(), this.river));
        }
        winningPlayers = handEval.determineWiningHand(hands);
        for (int i = 0; i < winningPlayer.size(); i++) {
            winningPlayer.add(players.get(winningPlayers.get(i)));
        }
        return winningPlayer;
    }

    private void dealCards(){
        for (Player player : this.getPlayers()){
            if (!player.get_stateString().equals("OUT")){
                Card c1 = this.deck.drawCard();
                Card c2 = this.deck.drawCard();

                player.set_hand(c1, c2);

            }
        }
    }

    private static Card drawCard(Deck d){
        return d.drawCard();
    }

    public void setChipsOnTableToZero(){
        pot = 0;
        contributions = 0;
        currentBet = 0;
    }

    private void StartGame(Deck deck){
        deck.shuffle();
        dealCards();
        setChipsOnTableToZero();
        payBlinds();
        //moveBlindCoin(); // flyttat till end game
        PlayRound();
        playBots();
    }

    private void payBlinds() {
        int smallBlindCoin = (getBlindCoinPos() -1);
        if (smallBlindCoin < 0){
            smallBlindCoin = getPlayers().size() - 1;
        }
        contributions = getContributions() + getPlayers().get(getBlindCoinPos()).pay_chips(getBigBlind());
        contributions = getContributions() + getPlayers().get(smallBlindCoin).pay_chips(getBigBlind() /2);
        currentBet = getBigBlind();
    }

    private void startNewStreet() {
        for (Player player : getPlayers()) {
            player.contribution = 0;
        }
        playedPlayersToUnplayed();
        resetLastActions();
        currentBet = 0;
        currentPlayer = getDealerPos()+1;
        if (!getPlayerStateString(currentPlayer).equals("Unplayed")) {
            advancePlayer();
        }
    }

    private void NextRound(){
        if (river.isEmpty()){
            for (int i = 0; i < 3; i++) {
                river.add(drawCard(this.deck));
            }

        } else if (river.size() < 5) {
            river.add(drawCard(this.deck));
        } else {
            EndGame();
            return;
        }
        startNewStreet();
        PlayRound();

    }

    private void resetLastActions() {
        for (Player player : players) {
            player.set_last_move(null);
            player.resetLastActionAmount();
        }
    }

    private void moveBlindCoin() {
        blindCoinPos = getBlindCoinPos() + 1;
        blindCoinPos = getBlindCoinPos() % getPlayers().size();
    }

    private void increaseBlind(int chips){
        bigBlind = getBigBlind() + chips;
    }

    private void PlayRound(){
        /*
        if (river.isEmpty()) {
            payBlinds();
            playedPlayersToUnplayed();
        } */

        if (activePlayersCount(this.getPlayers()) == 1) {
            pot = getPot() + getContributions();
            if (!getPlayers().get(getCurrentPlayer()).get_stateString().equals("Unplayed") &&
                !getPlayers().get(getCurrentPlayer()).get_stateString().equals("Played")){
                advancePlayer();
            }
            getPlayers().get(getCurrentPlayer()).add_chips(getPot());
            EndGame();
            return;
        }

        if (allPlayersHavePlayed(getPlayers())) {
            pot = getPot() + getContributions();
            currentPlayer = getDealerPos();
            if (!getPlayers().get(getCurrentPlayer()).get_stateString().equals("Unplayed") &&
                !getPlayers().get(getCurrentPlayer()).get_stateString().equals("Played")){
                advancePlayer();
            }
            NextRound();
            return;
        }

        if  (river.isEmpty()) {
            currentPlayer = getBlindCoinPos() + 1;
            currentPlayer = getCurrentPlayer() % getPlayers().size();
            if (!getPlayerStateString(getCurrentPlayer()).equals("Unplayed")){
                advancePlayer();
            }
        } else {
            if (!getPlayerStateString(getCurrentPlayer()).equals("Unplayed")) {
                advancePlayer();
            }
        }

    }

    public void act(Player caller, Move action, int raiseTo) {
        if (!caller.get_stateString().equals("Unplayed") || !caller.equals(getPlayers().get(getCurrentPlayer()))){
            return;
        }

        if (!getPlayerStateString(getCurrentPlayer()).equals("Unplayed")){
            advancePlayer();
        }
        Player p = getPlayers().get(getCurrentPlayer());

        int amountToCall = getCurrentBet() - p.contribution;

        switch (action){
            case FOLD -> {
                p.fold();
                advancePlayer();
            }
            case CHECK -> {
                if (amountToCall == 0){
                    p.check();
                    advancePlayer();
                } else {
                    act(caller, Move.CALL, raiseTo);
                }
            }
            case CALL -> {
                if (amountToCall == 0){ act(caller, Move.CHECK, raiseTo);
                } else {
                    contributions = getContributions() + p.call(amountToCall);
                    advancePlayer();
                }
            }
            case RAISE -> {
                if (raiseTo > getCurrentBet()) {
                    playedPlayersToUnplayed();
                    contributions = getContributions() + p.raiseBy(raiseTo - p.contribution);
                    currentBet = p.contribution;
                    advancePlayer();
                } else {
                    throw new RuntimeException("Invalid raise amount: " + raiseTo + " by Player " + getCurrentPlayer());
                }
            }
            default -> throw new RuntimeException("Invalid action, in act()");
        }
        PlayRound();
        playBots();
    }



    private void playBots() {
        if (disposed || botTurnScheduled) {
            return;
        }

        Player player = getPlayers().get(getCurrentPlayer());
        if (!(player instanceof Bot) || !player.get_stateString().equals("Unplayed")) {
            return;
        }

        scheduledBotIndex = currentPlayer;
        botTurnScheduled = true;
        pendingBotTurn = botScheduler.schedule(
            () -> botTurnReady.set(true),
            BOT_TURN_DELAY_MILLIS,
            TimeUnit.MILLISECONDS
        );
    }

    public void updateBotTurn() {
        if (disposed || !botTurnReady.compareAndSet(true, false)) {
            return;
        }

        int botIndex = scheduledBotIndex;
        pendingBotTurn = null;
        botTurnScheduled = false;

        if (botIndex < 0 || botIndex >= getPlayers().size()
            || botIndex != currentPlayer) {
            playBots();
            return;
        }

        Player player = getPlayers().get(botIndex);
        if (player instanceof Bot && player.get_stateString().equals("Unplayed")) {
            ((Bot) player).makeMove(this);
        } else {
            playBots();
        }
    }

    public void dispose() {
        disposed = true;
        botTurnReady.set(false);
        if (pendingBotTurn != null) {
            pendingBotTurn.cancel(false);
        }
        botScheduler.shutdownNow();
    }

    private Boolean allPlayersHavePlayed(ArrayList<Player> ps){
        for (Player p : ps){
            if (p.get_stateString().equals("Unplayed")){
                return false;
            }
        }
        return true;
    }

    private void EndGame(){
        //give pot the winning player. The only player left without the state "Fold" or "Busted" or with best hand
        if (activePlayersCount(this.players) > 1) {
            ArrayList<Player> winners = getWinner(getActivePlayers());
            for (int i = 0; i < winners.size(); i++) {
                winners.get(i).add_chips(pot/winners.size());
            }
        }

        setChipsOnTableToZero();
        river.clear();
        for (Player player : this.getPlayers()) {
            if (player.get_stateString().equals("OUT")){ continue; }
            player.set_state(new Unplayed());
        }
        resetLastActions();
        moveBlindCoin(); // flyttar blinds här istället
        StartGame(new Deck());
    }

    private void playedPlayersToUnplayed(){
        for (Player player : this.getPlayers()) {
            if (player.get_stateString().equals("Played")){ player.set_state(new Unplayed()); }
        }
    }

    private void advancePlayer() {
        currentPlayer = getCurrentPlayer() + 1;
        currentPlayer = getCurrentPlayer() % getPlayers().size();
        if (!getPlayers().get(getCurrentPlayer()).get_stateString().equals("Unplayed") &&
            !noUnplayedPlayers()){
            advancePlayer();
        }
        if (noUnplayedPlayers() &&
            !getPlayers().get(getCurrentPlayer()).get_stateString().equals("Played")){
            advancePlayer();
        }
    }

    private boolean noUnplayedPlayers() {
        for (Player p : getPlayers()) {
            if (p.get_stateString().equals("Unplayed")){
                return false;
            }
        }
        return true;
    }

    private String getPlayerStateString(int i) {
        return getPlayers().get(i).get_stateString();
    }

    public int getPot() {
        return pot;
    }

    public int getContributions() {
        return contributions;
    }

    public int getCurrentBet() {
        return currentBet;
    }

    public int getBlindCoinPos() {
        return blindCoinPos;
    }

    public int getBigBlind() {
        return bigBlind;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public int getDealerPos() {
        return dealerPos;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    /* -- DEPRECATED --
    private static void nextTurn(){
        // Byter turen till nästa spelarens tur i listan med ospelade turer.
        //Player klassen kan ha en state som heter "played" vilket indikerar till GameModel när rundan är över.
        //När alla spelare har en annan state än "unplayed", gå till nästa runda.
    }





    private static void aPlayerRaised(){
        //Sätt det nya bettet som måste callas/raisas och lägg till i contributions.
        nextTurn();
    }

    private static void aPlayerCalled(){
        //lägg till bettet i contributions
        nextTurn();
    }

    private static void aPlayerFolded(){
        //sätt dess players state till "folded"
        nextTurn();
    }
*/
}

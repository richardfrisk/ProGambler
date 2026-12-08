package io.github.OOprojektG10.model;

import io.github.OOprojektG10.model.gamemodelHelper.*;
import io.github.OOprojektG10.model.playerstates.Unplayed;

import java.util.*;

public class GameModel {

    /* Innehåller pot, kortleken, lyssnar på controller efter knapptryck och botarnas drag
funktioner: Deala korten, pull card from kortlek
spellogik: dvs spelets gång, vem som vinner, när man går bust*/
    private int pot;
    private int contributions; //den mängd chips som läggs till i poten i slutet av rundan.
    private int currentBet;
    private int bigBlind;
    private HandEvaluator handEval = new HandEvaluator();
    private boolean botsRunning = false;

    // Helpers
    private PayoutService payoutService;
    private BotRunner botRunner;
    private RoundManager dealer;
    private TablePositions tPositions;

    private ArrayList<Card> river = new ArrayList<>();
    private Deck deck;

    private ArrayList<Player> players; //= new ArrayList<Player>();

    public GameModel(int Starting_Chips, Deck deck, ArrayList<Player> players, int initialBlind){
        setChipsOnTableToZero();
        this.bigBlind = initialBlind;
         // För att fixa bugg med index som tex -2

        this.deck = deck;
        this.players = players;

        this.tPositions = new TablePositions(this);
        this.payoutService = new PayoutService(this);
        this.botRunner = new BotRunner(this);
        this.dealer = new RoundManager(this);

        StartGame(this.deck);
    }


    public Card drawCard(){
        return deck.drawCard();
    }

    public void setChipsOnTableToZero(){
        pot = 0;
        contributions = 0;
        currentBet = 0;
    }

    private void StartGame(Deck deck){
        tPositions.setDealerPos((getBlindCoinPos() - 2 + players.size()) % players.size());
        this.deck = deck;
        this.deck.shuffle();
        dealer.dealCards();
        setChipsOnTableToZero();
        payBlinds();
        tPositions.setCurrentPlayer((getBlindCoinPos() + 1) % getPlayers().size());
        PlayRound();
        botRunner.playBots();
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

    private void NextRound(){
        if (river.isEmpty()){
            for (int i = 0; i < 3; i++) {
                river.add(drawCard());
            }

        } else if (river.size() < 5) {
            river.add(drawCard());
        } else {
            EndGame();
            return;
        }
        dealer.startNewStreet();
        PlayRound();

    }

    public void resetLastActions() {
        for (Player player : players) {
            player.set_last_move(null);
            player.resetLastActionAmount();
        }
    }

    private void PlayRound(){
        /*
        if (river.isEmpty()) {
            payBlinds();
            playedPlayersToUnplayed();
        } */

        if (activePlayersCount(this.getPlayers()) == 1) {
            pot = getPot() + getContributions();
            contributions = 0;
            if (!getPlayers().get(getCurrentPlayer()).get_stateString().equals("Unplayed") &&
                !getPlayers().get(getCurrentPlayer()).get_stateString().equals("Played")){
                advancePlayer();
            }
           // getPlayers().get(getCurrentPlayer()).add_chips(getPot());
            EndGame();
            return;
        }

        if (noUnplayedPlayers()) {
            pot = getPot() + getContributions();
            contributions = 0;
            if (!getPlayers().get(getCurrentPlayer()).get_stateString().equals("Unplayed") &&
                !getPlayers().get(getCurrentPlayer()).get_stateString().equals("Played")){
                advancePlayer();
            }
            NextRound();
            return;
        }


        if (!getPlayerStateString(getCurrentPlayer()).equals("Unplayed")){
                advancePlayer();
            }
        else {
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
            case FOLD -> currentPlayerFold(p);
            case CHECK -> currentPlayerCheck(caller, raiseTo, amountToCall, p);
            case CALL -> currentPlayerCall(caller, raiseTo, amountToCall, p);
            case RAISE -> currentPlayerRaise(raiseTo, p);
            default -> throw new RuntimeException("Invalid action, in act()");
        }
        PlayRound();
        botRunner.playBots();
    }

    private void currentPlayerFold(Player p) {
        p.fold();
        advancePlayer();
    }

    private void currentPlayerCheck(Player caller, int raiseTo, int amountToCall, Player p) {
        if (amountToCall == 0){
            p.check();
            advancePlayer();
        } else {
            act(caller, Move.CALL, raiseTo);
        }
    }

    private void currentPlayerCall(Player caller, int raiseTo, int amountToCall, Player p) {
        if (amountToCall == 0){ act(caller, Move.CHECK, raiseTo);
        } else {
            contributions = getContributions() + p.call(amountToCall);
            advancePlayer();
        }
    }

    private void currentPlayerRaise(int raiseTo, Player p) {
        if (raiseTo > getCurrentBet()) {
            playedPlayersToUnplayed();
            contributions = getContributions() + p.raiseBy(raiseTo - p.contribution);
            currentBet = p.contribution;
            advancePlayer();
        } else {
            throw new RuntimeException("Invalid raise amount: " + raiseTo + " by Player " + getCurrentPlayer());
        }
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
        if (activePlayersCount(this.players) >= 1) {
            ArrayList<Player> winners = payoutService.getWinner(getActivePlayers());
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


    public void moveBlindCoin() {
        tPositions.setBlindCoinPos((tPositions.getBlindCoinPos() + 1) % getPlayers().size());
    }

    public void increaseBlind(int chips){
        setBigBlind(getBigBlind() + chips);
    }

    public void playedPlayersToUnplayed(){
        for (Player player : this.getPlayers()) {
            if (player.get_stateString().equals("Played")){ player.set_state(new Unplayed()); }
        }
    }

    public void advancePlayer() {
        tPositions.setCurrentPlayer((tPositions.getCurrentPlayer() + 1) % getPlayers().size());
        if (!getPlayers().get(tPositions.getCurrentPlayer()).get_stateString().equals("Unplayed") &&
            !noUnplayedPlayers()){
            advancePlayer();
        }
        if (noUnplayedPlayers() &&
            !getPlayers().get(tPositions.getCurrentPlayer()).get_stateString().equals("Played")){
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

    public String getPlayerStateString(int i) {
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

    public int getBigBlind() {
        return bigBlind;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void setBigBlind(int i) {
        bigBlind = i;
    }

    public void setCurrentBet(int currentBet) {
        this.currentBet = currentBet;
    }

    public ArrayList<Player> getActivePlayers() {
        ArrayList<Player> activePlayers = new ArrayList<>();
        for (Player player : players) {
            if (player.isActive()) {
                activePlayers.add(player);
            }
        }
        return activePlayers;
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

    public int getDealerPos() {
        return tPositions.getDealerPos();
    }

    public int getBlindCoinPos() {
        return tPositions.getBlindCoinPos();
    }

    public int getCurrentPlayer() {
        return tPositions.getCurrentPlayer();
    }
}

package io.github.OOprojektG10.model;

import io.github.OOprojektG10.model.gamemodelHelper.*;
import io.github.OOprojektG10.model.playerstates.Out;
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
    private boolean gameOver;

    // Helpers
    private PayoutService payoutService;
    private BotRunner botRunner;
    private RoundManager dealer;
    private TablePositions tPositions;

    private ArrayList<Card> river = new ArrayList<>();
    private Deck deck;

    private ArrayList<Player> players = new ArrayList<Player>();

    public GameModel(int Starting_Chips, Deck deck,ArrayList<Difficulty> difficulties , int initialBlind){
        setChipsOnTableToZero();
        this.bigBlind = initialBlind;

        this.gameOver = false;

        this.deck = deck;
        this.players.add(new Human(1000));
        for (Difficulty difficulty : difficulties) {
            Bot bot = BotFactory.createBot(1000, difficulty);
            this.players.add(bot);
        }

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
        for (Player player : getPlayers()) {
            player.contribution = 0;
        }
        payBlinds();
        tPositions.setCurrentPlayer((getBlindCoinPos() + 1) % getPlayers().size());
        PlayRound();
        botRunner.playBots();
    }

    private void payBlinds() {
        contributions = getContributions() + getPlayers().get(getBlindCoinPos()).pay_chips(getBigBlind());
        contributions = getContributions() + getPlayers().get(getSmallBlindPos()).pay_chips(getBigBlind() /2);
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

    public void handleActed() {
        PlayRound();
        botRunner.playBots();
    }

    public boolean isGameOver(){
        return gameOver;
    }

    private boolean checkGameOver(){

        if (getPlayers().get(0).get_stateString().equals("OUT")){
            return true;
        }
        int outCount = 0;
        for(Player player : getPlayers()){
            if (player.get_stateString().equals("OUT")){
                outCount ++;}
        }
        return outCount >= getPlayers().size() - 1;
    }

    private void EndGame(){
        payoutService.payOut();

        for (Player player : this.getPlayers()){
            if (player.get_chipCount() < bigBlind){
                player.set_state(new Out());
            }
        }
        gameOver = checkGameOver();
        if (gameOver){
            return;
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
        if (getPlayers().get(tPositions.getBlindCoinPos()).get_stateString().equals("OUT")){ moveBlindCoin(); }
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
    public int getSmallBlindPos(){
        int tableSize = getPlayers().size();

        int smallBlindCoin = (getBlindCoinPos() -1 + tableSize) % tableSize;
        while (getPlayers().get(smallBlindCoin).get_stateString().equals("OUT")){
            smallBlindCoin = (smallBlindCoin - 1 + tableSize) % tableSize;
        }
        return smallBlindCoin;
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

    public void setContributions(int contributions) {
        this.contributions = contributions;
    }

    public TablePositions getTablePostitions() {
        return tPositions;
    }
}

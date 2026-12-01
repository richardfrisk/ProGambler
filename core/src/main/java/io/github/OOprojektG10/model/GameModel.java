package io.github.OOprojektG10.model;

import io.github.OOprojektG10.model.playerstates.Unplayed;

import java.util.*;

public class GameModel {

    /* Innehåller pot, kortleken, lyssnar på controller efter knapptryck och botarnas drag
funktioner: Deala korten, pull card from kortlek
spellogik: dvs spelets gång, vem som vinner, när man går bust*/
    public int pot;
    public int contributions; //den mängd chips som läggs till i poten i slutet av rundan.
    public int currentBet;
    private int blindCoinPos;
    private int bigBlind;
    private int currentPlayer;
    private HandEvaluator handEval = new HandEvaluator();

    protected ArrayList<Card> river = new ArrayList<Card>();
    private Deck deck;

    protected ArrayList<Player> players; //= new ArrayList<Player>();

    public GameModel(int Starting_Chips, Deck deck, ArrayList<Player> players, int initialBlind){
        setChipsOnTableToZero();
        blindCoinPos = new Random().nextInt(players.size());
        this.bigBlind = initialBlind;
        currentPlayer = (blindCoinPos + 1) % players.size();

        this.deck = deck;
        this.players = players;
    }

    public ArrayList<Card> getRiver() {
        return (ArrayList<Card>) this.river.clone();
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
        for (Player player : this.players){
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
        PlayRound();
    }

    private void payBlinds() {
        contributions += players.get(blindCoinPos).pay_chips(bigBlind);
        contributions += players.get(blindCoinPos -1).pay_chips(bigBlind/2);
        currentBet = bigBlind;
    }

    private void NextRound(){
        moveBlindCoin();
        if (river.isEmpty()){
            for (int i = 0; i < 3; i++) {
                river.add(drawCard(this.deck));
            }
            PlayRound();
            NextRound();
        } else if (river.size() < 5) {
            river.add(drawCard(this.deck));
            PlayRound();
            NextRound();
        } else if (river.size() == 5) {
            PlayRound();
            EndGame();
        }
    }

    private void moveBlindCoin() {
        blindCoinPos++;
        blindCoinPos = blindCoinPos % players.size();
    }

    private void increaseBlind(int chips){
        bigBlind += chips;
    }

    private void PlayRound(){
        if (activePlayersCount(this.players) == 1) {
            pot += contributions;
            players.get(currentPlayer).add_chips(pot);
            EndGame();
            return;
        }

        if  (river.isEmpty()) {
            payBlinds();

        }
    }

    private Boolean haveAllPlayersPlayed(ArrayList<Player> ps){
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
        for (Player player : this.players) {
            if (player.get_stateString().equals("OUT")){ continue; }
            player.set_state(new Unplayed());
            player.resetLastActionAmount();
        }
        StartGame(new Deck());
    }

    private void playedPlayersToUnplayed(){
        for (Player player : this.players) {
            if (player.get_stateString().equals("Played")){ player.set_state(new Unplayed()); }
        }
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

package io.github.OOprojektG10.model;


public class Bot extends Player{
    Score handScore;
    public Bot(int _chip_count, Score handScore) {
        super(_chip_count);
        this.handScore = handScore;
    }

    public void makeMove(int lastBet){
        int whatMove = (int)(Math.random()*4);
        switch (whatMove){
            case 0:
                this.call(lastBet);
                break;
            case 1:
                this.fold();
                break;
            case 2:
                if(2*lastBet<= this.get_chipCount()){
                raiseBy(2*lastBet);
                }
                break;
            case 3:
                raiseBy(this.get_chipCount());
                break;
        }

    }
}

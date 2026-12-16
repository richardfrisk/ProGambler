package io.github.OOprojektG10.model;

public class Human extends Player {
    public Human(int _chip_count) {
        super(_chip_count);
    }

    public String getDifficulty(){
        return "Human";
    }
}

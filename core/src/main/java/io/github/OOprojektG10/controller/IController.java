package io.github.OOprojektG10.controller;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Stage;

public interface IController {
    String difficulty = "Err";

    public void addButtonsTo(Stage stage);
    public void update(Batch batch);

    void create();

    public String getDifficulty();
    public void setDifficulty(String difficulty);
}

package io.github.OOprojektG10.controller;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Stage;

public interface IController {
    public void addButtonsTo(Stage stage);
    public void update(Batch batch);

    void create();
}

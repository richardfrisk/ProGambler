package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.OOprojektG10.model.GameModel;

public class TableView {

    private Assets assets;


    public TableView(Assets assets){
        this.assets = assets;
    }

    public void draw(SpriteBatch batch, GameModel model){

            batch.draw(assets.getBackground(), 0, 0, 320f, 180f);
    }



}

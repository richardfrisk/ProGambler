package io.github.OOprojektG10.view.screens;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.OOprojektG10.view.Assets;
import io.github.OOprojektG10.view.IScreen;

public class DrawMainMenu implements IScreen {
    Assets assets;

    ShapeRenderer shapeRenderer = new ShapeRenderer();

    public DrawMainMenu() {
        this.assets = assets;

    }
    public void drawEverything(SpriteBatch spriteBatch){

        drawBackground();
    }

    public void drawBackground() {

        ScreenUtils.clear(10f / 255f, 36f / 255f, 200f / 255f, 1f);

    }
}

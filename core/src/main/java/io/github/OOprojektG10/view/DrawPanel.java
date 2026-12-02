package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.OOprojektG10.controller.GameController;
import io.github.OOprojektG10.model.GameModel;

public class DrawPanel {
    private Assets assets;
    private DrawScreen screen;
    private SpriteBatch spritebatch;
    private GameModel dealer;
    private GameController controller;
    private ViewFloats viewFloats;
    private ShapeRenderer shapeRenderer;

    // NYTT: Håller reda på vilken knapp som senast trycktes.
    private int clickedButton = 0;

    // NYTT: Hur länge knappens färgeffekt ska visas.
    private float clickFeedbackTimer = 0f;

    // NYTT: Identifierare för knapparna.
    private static final int NO_BUTTON = 0;
    private static final int CALL_BUTTON = 1;
    private static final int RAISE_BUTTON = 2;
    private static final int FOLD_BUTTON = 3;



    FitViewport viewport;


    public DrawPanel(GameModel model, GameController controller) {
        this.dealer = model;
        this.controller = controller;
    }

    public void create() {
        spritebatch = new SpriteBatch();
        viewport = new FitViewport(320f, 180f);
        assets = new Assets();
        assets.load();

        screen = new DrawScreen(assets);

        // Skapar ShapeRenderer för att rita knapparnas bakgrunder.
        shapeRenderer = new ShapeRenderer();
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);

    }


    public void render() {
        handleInput();

        if (clickFeedbackTimer > 0f) {
            clickFeedbackTimer -= Gdx.graphics.getDeltaTime();
            if (clickFeedbackTimer <= 0f) {
                clickedButton = NO_BUTTON;
            }
        }

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        spritebatch.setProjectionMatrix(viewport.getCamera().combined);

        spritebatch.begin();

        screen.drawBackground(spritebatch, dealer);
        screen.drawRiver(spritebatch, dealer.getRiver());
        screen.drawHand(spritebatch, dealer);
        screen.drawPlayers(spritebatch, dealer);

        screen.drawBalance(spritebatch, dealer);
        screen.drawPot(spritebatch, dealer);
        screen.drawActions(spritebatch, dealer);
        spritebatch.end();

        // ShapeRenderer has its own projection matrix.  Give it the viewport
        // camera so the button backgrounds use the same scale as their labels.
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        screen.drawButtonBackgrounds(shapeRenderer, clickedButton);

        spritebatch.begin();
        screen.drawButtonLabels(spritebatch);
        spritebatch.end();
    }


    // Hanterar musklick på CALL, RAISE och FOLD.
    private void handleInput() {

        // Kontrollerar om vänster musknapp precis har tryckts ned.
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {

            // Hämtar musens position på skärmen.
            Vector2 mousePosition = new Vector2(
                Gdx.input.getX(),
                Gdx.input.getY()
            );

            // Omvandlar skärmkoordinater till spelets koordinatsystem.
            viewport.unproject(mousePosition);

            float x = mousePosition.x;
            float y = mousePosition.y;

            // CALL.
            if (isInsideButton(x, y, DrawScreen.CALL_X)) {
                clickedButton = CALL_BUTTON;
                clickFeedbackTimer = 0.3f;

                controller.playerCalls();
            }

            // RAISE.
            else if (isInsideButton(x, y, DrawScreen.RAISE_X)) {
                clickedButton = RAISE_BUTTON;
                clickFeedbackTimer = 0.3f;

                // Höjer till dubbla det aktuella bettet.
                int raiseAmount = dealer.getCurrentBet() * 2;

                if (raiseAmount > dealer.getCurrentBet()) {
                    controller.playerRaises(raiseAmount);
                }
            }

            // FOLD.
            else if (isInsideButton(x, y, DrawScreen.FOLD_X)) {
                clickedButton = FOLD_BUTTON;
                clickFeedbackTimer = 0.3f;

                controller.playerFolds();
            }
        }
    }

    // Kontrollerar om musens position ligger inom en knapp.
    private boolean isInsideButton(float x, float y, float buttonX) {

        return x >= buttonX
            && x <= buttonX + DrawScreen.BUTTON_WIDTH
            && y >= DrawScreen.BUTTON_Y
            && y <= DrawScreen.BUTTON_Y + DrawScreen.BUTTON_HEIGHT;
    }

    public void dispose() {

        assets.dispose();
        spritebatch.dispose();
        shapeRenderer.dispose();


    }
}

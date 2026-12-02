
package io.github.OOprojektG10.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.OOprojektG10.model.GameController;
import io.github.OOprojektG10.model.GameModel;

public class DrawPanel {

    private Assets assets;
    private DrawScreen screen;
    private SpriteBatch spritebatch;
    private ShapeRenderer shapeRenderer;

    private GameModel dealer;
    private GameController controller;

    // Viewport för spelgrafiken.
    private FitViewport viewport;

    // NYTT: Håller reda på vilken knapp som senast trycktes.
    private int clickedButton = 0;

    // NYTT: Hur länge knappens färgeffekt ska visas.
    private float clickFeedbackTimer = 0f;

    // NYTT: Identifierare för knapparna.
    private static final int NO_BUTTON = 0;
    private static final int CALL_BUTTON = 1;
    private static final int RAISE_BUTTON = 2;
    private static final int FOLD_BUTTON = 3;

    public DrawPanel(GameModel model, GameController controller) {
        this.dealer = model;
        this.controller = controller;
    }

    public void create() {
        spritebatch = new SpriteBatch();

        // Skapar ShapeRenderer för att rita knapparnas bakgrunder.
        shapeRenderer = new ShapeRenderer();

        viewport = new FitViewport(
            ViewFloats.screenWidth,
            ViewFloats.screenHeight
        );

        assets = new Assets();
        assets.load();

        screen = new DrawScreen(assets);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);

        viewport.apply();

        // Använder samma kamera för spelgrafiken och knapparna.
        spritebatch.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);

        // Rita pokerbordet och spelgrafiken.
        spritebatch.begin();

        screen.drawBackground(spritebatch, dealer);
        screen.drawRiver(spritebatch, dealer.getRiver());
        screen.drawHand(spritebatch, dealer);
        screen.drawPlayers(spritebatch, dealer);
        screen.drawTurnIndicator(spritebatch, dealer); // ändring
        screen.drawBalance(spritebatch, dealer);
        screen.drawPot(spritebatch, dealer);
        screen.drawActions(spritebatch, dealer);

        screen.drawRaiseButton(spritebatch);

        spritebatch.end();

        // NYTT: Räknar ner tiden för knappens färgeffekt.
        if (clickFeedbackTimer > 0) {
            clickFeedbackTimer -= Gdx.graphics.getDeltaTime();
        } else {
            clickedButton = NO_BUTTON;
        }

        // NYTT: Ritar knapparna med eventuell färgmarkering.
        screen.drawButtons(shapeRenderer, spritebatch, clickedButton);

        // Kontrollerar om spelaren har klickat på någon knapp.
        handleInput();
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
        // Frigör grafikresurser.
        if (assets != null) {
            assets.dispose();
        }

        if (spritebatch != null) {
            spritebatch.dispose();
        }

        // Frigör ShapeRenderer när spelet stängs.
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
    }
}

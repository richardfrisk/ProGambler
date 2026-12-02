package io.github.OOprojektG10.view;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.OOprojektG10.model.Move;
import io.github.OOprojektG10.model.Player;

public class DrawActions {
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();

    public DrawActions(SpriteBatch batch, BitmapFont font) {
        this.batch = batch;
        this.font = font;
    }

    public void draw(Player player, float centerX, float baselineY) {
        Move move = player.get_lastmove();
        if (move == null || move == Move.OUT) {
            return;
        }

        String text = switch (move) {
            case CALL -> withAmount("CALL", player.getLastActionAmount());
            case RAISE -> withAmount("RAISE", player.getLastActionAmount());
            case FOLD -> "FOLD";
            case CHECK -> "CHECK";
            case OUT -> throw new IllegalStateException("OUT is not a displayed action");
        };

        layout.setText(font, text);
        batch.begin();
        font.draw(batch, layout, centerX - layout.width / 2f, baselineY);
        batch.end();
    }

    private String withAmount(String action, int amount) {
        return amount > 0 ? action + " " + amount : action;
    }
}

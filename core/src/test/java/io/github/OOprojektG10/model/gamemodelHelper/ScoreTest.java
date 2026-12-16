package io.github.OOprojektG10.model.gamemodelHelper;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreTest {

    @Test
    void exposesNameWeightAndValue() {
        Score score = new Score("Straight", 5, 14);

        assertEquals("Straight", score.getName());
        assertEquals(5, score.getWeight());
        assertEquals(14, score.getValue());
    }

    @Test
    void stringRepresentationIsHandName() {
        assertEquals("Full house", new Score("Full house", 7, 123).toString());
    }
}

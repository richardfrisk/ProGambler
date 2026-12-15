package io.github.OOprojektG10.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BotFactoryTest {

    @Test
    void publicConstructorCanBeCreated() {
        assertNotNull(new BotFactory());
    }

    @Test
    void createsEasyBotWithRequestedChipCount() {
        Bot bot = BotFactory.createBot(750, Difficulty.Easy);

        assertNotNull(bot);
        assertEquals(750, bot.get_chipCount());
    }

    @Test
    void createsMediumBotWithRequestedChipCount() {
        Bot bot = BotFactory.createBot(850, Difficulty.Medium);

        assertNotNull(bot);
        assertEquals(850, bot.get_chipCount());
    }

    @Test
    void createsHardBotWithRequestedChipCount() {
        Bot bot = BotFactory.createBot(950, Difficulty.Hard);

        assertNotNull(bot);
        assertEquals(950, bot.get_chipCount());
    }

    @Test
    void createsExpertBotWithRequestedChipCount() {
        Bot bot = BotFactory.createBot(1050, Difficulty.Expert);

        assertNotNull(bot);
        assertEquals(1050, bot.get_chipCount());
    }
}

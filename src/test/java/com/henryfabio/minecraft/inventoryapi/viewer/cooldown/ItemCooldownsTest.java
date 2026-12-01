package com.henryfabio.minecraft.inventoryapi.viewer.cooldown;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemCooldownsTest {

    private final AtomicLong now = new AtomicLong(1_000_000L);
    private final ItemCooldowns cooldowns = new ItemCooldowns(now::get);

    private void advance(Duration duration) {
        now.addAndGet(duration.toNanos());
    }

    @Test
    void slotSemCooldownEstaLivre() {
        assertEquals(Duration.ZERO, cooldowns.remaining(10));
    }

    @Test
    void cooldownBloqueiaAteVencer() {
        cooldowns.start(10, Duration.ofSeconds(1));

        assertEquals(Duration.ofSeconds(1), cooldowns.remaining(10));
        advance(Duration.ofMillis(400));
        assertEquals(Duration.ofMillis(600), cooldowns.remaining(10));
        advance(Duration.ofMillis(600));
        assertEquals(Duration.ZERO, cooldowns.remaining(10));
    }

    @Test
    void cadaSlotTemOSeu() {
        cooldowns.start(10, Duration.ofSeconds(1));

        assertEquals(Duration.ZERO, cooldowns.remaining(11));
    }

    @Test
    void duracaoZeroOuNegativaNaoPoeCooldown() {
        cooldowns.start(10, Duration.ZERO);
        cooldowns.start(11, Duration.ofSeconds(-1));

        assertEquals(Duration.ZERO, cooldowns.remaining(10));
        assertEquals(Duration.ZERO, cooldowns.remaining(11));
    }

    @Test
    void resetEClearTiramOCooldown() {
        cooldowns.start(10, Duration.ofSeconds(1));
        cooldowns.start(11, Duration.ofSeconds(1));

        cooldowns.reset(10);
        assertEquals(Duration.ZERO, cooldowns.remaining(10));
        assertEquals(Duration.ofSeconds(1), cooldowns.remaining(11));

        cooldowns.clear();
        assertEquals(Duration.ZERO, cooldowns.remaining(11));
    }

    @Test
    void resetDeVariosSlotsSoTiraOsDados() {
        cooldowns.start(10, Duration.ofSeconds(1));
        cooldowns.start(11, Duration.ofSeconds(1));
        cooldowns.start(26, Duration.ofSeconds(1));

        cooldowns.reset(List.of(10, 11));

        assertEquals(Duration.ZERO, cooldowns.remaining(10));
        assertEquals(Duration.ZERO, cooldowns.remaining(11));
        assertEquals(Duration.ofSeconds(1), cooldowns.remaining(26));
    }

    @Test
    void novoCliqueDepoisDeVencerRecomeca() {
        cooldowns.start(10, Duration.ofSeconds(1));
        advance(Duration.ofSeconds(2));
        cooldowns.start(10, Duration.ofSeconds(1));

        assertEquals(Duration.ofSeconds(1), cooldowns.remaining(10));
    }

}

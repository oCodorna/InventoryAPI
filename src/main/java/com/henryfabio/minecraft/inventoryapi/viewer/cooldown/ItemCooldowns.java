package com.henryfabio.minecraft.inventoryapi.viewer.cooldown;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Cooldown dos botões de UM menu aberto, por slot.
 *
 * Vive no viewer: sobrevive ao redesenho (o viewer é o mesmo), mas some ao
 * fechar o menu ou abrir outra view (nasce um viewer novo, sem cooldown).
 * Só na main thread.
 */
public final class ItemCooldowns {

    private final Map<Integer, Long> readyAtNanos = new HashMap<>();
    private final LongSupplier clock;

    public ItemCooldowns() {
        this(System::nanoTime);
    }

    /** Relógio injetável (testes). Em nanossegundos, monotônico. */
    public ItemCooldowns(@NotNull LongSupplier clock) {
        this.clock = clock;
    }

    /** Quanto falta para o [slot] aceitar clique de novo; {@link Duration#ZERO} se está livre. */
    public @NotNull Duration remaining(int slot) {
        Long readyAt = this.readyAtNanos.get(slot);
        if (readyAt == null) return Duration.ZERO;

        long left = readyAt - this.clock.getAsLong();
        if (left <= 0) {
            this.readyAtNanos.remove(slot);
            return Duration.ZERO;
        }
        return Duration.ofNanos(left);
    }

    /** Põe o [slot] em cooldown por [duration] a partir de agora. Duração zero ou negativa = nada. */
    public void start(int slot, @NotNull Duration duration) {
        if (duration.isZero() || duration.isNegative()) return;
        this.readyAtNanos.put(slot, this.clock.getAsLong() + duration.toNanos());
    }

    /** Tira o cooldown do [slot]. */
    public void reset(int slot) {
        this.readyAtNanos.remove(slot);
    }

    /** Tira o cooldown dos [slots]. */
    public void reset(@NotNull Collection<Integer> slots) {
        for (Integer slot : slots) {
            this.readyAtNanos.remove(slot);
        }
    }

    /** Tira o cooldown de todos os slots. */
    public void clear() {
        this.readyAtNanos.clear();
    }

}

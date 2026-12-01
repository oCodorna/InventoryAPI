package com.henryfabio.minecraft.inventoryapi.item.callback.cooldown;

import com.henryfabio.minecraft.inventoryapi.event.impl.CustomInventoryClickEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Chamado quando o jogador clica num botão que ainda está em cooldown
 * (o clique foi ignorado). Serve para o plugin avisar o jogador, tocar um som etc.
 */
@FunctionalInterface
public interface ItemCooldownCallback {

    /**
     * @param event     o clique que foi barrado
     * @param remaining quanto falta para o botão voltar a aceitar clique (sempre &gt; 0)
     */
    void accept(@NotNull CustomInventoryClickEvent event, @NotNull Duration remaining);

}

package com.henryfabio.minecraft.inventoryapi.item;

import com.henryfabio.minecraft.inventoryapi.event.impl.CustomInventoryClickEvent;
import com.henryfabio.minecraft.inventoryapi.item.callback.ItemCallback;
import com.henryfabio.minecraft.inventoryapi.item.callback.cooldown.ItemCooldownCallback;
import com.henryfabio.minecraft.inventoryapi.item.callback.update.ItemUpdateCallback;
import lombok.Data;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.function.Consumer;

/**
 * @author Henry Fábio
 * Github: https://github.com/HenryFabio
 */
@Data(staticConstructor = "of")
public final class InventoryItem {

    @NotNull
    private final ItemStack itemStack;

    @NotNull
    private final ItemCallback itemCallback = new ItemCallback();

    public InventoryItem callback(@Nullable ClickType clickType, @NotNull Consumer<CustomInventoryClickEvent> eventConsumer) {
        this.itemCallback.callback(clickType, eventConsumer);
        return this;
    }

    public InventoryItem defaultCallback(@NotNull Consumer<CustomInventoryClickEvent> eventConsumer) {
        return this.callback(null, eventConsumer);
    }

    public InventoryItem updateCallback(@NotNull ItemUpdateCallback updateCallback) {
        this.itemCallback.setUpdateCallback(updateCallback);
        return this;
    }

    /**
     * Depois de um clique aceito, o botão ignora cliques por [cooldown].
     * Vale por botão (slot) e por menu aberto: sobrevive ao redesenho, mas
     * fechar o menu ou abrir outra view zera. Zero ou null = sem cooldown.
     */
    public InventoryItem cooldown(@Nullable Duration cooldown) {
        this.itemCallback.setCooldown(cooldown);
        return this;
    }

    /** Chamado quando um clique é barrado pelo cooldown (ex.: avisar o jogador). */
    public InventoryItem onCooldown(@NotNull ItemCooldownCallback cooldownCallback) {
        this.itemCallback.setCooldownCallback(cooldownCallback);
        return this;
    }

}
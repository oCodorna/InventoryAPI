package com.henryfabio.minecraft.inventoryapi.item.callback;

import com.henryfabio.minecraft.inventoryapi.event.impl.CustomInventoryClickEvent;
import com.henryfabio.minecraft.inventoryapi.item.callback.cooldown.ItemCooldownCallback;
import com.henryfabio.minecraft.inventoryapi.item.callback.update.ItemUpdateCallback;
import lombok.Data;
import org.bukkit.event.inventory.ClickType;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author Henry Fábio
 * Github: https://github.com/HenryFabio
 */
@Data
public final class ItemCallback {

    private final Map<ClickType, Consumer<CustomInventoryClickEvent>> callbackMap = new HashMap<>();
    private ItemUpdateCallback updateCallback;

    /** Tempo que o botão fica sem aceitar clique depois de um clique aceito; null = sem cooldown. */
    private Duration cooldown;
    /** Chamado quando um clique é barrado pelo cooldown; null = só ignora. */
    private ItemCooldownCallback cooldownCallback;

    public void callback(ClickType clickType, Consumer<CustomInventoryClickEvent> eventConsumer) {
        this.callbackMap.put(clickType, eventConsumer);
    }

    public Consumer<CustomInventoryClickEvent> getClickCallback(ClickType clickType) {
        return this.callbackMap.getOrDefault(clickType, this.callbackMap.get(null));
    }

}

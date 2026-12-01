package com.henryfabio.minecraft.inventoryapi.listener;

import com.henryfabio.minecraft.inventoryapi.controller.ViewerController;
import com.henryfabio.minecraft.inventoryapi.editor.InventoryEditor;
import com.henryfabio.minecraft.inventoryapi.event.impl.CustomInventoryClickEvent;
import com.henryfabio.minecraft.inventoryapi.event.impl.CustomInventoryCloseEvent;
import com.henryfabio.minecraft.inventoryapi.item.callback.ItemCallback;
import com.henryfabio.minecraft.inventoryapi.item.callback.cooldown.ItemCooldownCallback;
import com.henryfabio.minecraft.inventoryapi.manager.InventoryManager;
import com.henryfabio.minecraft.inventoryapi.viewer.Viewer;
import com.henryfabio.minecraft.inventoryapi.viewer.cooldown.ItemCooldowns;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

import java.time.Duration;
import java.util.function.Consumer;

/**
 * @author Henry Fábio
 * Github: https://github.com/HenryFabio
 */
public final class CustomInventoryListener implements Listener {

    @EventHandler
    private void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        ViewerController viewerController = InventoryManager.getViewerController();

        Viewer viewer = viewerController.unregisterViewer(player.getName());
        if (viewer != null) {
            CustomInventoryCloseEvent closeEvent = new CustomInventoryCloseEvent(viewer, event);
            Bukkit.getPluginManager().callEvent(closeEvent);
        }
    }

    @EventHandler
    private void onInventoryClick(InventoryClickEvent event) {
        Inventory clickedInventory = event.getClickedInventory();
        if (clickedInventory == null) return;

        Player player = (Player) event.getWhoClicked();

        ViewerController viewerController = InventoryManager.getViewerController();
        viewerController.findViewer(player.getName()).ifPresent(viewer -> {
            event.setCancelled(true);

            CustomInventoryClickEvent clickEvent = new CustomInventoryClickEvent(viewer, event);
            Bukkit.getPluginManager().callEvent(clickEvent);

            if (clickedInventory.getType().equals(InventoryType.PLAYER)) return;

            InventoryEditor editor = viewer.getEditor();
            ItemCallback itemCallback = editor.getItemCallback(event.getRawSlot());
            if (itemCallback == null) return;

            Consumer<CustomInventoryClickEvent> callback = itemCallback.getClickCallback(event.getClick());
            if (callback == null) return;

            Duration cooldown = itemCallback.getCooldown();
            if (cooldown != null && !cooldown.isZero() && !cooldown.isNegative()) {
                ItemCooldowns cooldowns = viewer.getItemCooldowns();
                Duration remaining = cooldowns.remaining(event.getRawSlot());
                if (!remaining.isZero()) {
                    ItemCooldownCallback cooldownCallback = itemCallback.getCooldownCallback();
                    if (cooldownCallback != null) cooldownCallback.accept(clickEvent, remaining);
                    return;
                }
                // Começa antes da ação: se ela redesenhar o menu ou der erro, o cooldown já vale.
                cooldowns.start(event.getRawSlot(), cooldown);
            }

            callback.accept(clickEvent);
        });
    }

}

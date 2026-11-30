package com.henryfabio.minecraft.inventoryapi.inventory.impl;

import com.henryfabio.minecraft.inventoryapi.controller.InventoryController;
import com.henryfabio.minecraft.inventoryapi.controller.ViewerController;
import com.henryfabio.minecraft.inventoryapi.editor.InventoryEditor;
import com.henryfabio.minecraft.inventoryapi.inventory.CustomInventory;
import com.henryfabio.minecraft.inventoryapi.inventory.configuration.InventoryConfiguration;
import com.henryfabio.minecraft.inventoryapi.manager.InventoryManager;
import com.henryfabio.minecraft.inventoryapi.viewer.Viewer;
import lombok.Data;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * @author Henry Fábio
 * Github: https://github.com/HenryFabio
 */
@Data
public abstract class CustomInventoryImpl implements CustomInventory {

    private final String id;
    private final String title;
    private final int size;

    private final InventoryConfiguration configuration;

    @SuppressWarnings("unchecked")
    @Override
    public final <T extends CustomInventory> T init() {
        InventoryController inventoryController = InventoryManager.getInventoryController();
        return (T) inventoryController.registerInventory(this);
    }

    @Override
    public final <T extends InventoryConfiguration> void configuration(Consumer<T> consumer) {
        T configuration = this.getConfiguration();
        consumer.accept(configuration);
    }

    @Override
    public final void openInventory(@NotNull Player player) {
        this.openInventory(player, null);
    }

    @Override
    public void updateInventory(Player player) {
        ViewerController viewerController = InventoryManager.getViewerController();
        viewerController.findViewer(player.getName()).ifPresent(viewer -> {
            if (viewer.getCustomInventory().getClass().isInstance(this)) {
                InventoryEditor editor = viewer.getEditor();
                update(viewer, editor);
                editor.updateAllItemStacks();

                player.updateInventory();
            }
        });
    }

    @Override
    public void redraw(@NotNull Player player) {
        ViewerController viewerController = InventoryManager.getViewerController();
        viewerController.findViewer(player.getName()).ifPresent(viewer -> {
            if (viewer.getCustomInventory() != this) return;

            InventoryEditor editor = viewer.getEditor();
            clearEditor(editor);

            configureInventory(viewer, editor);
            update(viewer, editor);
            editor.updateAllItemStacks();

            player.updateInventory();
        });
    }

    protected static void clearEditor(@NotNull InventoryEditor editor) {
        int size = editor.getInventory().getSize();
        for (int slot = 0; slot < size; slot++) {
            editor.setEmptyItem(slot);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public final <T extends InventoryConfiguration> @NotNull T getConfiguration() {
        return (T) configuration;
    }

    @SuppressWarnings("unchecked")
    protected final <T extends Viewer> void defaultOpenInventory(Player player, Viewer viewer, Consumer<T> viewerConsumer) {
        if (viewerConsumer != null) {
            viewerConsumer.accept((T) viewer);
        }

        viewer.resetConfigurations();
        this.configureViewer(viewer);

        Inventory inventory = viewer.createInventory();
        InventoryEditor editor = viewer.getEditor();

        configureInventory(viewer, editor);
        update(viewer, editor);

        InventoryView view = player.openInventory(inventory);

        // Só registra o viewer se o baú abriu de verdade. openInventory devolve
        // null quando a abertura é barrada (ex.: InventoryOpenEvent cancelado);
        // nesse caso o jogador não pode ficar marcado como viewer, senão todo
        // clique dele é cancelado e ele fica com um "menu fantasma".
        if (view == null) return;

        ViewerController viewerController = InventoryManager.getViewerController();
        viewerController.registerViewer(viewer);
    }

    protected void configureViewer(@NotNull Viewer viewer) {
        // empty method
    }

    protected void configureInventory(@NotNull Viewer viewer, @NotNull InventoryEditor editor) {
        // empty method
    }

    protected void update(@NotNull Viewer viewer, @NotNull InventoryEditor editor) {
        // empty method
    }


}
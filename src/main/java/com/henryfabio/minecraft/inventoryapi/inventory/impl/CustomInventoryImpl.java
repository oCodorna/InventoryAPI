package com.henryfabio.minecraft.inventoryapi.inventory.impl;

import com.henryfabio.minecraft.inventoryapi.controller.InventoryController;
import com.henryfabio.minecraft.inventoryapi.controller.ViewerController;
import com.henryfabio.minecraft.inventoryapi.editor.InventoryEditor;
import com.henryfabio.minecraft.inventoryapi.editor.impl.InventoryEditorImpl;
import com.henryfabio.minecraft.inventoryapi.inventory.CustomInventory;
import com.henryfabio.minecraft.inventoryapi.inventory.configuration.InventoryConfiguration;
import com.henryfabio.minecraft.inventoryapi.item.callback.ItemCallback;
import com.henryfabio.minecraft.inventoryapi.item.util.TextUtil;
import com.henryfabio.minecraft.inventoryapi.manager.InventoryManager;
import com.henryfabio.minecraft.inventoryapi.viewer.Viewer;
import lombok.Data;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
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
            if (editor == null) return;

            // O baú aberto agora tem de ser o deste viewer (equals: o Bukkit pode
            // devolver outro objeto para o mesmo baú).
            InventoryView openView = player.getOpenInventory();
            if (!editor.getInventory().equals(openView.getTopInventory())) return;

            // 1. configureViewer de novo: o título pode mudar (ex.: idioma do jogador)
            String titleBefore = viewer.getConfiguration().titleInventory();
            configureViewer(viewer);
            String titleAfter = viewer.getConfiguration().titleInventory();

            // 2. limpa e redesenha; se o desenho falhar no meio, o baú volta
            //    como estava (nunca fica vazio nem pela metade)
            Inventory inventory = editor.getInventory();
            ItemStack[] savedItems = inventory.getContents().clone();
            Map<Integer, ItemCallback> callbacks = editor instanceof InventoryEditorImpl impl
                    ? impl.getInventoryCallbackMap()
                    : null;
            Map<Integer, ItemCallback> savedCallbacks = callbacks != null ? new HashMap<>(callbacks) : null;

            try {
                clearEditor(editor);
                configureInventory(viewer, editor);
                update(viewer, editor);
                editor.updateAllItemStacks();
            } catch (RuntimeException | Error error) {
                inventory.setContents(savedItems);
                if (callbacks != null) {
                    callbacks.clear();
                    callbacks.putAll(savedCallbacks);
                }
                throw error;
            }

            // 3. título mudou: troca o título da janela aberta; senão só reenvia os itens
            if (titleAfter != null && !titleAfter.equals(titleBefore)) {
                openView.setTitle(LEGACY_TITLE.serialize(TextUtil.format(titleAfter)));
            } else {
                player.updateInventory();
            }
        });
    }

    protected static void clearEditor(@NotNull InventoryEditor editor) {
        int size = editor.getInventory().getSize();
        for (int slot = 0; slot < size; slot++) {
            editor.setEmptyItem(slot);
        }
    }

    // InventoryView#setTitle só aceita texto legado (§), com hex no formato §x§r§r§g§g§b§b
    private static final LegacyComponentSerializer LEGACY_TITLE = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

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
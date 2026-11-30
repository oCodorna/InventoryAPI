package com.henryfabio.minecraft.inventoryapi.inventory;

import com.henryfabio.minecraft.inventoryapi.inventory.configuration.InventoryConfiguration;
import com.henryfabio.minecraft.inventoryapi.viewer.Viewer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * @author Henry Fábio
 * Github: https://github.com/HenryFabio
 */
public interface CustomInventory {

    @NotNull
    String getId();

    @NotNull
    String getTitle();

    int getSize();

    @NotNull <T extends InventoryConfiguration> T getConfiguration();

    <T extends InventoryConfiguration> void configuration(@NotNull Consumer<T> consumer);

    <T extends CustomInventory> T init();

    <T extends Viewer> void openInventory(@NotNull Player player, @Nullable Consumer<T> viewerConsumer);

    void openInventory(@NotNull Player player);

    void updateInventory(@NotNull Player player);

    /**
     * Redesenha o menu aberto pelo jogador do zero: limpa todos os slots e
     * roda de novo {@code configureInventory} e {@code update}. Diferente de
     * {@link #updateInventory(Player)}, que só roda {@code update}.
     * Não faz nada se o jogador não estiver com este menu aberto.
     */
    void redraw(@NotNull Player player);

}

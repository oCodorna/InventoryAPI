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
     * Redesenha no lugar, sem fechar o baú, o menu que o jogador está vendo:
     * <ol>
     *   <li>roda {@code configureViewer} de novo (o título pode mudar, ex.: idioma);</li>
     *   <li>limpa itens e cliques e roda {@code configureInventory} + {@code update}
     *       (a página atual e as propriedades do viewer ficam);</li>
     *   <li>se o título mudou, troca o título da janela aberta; senão reenvia os itens.</li>
     * </ol>
     * Se o desenho lançar erro, o baú volta como estava e o erro é relançado.
     * Diferente de {@link #updateInventory(Player)}, que só roda {@code update}.
     * Não faz nada se o jogador não estiver com este menu aberto. Chamar na main thread.
     * No {@code GlobalInventory} redesenha o baú compartilhado (afeta todos).
     */
    void redraw(@NotNull Player player);

}

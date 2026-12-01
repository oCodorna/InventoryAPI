package com.henryfabio.minecraft.inventoryapi.viewer.impl.paged;

import com.henryfabio.minecraft.inventoryapi.inventory.CustomInventory;
import com.henryfabio.minecraft.inventoryapi.inventory.impl.paged.PagedInventory;
import com.henryfabio.minecraft.inventoryapi.item.InventoryItem;
import com.henryfabio.minecraft.inventoryapi.item.enums.DefaultItem;
import com.henryfabio.minecraft.inventoryapi.item.supplier.InventoryItemSupplier;
import com.henryfabio.minecraft.inventoryapi.viewer.configuration.border.Border;
import com.henryfabio.minecraft.inventoryapi.viewer.configuration.impl.ViewerConfigurationImpl;
import com.henryfabio.minecraft.inventoryapi.viewer.impl.ViewerImpl;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Henry Fábio
 * Github: https://github.com/HenryFabio
 */
@EqualsAndHashCode(callSuper = true)
@Getter @Setter
public final class PagedViewer extends ViewerImpl {

    private final List<InventoryItemSupplier> pageItemList = new LinkedList<>();
    private int currentPage = 1;

    public PagedViewer(String name, CustomInventory customInventory) {
        super(name, customInventory, new ViewerConfigurationImpl.Paged());
    }

    public void changePage(int page) {
        int previousPage = this.currentPage;
        this.currentPage = Math.max(1, Math.min(page, this.getTotalPages()));
        if (this.currentPage != previousPage) clearPageCooldowns();
        boolean changed = page == this.currentPage;
        if (changed) {
            CustomInventory customInventory = this.getCustomInventory();
            customInventory.updateInventory(this.getPlayer());
        }
    }

    /** Página nova = itens novos nos mesmos slots: o cooldown deles não passa para a página nova. */
    private void clearPageCooldowns() {
        Border border = this.getConfiguration().border();
        this.getItemCooldowns().reset(border.slots(this.getConfiguration().inventorySize()));
    }

    public void nextPage() {
        this.changePage(this.currentPage + 1);
    }

    public boolean hasNextPage() {
        return this.currentPage + 1 <= this.getTotalPages();
    }

    public void previousPage() {
        this.changePage(this.currentPage - 1);
    }

    public boolean hasPreviousPage() {
        return this.currentPage > 1;
    }

    public void insertPageItems() {
        ViewerConfigurationImpl.Paged configuration = this.getConfiguration();
        PagedInventory pagedInventory = (PagedInventory) getCustomInventory();
        Border border = configuration.border();

        // Criamos a nossa variável de Ar para limpar slots
        InventoryItem airItem = InventoryItem.of(new ItemStack(Material.AIR));

        if (this.pageItemList.isEmpty()) {
            editor.fillCenter(airItem, border);
            editor.setItem(configuration.emptyPageSlot(), DefaultItem.EMPTY.toInventoryItem(this));
        } else {
            List<InventoryItem> inventoryItems = new LinkedList<>();

            int pageMaxIndex = this.getPageMaxIndex();
            int pageIndex = this.getPageIndex();

            for (int i = 0; i < configuration.itemPageLimit(); i++, pageIndex++) {
                if (pageIndex < pageMaxIndex) {
                    InventoryItemSupplier itemSupplier = this.pageItemList.get(pageIndex);
                    inventoryItems.add(itemSupplier != null ? itemSupplier.get() : airItem);
                } else {
                    inventoryItems.add(airItem);
                }
            }

            if(this.hasNextPage()) {
                editor.setItem(
                        configuration.nextPageSlot(),
                        pagedInventory.createNextPageItem(this).defaultCallback(event -> nextPage())
                );
            } else {
                InventoryItem noNext = pagedInventory.createNoNextPageItem(this);
                editor.setItem(
                        configuration.nextPageSlot(),
                        noNext != null ? noNext : airItem
                );
            }

            if(this.hasPreviousPage()) {
                editor.setItem(
                        configuration.previousPageSlot(),
                        pagedInventory.createPreviousPageItem(this).defaultCallback(event -> previousPage())
                );
            } else {
                InventoryItem noPrev = pagedInventory.createNoPreviousPageItem(this);
                editor.setItem(
                        configuration.previousPageSlot(),
                        noPrev != null ? noPrev : airItem
                );
            }

            editor.fillPage(inventoryItems, border);
        }
    }

    public int getTotalPages() {
        ViewerConfigurationImpl.Paged configuration = this.getConfiguration();
        int itemPageLimit = configuration.itemPageLimit();
        int pageSize = this.pageItemList.size();
        return (pageSize / itemPageLimit) + Math.min(1, pageSize % itemPageLimit);
    }

    public void setPageItemList(List<InventoryItemSupplier> pageItemList) {
        this.pageItemList.clear();
        this.pageItemList.addAll(pageItemList);
    }

    @Override
    public void resetConfigurations() {
        super.resetConfigurations();

        ViewerConfigurationImpl.Paged configuration = this.getConfiguration();
        int inventoryLines = configuration.inventorySize() / 9;

        configuration.border(Border.of(1));

        int emptyPageSlot = configuration.inventorySize();
        if (emptyPageSlot % 2 == 0) emptyPageSlot -= 9;
        configuration.emptyPageSlot(emptyPageSlot / 2);

        int itemPageLimit = 7;
        if (inventoryLines > 3) itemPageLimit += (inventoryLines - 3) * 7;
        configuration.itemPageLimit(itemPageLimit);

        int nextPageSlot;
        int previousPageSlot = switch (inventoryLines) {
            case 2, 3 -> {
                nextPageSlot = 17;
                yield 9;
            }
            case 4, 5, 6 -> {
                nextPageSlot = 26;
                yield 18;
            }
            default -> {
                nextPageSlot = 8;
                yield 0;
            }
        };

        configuration.nextPageSlot(nextPageSlot);
        configuration.previousPageSlot(previousPageSlot);
    }

    @Override
    public ViewerConfigurationImpl.Paged getConfiguration() {
        return (ViewerConfigurationImpl.Paged) super.getConfiguration();
    }

    private int getPageIndex() {
        ViewerConfigurationImpl.Paged configuration = this.getConfiguration();
        return (currentPage - 1) * configuration.itemPageLimit();
    }

    private int getPageEndIndex() {
        ViewerConfigurationImpl.Paged configuration = this.getConfiguration();
        return currentPage * configuration.itemPageLimit();
    }

    private int getPageMaxIndex() {
        return Math.min(this.getPageEndIndex(), this.pageItemList.size());
    }

}

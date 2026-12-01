package com.henryfabio.minecraft.inventoryapi.viewer.configuration.border;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Henry Fábio
 * Github: https://github.com/HenryFabio
 */
@Data(staticConstructor = "of")
public final class Border {

    private final int top;
    private final int left;
    private final int bottom;
    private final int right;

    public static Border of(int value) {
        return Border.of(value, value, value, value);
    }

    /**
     * Os slots dentro desta borda, na ordem em que o {@code fillPage} os preenche
     * (linha a linha, da esquerda para a direita). É a área dos itens paginados.
     *
     * @param inventorySize tamanho do inventário (múltiplo de 9)
     */
    public List<Integer> slots(int inventorySize) {
        List<Integer> slots = new ArrayList<>();
        int bottomLimit = (inventorySize / 9) - this.bottom;

        int width = this.left;
        int height = this.top;
        // a primeira linha sempre entra, como sempre foi no fillPage
        while (slots.size() < inventorySize) {
            slots.add(inventorySize > 9 ? width + 9 * height : width);

            if (++width == (9 - this.right)) {
                width = this.left;
                if (++height >= bottomLimit) break;
            }
        }
        return slots;
    }

}

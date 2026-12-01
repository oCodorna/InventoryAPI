package com.henryfabio.minecraft.inventoryapi.viewer.configuration.border;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Os slots da área paginada, iguais ao que o fillPage sempre preencheu. */
class BorderTest {

    private static List<Integer> range(int from, int to) {
        List<Integer> list = new ArrayList<>();
        for (int i = from; i <= to; i++) list.add(i);
        return list;
    }

    @Test
    void seisLinhasComBordaUm() {
        List<Integer> expected = new ArrayList<>();
        expected.addAll(range(10, 16));
        expected.addAll(range(19, 25));
        expected.addAll(range(28, 34));
        expected.addAll(range(37, 43));

        assertEquals(expected, Border.of(1).slots(54));
    }

    @Test
    void tresLinhasComBordaUmSoALinhaDoMeio() {
        assertEquals(range(10, 16), Border.of(1).slots(27));
    }

    @Test
    void duasLinhasComBordaUmAPrimeiraLinhaSempreEntra() {
        assertEquals(range(10, 16), Border.of(1).slots(18));
    }

    @Test
    void semBordaPegaTudo() {
        assertEquals(range(0, 53), Border.of(0).slots(54));
        assertEquals(range(0, 8), Border.of(0).slots(9));
    }

    /** Cópia do loop antigo do fillPage (com itens à vontade): o cálculo novo tem de dar o mesmo. */
    private static List<Integer> oldFillPage(Border border, int size, int itemCount) {
        List<Integer> slots = new ArrayList<>();
        int bottomLimit = (size / 9) - border.getBottom();
        int width = border.getLeft();
        int height = border.getTop();
        for (int i = 0; i < itemCount; i++) {
            slots.add(size > 9 ? width + 9 * height : width);
            if (++width == (9 - border.getRight())) {
                width = border.getLeft();
                if (++height >= bottomLimit) break;
            }
        }
        return slots;
    }

    @Test
    void mesmoResultadoQueOLoopAntigo() {
        for (int rows = 1; rows <= 6; rows++) {
            int size = rows * 9;
            for (int top = 0; top <= 3; top++)
                for (int left = 0; left <= 3; left++)
                    for (int bottom = 0; bottom <= 3; bottom++)
                        for (int right = 0; right <= 3; right++) {
                            Border border = Border.of(top, left, bottom, right);
                            // o fillCenter sempre mandou [size] itens
                            assertEquals(oldFillPage(border, size, size), border.slots(size), border + " em " + size);
                        }
        }
    }

    @Test
    void bordaDiferenteEmCadaLado() {
        // topo 0, esquerda 2, baixo 4, direita 1 em 6 linhas: linhas 0 e 1, colunas 2..7
        List<Integer> expected = new ArrayList<>();
        expected.addAll(range(2, 7));
        expected.addAll(range(11, 16));

        assertEquals(expected, Border.of(0, 2, 4, 1).slots(54));
    }

}

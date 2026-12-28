package fr.drvm.armorplus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class WornHistoryTest {

    @Test
    void theLatestLookComesFirstAndOnlyOnce() {
        assertEquals(List.of("c", "a", "b"), WornHistory.add(List.of("a", "b"), "c"));
        assertEquals(List.of("b", "a"), WornHistory.add(List.of("a", "b"), "b"));
    }

    @Test
    void theOldestLookIsForgotten() {
        List<String> history = List.of();
        for (int i = 0; i <= WornHistory.MAX_SIZE; i++) {
            history = WornHistory.add(history, "look" + i);
        }
        assertEquals(WornHistory.MAX_SIZE, history.size());
        assertEquals("look1", history.getLast());
    }
}

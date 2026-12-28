package fr.drvm.armorplus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MenuPageTest {

    @Test
    void aFullZoneNeedsNoSecondPage() {
        assertEquals(new MenuPage(0, 16, 0, 1), MenuPage.of(16, 16, 0));
        assertEquals(new MenuPage(0, 0, 0, 1), MenuPage.of(0, 8, 0));
    }

    @Test
    void pagesKeepASlotForTheNextButtonAndCoverEverything() {
        assertEquals(new MenuPage(0, 7, 0, 3), MenuPage.of(15, 8, 0));
        assertEquals(new MenuPage(7, 14, 1, 3), MenuPage.of(15, 8, 1));
        assertEquals(new MenuPage(14, 15, 2, 3), MenuPage.of(15, 8, 2));
    }

    @Test
    void theLastPageLeadsBackToTheFirst() {
        assertEquals(new MenuPage(0, 7, 0, 3), MenuPage.of(15, 8, 3));
    }
}

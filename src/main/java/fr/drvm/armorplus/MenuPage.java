package fr.drvm.armorplus;

/**
 * Partie d'une liste affichée dans une zone du menu, de {@code first} inclus à {@code end} exclu.
 *
 * @param number numéro de la page, à partir de 0
 * @param count  nombre de pages ; au-delà d'une, la dernière case de la zone sert à passer à la suivante
 */
record MenuPage(int first, int end, int number, int count) {

    /** @param requested page voulue ; au-delà de la dernière, on revient à la première */
    static MenuPage of(int total, int capacity, int requested) {
        if (total <= capacity) {
            return new MenuPage(0, total, 0, 1);
        }
        int size = capacity - 1;
        int count = (total + size - 1) / size;
        int number = requested % count;
        return new MenuPage(number * size, Math.min(total, (number + 1) * size), number, count);
    }
}

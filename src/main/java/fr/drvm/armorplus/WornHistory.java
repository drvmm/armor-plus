package fr.drvm.armorplus;

import java.util.List;
import java.util.stream.Stream;

/** Règle de l'historique des tenues portées : la plus récente d'abord, chacune une seule fois. */
final class WornHistory {

    static final int MAX_SIZE = 8;

    private WornHistory() {
    }

    static List<String> add(List<String> history, String lookId) {
        return Stream.concat(Stream.of(lookId), history.stream()).distinct().limit(MAX_SIZE).toList();
    }
}

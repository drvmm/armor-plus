package fr.drvm.armorplus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.drvm.armorplus.look.ArmorLook;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

class PermissionsTest {

    private static final UUID AUTHOR = new UUID(0, 1);
    private static final UUID OTHER = new UUID(0, 2);

    @Test
    void aPlayerArmorCanOnlyBeWornByItsAuthor() {
        ArmorLook creation = look(AUTHOR);
        assertTrue(Permissions.canChoose(player(AUTHOR), creation));
        assertFalse(Permissions.canChoose(player(OTHER), creation));
    }

    @Test
    void aServerLookIsOfferedToEveryone() {
        assertTrue(Permissions.canChoose(player(OTHER), look(null)));
    }

    @Test
    void theShortNameHidesTheAuthor() {
        assertEquals("golem", look(AUTHOR).shortName());
        assertEquals("golem", look(null).shortName());
    }

    private static ArmorLook look(UUID authorId) {
        return new ArmorLook(authorId == null ? "golem" : "golem.00000000", Component.text("Golem"), Material.PAINTING, false, Map.of(), authorId, 0);
    }

    /** Joueur qui a toutes les permissions. */
    private static Player player(UUID id) {
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[] {Player.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getUniqueId" -> id;
                case "hasPermission" -> true;
                default -> throw new UnsupportedOperationException(method.getName());
            });
    }
}

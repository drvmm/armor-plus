package fr.drvm.armorplus.look;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;

/** Lit la section {@code looks} de la configuration. Une tenue invalide est signalée et ignorée, pas les autres. */
public final class LookParser {

    private static final Pattern VALID_ID = Pattern.compile("[a-z0-9_-]{1,32}");
    private static final Pattern VALID_COLOR = Pattern.compile("#[0-9a-fA-F]{6}");
    private static final String ALL_PIECES = "all";
    private static final Map<String, EquipmentSlot> SLOTS = Map.of(
        "helmet", EquipmentSlot.HEAD,
        "chestplate", EquipmentSlot.CHEST,
        "leggings", EquipmentSlot.LEGS,
        "boots", EquipmentSlot.FEET);

    private final HolderLookup.Provider registries;

    public LookParser(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    /** Tenues par identifiant, dans l'ordre du fichier, précédées de la tenue intégrée {@link ArmorLook#HIDDEN}. */
    public Map<String, ArmorLook> parseAll(@Nullable ConfigurationSection section, Consumer<String> warnings) {
        Map<String, ArmorLook> looks = new LinkedHashMap<>();
        looks.put(ArmorLook.HIDDEN.id(), ArmorLook.HIDDEN);
        if (section == null) {
            return looks;
        }
        for (String id : section.getKeys(false)) {
            try {
                check(VALID_ID.matcher(id).matches(), "identifiant invalide (a-z, 0-9, _ et -, 32 caractères maximum)");
                check(!looks.containsKey(id), "identifiant réservé");
                looks.put(id, parse(id, requireSection(section, id)));
            } catch (IllegalArgumentException e) {
                warnings.accept("Tenue « " + id + " » ignorée : " + e.getMessage());
            }
        }
        return looks;
    }

    private ArmorLook parse(String id, ConfigurationSection section) {
        String iconName = section.getString("icon", "leather_chestplate");
        Material icon = Material.matchMaterial(iconName);
        check(icon != null && icon.isItem() && !icon.isAir(), "icône inconnue : " + iconName);
        return new ArmorLook(id, MiniMessage.miniMessage().deserialize(section.getString("name", id)), icon,
            section.getBoolean("restricted", false), parsePieces(requireSection(section, "pieces")), null, 0);
    }

    private Map<EquipmentSlot, PieceLook> parsePieces(ConfigurationSection section) {
        Map<EquipmentSlot, PieceLook> pieces = new EnumMap<>(EquipmentSlot.class);
        if (section.contains(ALL_PIECES)) {
            PieceLook common = parsePiece(section, ALL_PIECES);
            SLOTS.values().forEach(slot -> putOrRemove(pieces, slot, common));
        }
        for (String key : section.getKeys(false)) {
            if (!key.equals(ALL_PIECES)) {
                EquipmentSlot slot = SLOTS.get(key);
                check(slot != null, "pièce inconnue : " + key);
                putOrRemove(pieces, slot, parsePiece(section, key));
            }
        }
        check(!pieces.isEmpty(), "aucune pièce ne change d'apparence");
        return pieces;
    }

    /** {@code null} : la pièce garde sa vraie apparence. */
    private @Nullable PieceLook parsePiece(ConfigurationSection pieces, String key) {
        if (pieces.isString(key)) {
            return switch (pieces.getString(key, "")) {
                case "hidden" -> PieceLook.HIDDEN;
                case "real" -> null;
                default -> throw new IllegalArgumentException(key + " doit valoir hidden, real ou décrire un modèle");
            };
        }
        ConfigurationSection section = requireSection(pieces, key);
        return new PieceLook(
            PieceLook.modelKey(parseIdentifier(section.getString("model"), "model")),
            section.contains("trim") ? parseTrim(requireSection(section, "trim")) : null,
            section.contains("color") ? parseColor(section.getString("color", "")) : null,
            section.contains("glint") ? (Boolean) section.getBoolean("glint") : null);
    }

    private ArmorTrim parseTrim(ConfigurationSection section) {
        return new ArmorTrim(
            find(Registries.TRIM_MATERIAL, section.getString("material"), "material"),
            find(Registries.TRIM_PATTERN, section.getString("pattern"), "pattern"));
    }

    private <T> Holder<T> find(ResourceKey<? extends Registry<T>> registry, @Nullable String value, String field) {
        ResourceKey<T> key = ResourceKey.create(registry, parseIdentifier(value, field));
        return registries.lookupOrThrow(registry).get(key)
            .orElseThrow(() -> new IllegalArgumentException(field + " inconnu : " + value));
    }

    private static Identifier parseIdentifier(@Nullable String value, String field) {
        check(value != null, field + " manquant");
        Identifier id = Identifier.tryParse(value.toLowerCase(Locale.ROOT));
        check(id != null, field + " invalide : " + value);
        return id;
    }

    private static DyedItemColor parseColor(String value) {
        check(VALID_COLOR.matcher(value).matches(), "color invalide, attendu \"#RRGGBB\" : " + value);
        return new DyedItemColor(Integer.parseInt(value.substring(1), 16));
    }

    private static ConfigurationSection requireSection(ConfigurationSection parent, String key) {
        ConfigurationSection section = parent.getConfigurationSection(key);
        check(section != null, "section " + key + " manquante ou mal formée");
        return section;
    }

    private static void putOrRemove(Map<EquipmentSlot, PieceLook> pieces, EquipmentSlot slot, @Nullable PieceLook look) {
        if (look == null) {
            pieces.remove(slot);
        } else {
            pieces.put(slot, look);
        }
    }

    private static void check(boolean valid, String message) {
        if (!valid) {
            throw new IllegalArgumentException(message);
        }
    }
}

package fr.drvm.armorplus;

import fr.drvm.armorplus.creation.Creation;
import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.look.PieceLook;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

/**
 * Menu de choix d'une tenue, en trois zones : tenues du serveur, dernières tenues portées, armures créées par le joueur.
 * Ses objets sont de simples boutons : aucun clic ne peut les déplacer.
 */
final class LookMenu implements InventoryHolder {

    private static final int COLUMNS = 9;
    /** La première colonne porte le titre de la zone. */
    private static final int CHOICES_PER_ROW = COLUMNS - 1;
    private static final int SERVER_ROWS = 2;
    private static final int HISTORY_ROW = SERVER_ROWS + 1;
    private static final int OWN_ROW = HISTORY_ROW + 2;

    private final ArmorPlusPlugin plugin;
    private final LookService service;
    private final LookSelector selector;
    private final Messages texts;
    private final Optional<String> current;
    private final Inventory inventory;
    /** Effet de chaque bouton, par case. */
    private final Map<Integer, Consumer<Player>> actions = new HashMap<>();

    /** Un choix affiché. Sans effet au clic si {@code action} est {@code null}. */
    private record Choice(ItemStack button, @Nullable Consumer<Player> action) {
    }

    private LookMenu(
        Player viewer, ArmorPlusPlugin plugin, LookService service, LookSelector selector, int serverPage,
        int ownPage) {
        this.plugin = plugin;
        this.service = service;
        this.selector = selector;
        texts = plugin.settings().messages();
        current = service.current(viewer);
        boolean creationsEnabled = plugin.settings().creationsEnabled();
        int rows = creationsEnabled ? OWN_ROW + 1 : HISTORY_ROW + 1;
        inventory = Bukkit.createInventory(this, rows * COLUMNS, texts.get("menu-title"));

        title(0, SERVER_ROWS, Material.YELLOW_STAINED_GLASS_PANE, texts.get("menu-server"), Component.empty());
        fill(0, SERVER_ROWS, serverChoices(viewer), serverPage, page -> open(viewer, page, ownPage));

        separator(HISTORY_ROW - 1);
        List<Choice> worn = service.history(viewer).stream()
            .filter(look -> Permissions.canChoose(viewer, look)).map(this::choice).toList();
        title(HISTORY_ROW, 1, Material.LIGHT_BLUE_STAINED_GLASS_PANE, texts.get("menu-history"),
            worn.isEmpty() ? texts.get("menu-history-empty") : Component.empty());
        fill(HISTORY_ROW, 1, worn, 0, page -> { });

        if (creationsEnabled) {
            separator(OWN_ROW - 1);
            List<Choice> own = plugin.creationsOf(viewer).stream().map(creation -> ownChoice(viewer, creation)).toList();
            title(OWN_ROW, 1, Material.LIME_STAINED_GLASS_PANE, texts.get("menu-creations"),
                own.isEmpty() ? texts.get("menu-creations-empty") : Component.empty());
            fill(OWN_ROW, 1, own, ownPage, page -> open(viewer, serverPage, page));
        }
    }

    static void open(Player player, ArmorPlusPlugin plugin, LookService service, LookSelector selector) {
        player.openInventory(new LookMenu(player, plugin, service, selector, 0, 0).inventory);
    }

    private void open(Player player, int serverPage, int ownPage) {
        player.openInventory(new LookMenu(player, plugin, service, selector, serverPage, ownPage).inventory);
    }

    private List<Choice> serverChoices(Player viewer) {
        List<Choice> choices = new ArrayList<>();
        choices.add(new Choice(
            button(Material.ARMOR_STAND, texts.get("menu-real-armor"), Component.empty(), current.isEmpty()),
            selector::reset));
        selector.choices(viewer).stream().filter(look -> look.authorId() == null).map(this::choice)
            .forEach(choices::add);
        return choices;
    }

    private Choice choice(ArmorLook look) {
        boolean selected = current.filter(look.id()::equals).isPresent();
        Component name = look == ArmorLook.HIDDEN ? texts.get("menu-hidden") : look.name();
        ItemStack button = button(look.icon(), name, Component.empty(), selected);
        return new Choice(withColors(button, look.piece(EquipmentSlot.CHEST)),
            player -> selector.select(player, look.id()));
    }

    /** Une armure n'est portable qu'une fois validée et présente dans le pack de ressources. */
    private Choice ownChoice(Player viewer, Creation creation) {
        ArmorLook look = creation.published() ? service.find(viewer, creation.id()) : null;
        if (look != null) {
            return choice(look);
        }
        String reason = creation.published() ? "menu-unavailable" : "menu-pending";
        return new Choice(button(Material.PAPER, creation.displayName(), texts.get(reason), false), null);
    }

    /** Remplit une zone, à droite de son titre. */
    private void fill(int firstRow, int rows, List<Choice> choices, int requestedPage, IntConsumer openPage) {
        int capacity = rows * CHOICES_PER_ROW;
        MenuPage page = MenuPage.of(choices.size(), capacity, requestedPage);
        for (int index = page.first(); index < page.end(); index++) {
            Choice choice = choices.get(index);
            put(slot(firstRow, index - page.first()), choice.button(), choice.action());
        }
        if (page.count() > 1) {
            Component position = texts.get("menu-page",
                Placeholder.unparsed("page", Integer.toString(page.number() + 1)),
                Placeholder.unparsed("pages", Integer.toString(page.count())));
            put(slot(firstRow, capacity - 1), button(Material.ARROW, texts.get("menu-next"), position, false),
                player -> openPage.accept(page.number() + 1));
        }
    }

    private static int slot(int firstRow, int position) {
        return (firstRow + position / CHOICES_PER_ROW) * COLUMNS + 1 + position % CHOICES_PER_ROW;
    }

    private void title(int firstRow, int rows, Material pane, Component title, Component hint) {
        for (int row = firstRow; row < firstRow + rows; row++) {
            put(row * COLUMNS, button(pane, title, hint, false), null);
        }
    }

    private void separator(int row) {
        ItemStack pane = ItemStack.of(Material.GRAY_STAINED_GLASS_PANE);
        pane.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay().hideTooltip(true).build());
        for (int column = 0; column < COLUMNS; column++) {
            put(row * COLUMNS + column, pane, null);
        }
    }

    private void put(int slot, ItemStack button, @Nullable Consumer<Player> action) {
        inventory.setItem(slot, button);
        if (action != null) {
            actions.put(slot, action);
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    /** Un bouton, avec sa note éventuelle : un texte vide n'ajoute pas de ligne. */
    private ItemStack button(Material icon, Component name, Component note, boolean selected) {
        ItemStack button = ItemStack.of(icon);
        button.setData(DataComponentTypes.ITEM_NAME, name);
        button.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, selected);
        button.unsetData(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        List<Component> details = new ArrayList<>(2);
        addDetail(details, note);
        if (selected) {
            addDetail(details, texts.get("menu-current"));
        }
        button.lore(details);
        return button;
    }

    /** Minecraft met ces lignes en italique, sauf indication contraire. */
    private static void addDetail(List<Component> details, Component text) {
        if (!text.equals(Component.empty())) {
            details.add(text.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }
    }

    /** Donne à l'icône l'ornement et la teinture du plastron. */
    private static ItemStack withColors(ItemStack button, @Nullable PieceLook chest) {
        if (chest == null) {
            return button;
        }
        var item = CraftItemStack.asNMSCopy(button);
        if (chest.trim() != null) {
            item.set(DataComponents.TRIM, chest.trim());
        }
        if (chest.color() != null) {
            item.set(DataComponents.DYED_COLOR, chest.color());
        }
        return CraftItemStack.asBukkitCopy(item);
    }

    /** Réagit aux clics de tous les menus ouverts. */
    record ClickListener(Plugin plugin) implements Listener {

        @EventHandler
        public void onClick(InventoryClickEvent event) {
            if (!(event.getInventory().getHolder(false) instanceof LookMenu menu)) {
                return;
            }
            event.setCancelled(true);
            Consumer<Player> action = menu.actions.get(event.getSlot());
            if (event.getClickedInventory() != menu.inventory || action == null
                || !(event.getWhoClicked() instanceof Player player)) {
                return;
            }
            // Fermer un inventaire pendant son propre évènement de clic est interdit : on attend le tick suivant.
            player.getScheduler().run(plugin, task -> {
                player.closeInventory();
                action.accept(player);
            }, null);
        }

        @EventHandler
        public void onDrag(InventoryDragEvent event) {
            if (event.getInventory().getHolder(false) instanceof LookMenu) {
                event.setCancelled(true);
            }
        }
    }
}

package fr.drvm.armorplus;

import fr.drvm.armorplus.api.ArmorLooks;
import fr.drvm.armorplus.look.ArmorLook;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * {@code /armor [hide|show|wear <nom>|menu|create <lien>|...]}. Sans argument, cache ou réaffiche l'armure.
 *
 * <p>Avec {@link Permissions#ADMIN}, on peut ajouter un nom de joueur à {@code hide}, {@code show} et
 * {@code wear}.
 */
final class ArmorCommand implements TabExecutor {

    /** Actions proposées par la complétion, dans cet ordre. */
    private static final List<String> ACTIONS = List.of("hide", "show", "wear", "menu", "create", "delete",
        "pack", "pending", "approve", "reject", "reload");

    private final ArmorPlusPlugin plugin;
    private final LookService service;
    private final LookSelector selector;
    private final CreationCommands creations;

    ArmorCommand(
        ArmorPlusPlugin plugin, LookService service, LookSelector selector, CreationCommands creations) {
        this.plugin = plugin;
        this.service = service;
        this.selector = selector;
        this.creations = creations;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        Settings settings = plugin.settings();
        if (!isEnabled(settings, action)) {
            messages().send(sender, "feature-disabled");
            return true;
        }
        String permission = requiredPermission(action);
        if (permission != null && !sender.hasPermission(permission)) {
            messages().send(sender, "no-permission");
            return true;
        }
        switch (action) {
            case "" -> ifPlayer(sender, selector::toggle);
            case "menu" -> ifPlayer(sender, player -> LookMenu.open(player, plugin, service, selector));
            case "hide" -> choose(sender, ArmorLooks.HIDDEN, args, 1);
            case "show" -> choose(sender, null, args, 1);
            case "wear" -> {
                if (args.length < 2) {
                    help(sender);
                } else {
                    choose(sender, args[1].toLowerCase(Locale.ROOT), args, 2);
                }
            }
            case "reload" -> reload(sender);
            case "create" -> ifPlayer(sender, player -> creations.create(player, args));
            case "delete" -> creations.delete(sender, args);
            case "pending" -> creations.listPending(sender);
            case "approve" -> creations.approve(sender, args);
            case "reject" -> creations.reject(sender, args);
            case "pack" -> ifPlayer(sender, creations::sendPack);
            default -> help(sender);
        }
        return true;
    }

    private static boolean isEnabled(Settings settings, String action) {
        return switch (action) {
            case "menu", "wear" -> settings.customArmor();
            case "create", "delete", "pending", "approve", "reject", "pack" ->
                settings.creationsEnabled();
            default -> true;
        };
    }

    /**
     * Permission exigée avant toute exécution. Les actions absentes ont des règles plus fines, vérifiées plus loin :
     * supprimer dépend de l'auteur, et réafficher sa vraie armure est toujours permis.
     */
    private static @Nullable String requiredPermission(String action) {
        return switch (action) {
            case "hide" -> Permissions.HIDE;
            case "menu", "wear", "pack" -> Permissions.WEAR;
            case "create" -> Permissions.CREATE;
            case "pending", "approve", "reject" -> Permissions.MODERATE;
            case "reload" -> Permissions.ADMIN;
            default -> null;
        };
    }

    private static boolean canUse(CommandSender sender, Settings settings, String action) {
        String permission = requiredPermission(action);
        return isEnabled(settings, action) && (permission == null || sender.hasPermission(permission));
    }

    private void help(CommandSender sender) {
        messages().send(sender,
            plugin.settings().customArmor() && sender.hasPermission(Permissions.WEAR) ? "help" : "help-simple");
        if (plugin.settings().creationsEnabled() && sender.hasPermission(Permissions.CREATE)) {
            messages().send(sender, "creation-help");
        }
    }

    /** @param lookId tenue demandée, ou {@code null} pour la vraie armure */
    private void choose(CommandSender sender, @Nullable String lookId, String[] args, int targetIndex) {
        if (args.length > targetIndex) {
            chooseForOther(sender, lookId, args[targetIndex]);
        } else if (lookId == null) {
            ifPlayer(sender, selector::reset);
        } else {
            ifPlayer(sender, player -> selector.select(player, lookId));
        }
    }

    private void chooseForOther(CommandSender sender, @Nullable String lookId, String targetName) {
        if (!sender.hasPermission(Permissions.ADMIN)) {
            messages().send(sender, "no-permission");
            return;
        }
        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            messages().send(sender, "player-not-found");
            return;
        }
        ArmorLooks.Result result = ArmorLooks.Result.APPLIED;
        if (lookId == null) {
            service.reset(target);
        } else {
            result = service.apply(target, lookId);
        }
        messages().send(sender, switch (result) {
            case APPLIED -> "player-changed";
            case UNKNOWN_LOOK -> "unknown-look";
            case FORBIDDEN -> "player-no-access";
        }, Placeholder.unparsed("player", target.getName()));
    }

    private void reload(CommandSender sender) {
        messages().send(sender, plugin.reloadSettings() ? "config-reloaded" : "config-invalid");
    }

    private void ifPlayer(CommandSender sender, Consumer<Player> action) {
        if (sender instanceof Player player) {
            action.accept(player);
        } else {
            messages().send(sender, "player-required");
        }
    }

    private Messages messages() {
        return plugin.settings().messages();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        String typed = args[args.length - 1].toLowerCase(Locale.ROOT);
        return suggest(sender, args).filter(choice -> choice.toLowerCase(Locale.ROOT).startsWith(typed)).toList();
    }

    private Stream<String> suggest(CommandSender sender, String[] args) {
        Settings settings = plugin.settings();
        if (args.length == 1) {
            return ACTIONS.stream().filter(action -> canUse(sender, settings, action));
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (!canUse(sender, settings, action)) {
            return Stream.empty();
        }
        if (args.length == 2 && action.equals("wear")) {
            return sender instanceof Player player
                ? selector.choices(player).stream().map(ArmorLook::shortName) : settings.looks().keySet().stream();
        }
        boolean targetExpected = action.equals("wear") ? args.length == 3
            : args.length == 2 && List.of("hide", "show").contains(action);
        if (targetExpected) {
            return sender.hasPermission(Permissions.ADMIN)
                ? Bukkit.getOnlinePlayers().stream().map(Player::getName) : Stream.empty();
        }
        return args.length == 2 ? creations.suggest(sender, action) : Stream.empty();
    }
}

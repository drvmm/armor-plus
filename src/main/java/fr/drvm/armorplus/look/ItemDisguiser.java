package fr.drvm.armorplus.look;

import java.util.Optional;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

/**
 * Fabrique les copies déguisées envoyées aux clients. Les objets reçus ne sont jamais modifiés.
 *
 * <p>En mode créatif, le client renvoie au serveur l'objet complet qu'il affiche. La copie destinée au porteur contient
 * donc une note avec les composants d'origine, que {@link #restore} utilise pour retrouver le vrai objet.
 */
public final class ItemDisguiser {

    private static final String ORIGINAL_KEY = "armorplus:original";

    /** Seuls composants qu'un déguisement remplace, et donc seuls que {@link #restore} accepte de rétablir. */
    private static final Set<DataComponentType<?>> REPLACED = Set.of(
        DataComponents.EQUIPPABLE, DataComponents.TRIM, DataComponents.DYED_COLOR,
        DataComponents.ENCHANTMENT_GLINT_OVERRIDE);

    private final RegistryOps<Tag> ops;

    public ItemDisguiser(HolderLookup.Provider registries) {
        this.ops = registries.createSerializationContext(NbtOps.INSTANCE);
    }

    /** Copie vue par les autres joueurs. Renvoie {@code item} lui-même s'il n'y a rien à déguiser. */
    public ItemStack forViewer(ItemStack item, @Nullable PieceLook look) {
        Equippable equippable = item.get(DataComponents.EQUIPPABLE);
        if (look == null || !isArmor(item, equippable)) {
            return item;
        }
        ItemStack copy = item.copy();
        copy.set(DataComponents.EQUIPPABLE, new Equippable(
            equippable.slot(), equippable.equipSound(), Optional.of(look.model()), equippable.cameraOverlay(),
            equippable.allowedEntities(), equippable.dispensable(), equippable.swappable(), equippable.damageOnHurt(),
            equippable.equipOnInteract(), equippable.canBeSheared(), equippable.shearingSound()));
        setOrRemove(copy, DataComponents.TRIM, look.trim());
        setOrRemove(copy, DataComponents.DYED_COLOR, look.color());
        if (look.glint() != null) {
            copy.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, look.glint());
        }
        return copy;
    }

    /** Copie vue par le porteur : identique à {@link #forViewer}, avec la note qui permet de revenir en arrière. */
    public ItemStack forOwner(ItemStack item, @Nullable PieceLook look) {
        ItemStack copy = forViewer(item, look);
        if (copy == item) {
            return item;
        }
        DataComponentPatch original = item.getComponentsPatch().forget(type -> !REPLACED.contains(type));
        Tag note = DataComponentPatch.CODEC.encodeStart(ops, original).getOrThrow();
        CustomData.update(DataComponents.CUSTOM_DATA, copy, tag -> tag.put(ORIGINAL_KEY, note));
        return copy;
    }

    /**
     * Retrouve le vrai objet à partir d'une copie faite par {@link #forOwner}. La note vient du client, donc on ne lui
     * fait pas confiance : si elle est illisible, l'objet reprend son apparence par défaut.
     */
    public ItemStack restore(ItemStack item) {
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(ORIGINAL_KEY)) {
            return item;
        }
        CompoundTag tag = data.copyTag();
        DataComponentPatch original = DataComponentPatch.CODEC.parse(ops, tag.get(ORIGINAL_KEY)).result()
            .orElse(DataComponentPatch.EMPTY);
        tag.remove(ORIGINAL_KEY);

        DataComponentPatch.Builder patch = DataComponentPatch.builder();
        patch.copy(item.getComponentsPatch()
            .forget(type -> REPLACED.contains(type) || type == DataComponents.CUSTOM_DATA));
        patch.copy(original.forget(type -> !REPLACED.contains(type)));
        if (!tag.isEmpty()) {
            patch.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return new ItemStack(item.typeHolder(), item.getCount(), patch.build());
    }

    /** Les têtes et citrouilles n'ont pas de modèle porté ; les élytres restent visibles pour ne pas tromper en vol. */
    private static boolean isArmor(ItemStack item, @Nullable Equippable equippable) {
        return equippable != null && equippable.assetId().isPresent() && !item.has(DataComponents.GLIDER);
    }

    private static <T> void setOrRemove(ItemStack item, DataComponentType<T> type, @Nullable T value) {
        if (value == null) {
            item.remove(type);
        } else {
            item.set(type, value);
        }
    }
}

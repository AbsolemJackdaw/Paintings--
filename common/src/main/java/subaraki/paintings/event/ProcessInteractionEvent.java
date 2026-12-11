package subaraki.paintings.event;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import subaraki.paintings.conf.Config;
import subaraki.paintings.mixin.IPaintingAccessor;
import subaraki.paintings.network.supplier.SyncpacketSupplier;

import java.util.List;

public class ProcessInteractionEvent {

    private static boolean equalSizes(PaintingVariant a, PaintingVariant b) {
        return a.width() == b.width() && a.height() == b.height();
    }

    public static boolean processInteractPainting(Player player, Entity target, InteractionHand hand, SyncpacketSupplier syncpacketSupplier) {
        if (!Config.CAN_CYCLE
                || !(target instanceof Painting paintingTarget)
                || hand != InteractionHand.MAIN_HAND
                || !(player instanceof ServerPlayer serverPlayer)
                || !serverPlayer.getItemInHand(hand).is(Items.PAINTING)) {
            return false;
        }

        var original = paintingTarget.getVariant();
        var registry = player.level().registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);

        //find any and all paintings with the same size as the one interacted with
        List<Holder.Reference<PaintingVariant>> matchingVariants = registry.listElements().filter(variant -> equalSizes(original.value(), variant.value())).toList();

        if (matchingVariants.size() <= 1) return false;

        // get current index in the list of paintings, as the order is always the same
        int currentIndex = matchingVariants.indexOf(original);
        if (currentIndex == -1) return false;

        Holder<PaintingVariant> nextVariant = matchingVariants.get((currentIndex + 1) % matchingVariants.size());
        ((IPaintingAccessor) paintingTarget).callSetVariant(nextVariant);
        syncpacketSupplier.send(paintingTarget, serverPlayer);

        return true;
    }
}
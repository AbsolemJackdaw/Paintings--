package subaraki.paintings.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.PaintingVariantTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.decoration.painting.PaintingVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import subaraki.paintings.Constants;
import subaraki.paintings.conf.Config;
import subaraki.paintings.mixin.IPaintingAccessor;
import subaraki.paintings.network.supplier.PlacementPacketSupplier;
import subaraki.paintings.utils.PaintingUtility;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProcessPlacementEvent {

    private static final List<ResourceKey<PaintingVariant>> vanillaPaintings = new ArrayList<>();

    static {
        vanillaPaintings.add(PaintingVariants.KEBAB);
        vanillaPaintings.add(PaintingVariants.AZTEC);
        vanillaPaintings.add(PaintingVariants.ALBAN);
        vanillaPaintings.add(PaintingVariants.AZTEC2);
        vanillaPaintings.add(PaintingVariants.BOMB);
        vanillaPaintings.add(PaintingVariants.PLANT);
        vanillaPaintings.add(PaintingVariants.WASTELAND);
        vanillaPaintings.add(PaintingVariants.POOL);
        vanillaPaintings.add(PaintingVariants.COURBET);
        vanillaPaintings.add(PaintingVariants.SEA);
        vanillaPaintings.add(PaintingVariants.SUNSET);
        vanillaPaintings.add(PaintingVariants.CREEBET);
        vanillaPaintings.add(PaintingVariants.WANDERER);
        vanillaPaintings.add(PaintingVariants.GRAHAM);
        vanillaPaintings.add(PaintingVariants.MATCH);
        vanillaPaintings.add(PaintingVariants.BUST);
        vanillaPaintings.add(PaintingVariants.STAGE);
        vanillaPaintings.add(PaintingVariants.VOID);
        vanillaPaintings.add(PaintingVariants.SKULL_AND_ROSES);
        vanillaPaintings.add(PaintingVariants.WITHER);
        vanillaPaintings.add(PaintingVariants.FIGHTERS);
        vanillaPaintings.add(PaintingVariants.POINTER);
        vanillaPaintings.add(PaintingVariants.PIGSCENE);
        vanillaPaintings.add(PaintingVariants.BURNING_SKULL);
        vanillaPaintings.add(PaintingVariants.SKELETON);
        vanillaPaintings.add(PaintingVariants.DONKEY_KONG);
        vanillaPaintings.add(PaintingVariants.EARTH);
        vanillaPaintings.add(PaintingVariants.WIND);
        vanillaPaintings.add(PaintingVariants.WATER);
        vanillaPaintings.add(PaintingVariants.FIRE);
        vanillaPaintings.add(PaintingVariants.BAROQUE);
        vanillaPaintings.add(PaintingVariants.HUMBLE);
        vanillaPaintings.add(PaintingVariants.MEDITATIVE);
        vanillaPaintings.add(PaintingVariants.PRAIRIE_RIDE);
        vanillaPaintings.add(PaintingVariants.UNPACKED);
        vanillaPaintings.add(PaintingVariants.BACKYARD);
        vanillaPaintings.add(PaintingVariants.BOUQUET);
        vanillaPaintings.add(PaintingVariants.CAVEBIRD);
        vanillaPaintings.add(PaintingVariants.CHANGING);
        vanillaPaintings.add(PaintingVariants.COTAN);
        vanillaPaintings.add(PaintingVariants.ENDBOSS);
        vanillaPaintings.add(PaintingVariants.FERN);
        vanillaPaintings.add(PaintingVariants.FINDING);
        vanillaPaintings.add(PaintingVariants.LOWMIST);
        vanillaPaintings.add(PaintingVariants.ORB);
        vanillaPaintings.add(PaintingVariants.OWLEMONS);
        vanillaPaintings.add(PaintingVariants.PASSAGE);
        vanillaPaintings.add(PaintingVariants.POND);
        vanillaPaintings.add(PaintingVariants.SUNFLOWERS);
        vanillaPaintings.add(PaintingVariants.TIDES);
        vanillaPaintings.add(PaintingVariants.DENNIS);
    }


    public static boolean processPlacementEvent(ItemStack itemStack, Player player, Direction face, BlockPos blockPos, Level level, PlacementPacketSupplier packetSupplier) {
        if (!Config.USE_UI || !itemStack.is(Items.PAINTING) || !face.getAxis().isHorizontal())
            return false;

        //check if the painting item has nbt data relating to a painting entity stored so the mod places the nbt painting and skips the ui
        if (itemStack.has(DataComponents.PAINTING_VARIANT)) {
            var variant = itemStack.get(DataComponents.PAINTING_VARIANT);
            if (variant != null && variant.value() instanceof PaintingVariant)
                return false;
        }


        var registry = level.registryAccess().lookup(Registries.PAINTING_VARIANT);
        if (registry.isEmpty()) return false;

        BlockPos actualPos = blockPos.relative(face);
        if (!player.mayUseItemAt(actualPos, face, itemStack))
            return false;

        //create painting to mutate and get highest possible size, or skip the ui if a painting cant be placed
        var painting = Painting.create(level, actualPos, face).orElse(null);
        if (painting == null)
            return false;

        painting.setYRot(face.toYRot());
        painting.setPos(actualPos.getX(), actualPos.getY(), actualPos.getZ());
        if (!painting.survives())
            return false;

        //immitate swing as the interception in the events wont swing the players arm.
        player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);

        //only proces server side, or we get client / server desync
        if (!level.isClientSide()) {
            if (!(player instanceof ServerPlayer serverPlayer))
                return false;
            painting.playPlacementSound();
            List<PaintingVariant> validArts = getValidVariants(painting, registry.get());
            validArts.sort(PaintingUtility.ART_COMPARATOR);
            packetSupplier.send(serverPlayer, painting, validArts);
        }
        return true;
    }


    private static List<PaintingVariant> getValidVariants(Painting painting, Registry<PaintingVariant> registry) {
        var originalArt = painting.getVariant();
        List<PaintingVariant> validArts = new ArrayList<>();

        try {
            for (ResourceKey<PaintingVariant> id : registry.registryKeySet()) {
                if (Config.VANILLA_ONLY && !vanillaPaintings.contains(id)) continue;
                var variant = registry.getValue(id);
                ((IPaintingAccessor) painting).callSetVariant(registry.wrapAsHolder(variant));
                if (painting.survives()) validArts.add(variant);
            }
        } finally {
            ((IPaintingAccessor) painting).callSetVariant(originalArt);
            Constants.UTILITY.updatePaintingBoundingBox(painting);
        }
        return validArts;
    }
}

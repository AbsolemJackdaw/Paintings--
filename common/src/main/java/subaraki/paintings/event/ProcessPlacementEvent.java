package subaraki.paintings.event;

import net.minecraft.commands.arguments.SwingAnimationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.decoration.painting.PaintingVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import subaraki.paintings.Paintings;
import subaraki.paintings.mixin.IPaintingAccessor;
import subaraki.paintings.network.supplier.PlacementPacketSupplier;
import subaraki.paintings.utils.PaintingUtility;
import subaraki.paintings.utils.Services;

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
        var registry = level.registryAccess().lookup(Registries.PAINTING_VARIANT);
        if (!Services.CONFIG.useSelectionGUI() || registry.isEmpty())
            return false;

        var paintingRegistry = registry.get();

        if (itemStack.getItem() == Items.PAINTING) {
            // Check if the item has a painting variant in its nbt.
            // If it does, don't perform painting++ behavior and default to vanilla painting placing behavior.
            //CustomData customData = itemStack.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY);
            //if (!customData.isEmpty()) {
            var dataflag = itemStack.getComponentsPatch().isEmpty();
            if (!dataflag) {
                return false;
            }

            BlockPos actualPos = blockPos.relative(face);

            boolean flag = face.getAxis().isHorizontal();

            if (flag && player.mayUseItemAt(actualPos, face, itemStack)) {

                Optional<Painting> optPainting = Painting.create(level, actualPos, face);
                optPainting.ifPresent(paintingEntity -> { //if painting can be placed
                    paintingEntity.setYRot(face.toYRot());
                    // Set position updates bounding box
                    paintingEntity.setPos(actualPos.getX(), blockPos.getY(), actualPos.getZ());

                    if (paintingEntity.survives()) {
                        player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false); // recreate the animation of placing down an item

                        if (!level.isClientSide()) {

                            paintingEntity.playPlacementSound();
                            //level.addFreshEntity(paintingEntity);

                            Holder<PaintingVariant> originalArt = paintingEntity.getVariant();

                            // list of paintings placeable at current location
                            //takes registry names
                            List<Identifier> validArts = paintingRegistry.keySet().stream().filter(Identifier -> {
                                var variant = paintingRegistry.getValue(Identifier);
                                var optionalResourceKey = paintingRegistry.getResourceKey(variant);
                                if (optionalResourceKey.isPresent()) {
                                    ((IPaintingAccessor) paintingEntity).callSetVariant(paintingRegistry.wrapAsHolder(variant));
                                    return paintingEntity.survives() && (!Services.CONFIG.useVanillaOnly() || vanillaPaintings.contains(optionalResourceKey.get()));
                                }
                                return false;
                            }).toList();

                            // reset the art of the painting to the one registered before
                            ((IPaintingAccessor) paintingEntity).callSetVariant(originalArt);

                            Paintings.UTILITY.updatePaintingBoundingBox(paintingEntity); // reset bounding box

                            // sort paintings from high to low, and from big to small
                            List<PaintingVariant> sorted = (validArts.stream().map(paintingRegistry::getValue).sorted(PaintingUtility.ART_COMPARATOR)).toList();
                            //map resource<variant> to the registered Identifier
                            //Send packet to open gui
                            packetSupplier.send((ServerPlayer) player, paintingEntity, sorted);
                        }
                    }
                });
                return true;
            }
        }
        return false;
    }
}

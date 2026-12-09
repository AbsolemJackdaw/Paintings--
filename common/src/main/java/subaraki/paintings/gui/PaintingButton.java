package subaraki.paintings.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;

public class PaintingButton extends Button {

    private static final int BORDER = 3;
    private static final int YELLOW = -256;
    private int animationY;
    private final Identifier resLoc;
    public final PaintingVariant painting;

    public PaintingButton(int x, int y, int w, int h, Component text, OnPress onPress, PaintingVariant painting) {
        super(x, y, w, h, text, onPress, Button.DEFAULT_NARRATION);
        resLoc = Identifier.fromNamespaceAndPath(painting.assetId().getNamespace(), "textures/painting/" + painting.assetId().getPath() + ".png");
        this.painting = painting;
    }

    public void shiftY(int dy) {
        this.setY(this.getY() + dy);
    }

    public void shiftX(int dx) {
        this.setX(this.getX() + dx);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphicsExtractor, int i, int i1, float v) {
        var manager = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(Identifier.withDefaultNamespace("paintings"));
        var tex = manager.getSprite(painting.assetId());
        guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, tex, this.getX(), this.getY(), width, height);
        if (isHovered) {
            guiGraphicsExtractor.fill(getX() - BORDER, getY() - BORDER, getX() + width + BORDER, getY(), YELLOW); // upper left to upper right
            guiGraphicsExtractor.fill(getX() - BORDER, getY() + height, getX() + width + BORDER, getY() + height + BORDER, YELLOW); // lower left to lower right
            guiGraphicsExtractor.fill(getX() - BORDER, getY(), getX(), getY() + height, YELLOW); // middle rectangle to the left
            guiGraphicsExtractor.fill(getX() + width, getY(), getX() + width + BORDER, getY() + height, YELLOW); // middle rectangle to the right
        }
    }
}

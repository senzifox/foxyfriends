package dev.senzifox.foxyfriends.client.inventory;

//? if <26.4 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?}
import dev.senzifox.foxyfriends.FoxyFriends;
import dev.senzifox.foxyfriends.inventory.FoxMenu;
import dev.senzifox.foxyfriends.inventory.FoxSaddlebags;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
*///?} else {
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class FoxInventoryScreen extends AbstractContainerScreen<FoxMenu> {
	//? if >=26.4 {
	/*private static final GuiPipeline TEXTURED = GuiPipeline.TEXTURED;
	*///?} else {
	private static final RenderPipeline TEXTURED = RenderPipelines.GUI_TEXTURED;
	//?}
	private static final Identifier BACKGROUND = FoxyFriends.id("textures/gui/container/fox.png");
	private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
	private static final Identifier STORAGE_SLOTS = Identifier.withDefaultNamespace("container/horse/chest_slots");
	private static final int STORAGE_SPRITE_WIDTH = 90;
	private static final int STORAGE_SPRITE_HEIGHT = 54;
	private static final int SLOT_SIZE = 18;
	private static final int FOX_LEFT = 26;
	private static final int FOX_TOP = 18;
	private static final int FOX_RIGHT = 78;
	private static final int FOX_BOTTOM = 70;
	private static final int FOX_SCALE = 34;
	private static final float FOX_Y_OFFSET = 0.25F;
	//? if <26.4 {
	private float xMouse;
	private float yMouse;
	//?}

	public FoxInventoryScreen(FoxMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	//? if >=26.4 {
	/*public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
	*///?} else {
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
	//?}
		graphics.blit(TEXTURED, BACKGROUND, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
		for (Slot slot : menu.foxSlots()) {
			if (slot.isActive()) {
				graphics.blitSprite(TEXTURED, SLOT, leftPos + slot.x - 1, topPos + slot.y - 1, SLOT_SIZE, SLOT_SIZE);
			}
		}

		if (menu.hasSaddlebags()) {
			graphics.blitSprite(
				TEXTURED,
				STORAGE_SLOTS,
				STORAGE_SPRITE_WIDTH,
				STORAGE_SPRITE_HEIGHT,
				0,
				0,
				leftPos + FoxMenu.STORAGE_LEFT,
				topPos + FoxMenu.STORAGE_TOP,
				FoxSaddlebags.SLOTS * SLOT_SIZE,
				SLOT_SIZE
			);
		}

		//? if >=26.4 {
		/*EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
			graphics,
			leftPos + FOX_LEFT,
			topPos + FOX_TOP,
			leftPos + FOX_RIGHT,
			topPos + FOX_BOTTOM,
			FOX_SCALE,
			FOX_Y_OFFSET,
			menu.fox()
		);
		*///?} else {
		InventoryScreen.extractEntityInInventoryFollowsMouse(
			graphics,
			leftPos + FOX_LEFT,
			topPos + FOX_TOP,
			leftPos + FOX_RIGHT,
			topPos + FOX_BOTTOM,
			FOX_SCALE,
			FOX_Y_OFFSET,
			xMouse,
			yMouse,
			menu.fox()
		);
		//?}
	}

	//? if <26.4 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		xMouse = mouseX;
		yMouse = mouseY;
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
	//?}
}

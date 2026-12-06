package net.xansidev;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.CakeBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// I am not a professional, I am a systems engineer. pls don't bully my videogame code lol

public class Abberationz implements ModInitializer {
	public static final String MOD_ID = "abberationz";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		// Register mod items. 
		ModItems.init();

		// block eating non raw food items in le hand
		UseItemCallback.EVENT.register((player, world, hand) -> {
			ItemStack stack = player.getStackInHand(hand);

			if (RawEaterHelper.isRawEater(player)
					&& stack.contains(DataComponentTypes.FOOD)
					&& !stack.isIn(ModItemTags.ALLOWED_RAW_FOODS)) {
				return TypedActionResult.fail(stack);
			}

			return TypedActionResult.pass(stack);
		});

		// block eating placed cake blocks, since ion think zombies eat cake :oof:
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (RawEaterHelper.isRawEater(player)
					&& world.getBlockState(hitResult.getBlockPos()).getBlock() instanceof CakeBlock) {
				return ActionResult.FAIL;
			}

			return ActionResult.PASS;
		});

		LOGGER.info("Abberationz initialized!");
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}

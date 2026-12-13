package com.example.dupe;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class DupeMod implements ModInitializer {
	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
			dispatcher.register(Commands.literal("dupe")
				.executes(ctx -> dupe(ctx, 1))
				.then(Commands.argument("count", IntegerArgumentType.integer(1, 64))
					.executes(ctx -> dupe(ctx, IntegerArgumentType.getInteger(ctx, "count"))))));
	}

	private static int dupe(CommandContext<CommandSourceStack> ctx, int copies) throws CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		ItemStack held = player.getMainHandItem();

		if (held.isEmpty()) {
			ctx.getSource().sendFailure(Component.literal("Возьмите предмет в основную руку"));
			return 0;
		}

		// copy() сохраняет чары, имя, прочность и содержимое шалкеров
		ItemStack original = held.copy();
		for (int i = 0; i < copies; i++) {
			// что не влезло в инвентарь, выпадет на землю
			player.getInventory().placeItemBackInInventory(original.copy());
		}

		ctx.getSource().sendSuccess(() -> Component.literal("Скопировано стаков: " + copies), false);
		return copies;
	}
}

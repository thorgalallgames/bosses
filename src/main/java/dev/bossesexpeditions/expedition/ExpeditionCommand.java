package dev.bossesexpeditions.expedition;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

/** /bossexp start <expédition> | leave | hub  (start et hub : opérateurs). */
public final class ExpeditionCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("bossexp")
                .then(Commands.literal("start")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("expedition", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(Expedition.values()).map(Expedition::getId), b))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    Expedition e = Expedition.byId(StringArgumentType.getString(ctx, "expedition"));
                                    if (e == null) {
                                        ctx.getSource().sendFailure(Component.literal("Expédition inconnue."));
                                        return 0;
                                    }
                                    ExpeditionManager.join(player, e, true);
                                    return 1;
                                })))
                .then(Commands.literal("leave").executes(ctx -> {
                    ExpeditionManager.leave(ctx.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("hub")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            ExpeditionWorld.enterHub(ctx.getSource().getPlayerOrException());
                            return 1;
                        })));
    }

    private ExpeditionCommand() {}
}

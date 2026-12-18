package elevator.Commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import elevator.Elevator;
import elevator.ElevatorDefinition;
import elevator.MarkerManager;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import org.bukkit.block.BlockState;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;


public final class ElevatorCommand {
    
    private static final String PERMISSION = "elevator.ev";
    private static final int DEFAULT_TEST_SECONDS = 70;

    private ElevatorCommand() {}

    public static LiteralCommandNode<CommandSourceStack> create() {
        return Commands.literal("ev")
                .requires(source -> source.getSender().hasPermission(PERMISSION))
                .then(defineNode())
                .then(markerNode())
                .build();
    }

    // ---------------------------------------------------------------- コマンドの形

    private static LiteralArgumentBuilder<CommandSourceStack> defineNode() {
        return Commands.literal("define")
                .then(Commands.argument("id", StringArgumentType.word())
                        .then(Commands.argument("spacing", IntegerArgumentType.integer(0))
                                .then(Commands.argument("scale", IntegerArgumentType.integer(1))
                                        .then(Commands.argument("baseBlock", ArgumentTypes.blockState())
                                                .then(Commands.argument("onBlock", ArgumentTypes.blockState())
                                                        .then(Commands.argument("offBlock", ArgumentTypes.blockState())
                                                                .then(Commands.argument("formatter", StringArgumentType.greedyString())
                                                                        .executes(ElevatorCommand::define))))))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> markerNode() {
        return Commands.literal("marker")
                .then(Commands.literal("summon")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    String typed = builder.getRemainingLowerCase();
                                    for (String id : ElevatorDefinition.getIds()) {
                                        if (id.toLowerCase().startsWith(typed)) builder.suggest(id);
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(ElevatorCommand::summon)));
    }

    // ---------------------------------------------------------------- 実行

    private static int define(CommandContext<CommandSourceStack> ctx) {
        return 0;
    }

    private static int summon(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cプレイヤーのみ実行できます。");
            return 0;
        }
        MarkerManager.summonClockMarker(player, StringArgumentType.getString(ctx, "id"));
        return Command.SINGLE_SUCCESS;
    }


}

package elevator.Commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import elevator.Elevator;
import elevator.ElevatorDefinition;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import org.bukkit.block.BlockState;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * /clock define <id> <spacing> <scale> <base> <on> <off> <formatter> : 時計を定義する
 * /clock marker summon <id> : 見ているブロックにマーカーを置く(プレイヤーのみ)
 * /clock refresh : 全ての時計を描き直す
 * /clock countdown [秒数] : 今から指定秒後(省略時 70 秒)を目標にカウントダウンを試す(config には保存しない)
 * /clock countdown cancel : カウントダウンを取り消す
 */
public final class ElevatorCommand {

    /** 未定義の権限ノードは、既定でOPのみ許可される */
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
                .then(Commands.argument("name", StringArgumentType.word())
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
                        .then(Commands.argument("pdcID", StringArgumentType.word())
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
        CommandSender sender = ctx.getSource().getSender();
        String clockID = StringArgumentType.getString(ctx, "pdcID");
        try {
            ClockDisplay display = new ClockDisplay(clockID,
                    ctx.getArgument("baseBlock", BlockState.class).getBlockData(),
                    ctx.getArgument("onBlock", BlockState.class).getBlockData(),
                    ctx.getArgument("offBlock", BlockState.class).getBlockData(),
                    IntegerArgumentType.getInteger(ctx, "spacing"),
                    IntegerArgumentType.getInteger(ctx, "scale"),
                    StringArgumentType.getString(ctx, "formatter"));

            boolean replaced = ClockDisplay.register(display);
            ConfigLoader.save();
            sender.sendMessage(replaced
                    ? "時計 '" + clockID + "' の定義を更新しました。"
                    : "時計を定義しました。マーカーを配置することで実際に時計が生成されます。");
            return Command.SINGLE_SUCCESS;
        } catch (IllegalArgumentException e) {
            sender.sendMessage("§c" + e.getMessage());
            return 0;
        }
    }

    private static int summon(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cプレイヤーのみ実行できます。");
            return 0;
        }
        MarkerManager.summonClockMarker(player, StringArgumentType.getString(ctx, "pdcID"));
        return Command.SINGLE_SUCCESS;
    }


}

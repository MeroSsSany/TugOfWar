package dev.merosssany.mob_war;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;

public class ModCommands {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(MobWar.MODID)
                .requires(src -> src.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(
                        Commands.literal("display").then(Commands.argument("toggle", BoolArgumentType.bool())
                                .executes(ModCommands::setDisplaySelf).then(
                                        Commands.argument("players", EntityArgument.players())
                                                .executes(ModCommands::setDisplay)
                                )
                        )
                )
        );
    }
    
    private static int setDisplay(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        boolean canSee = BoolArgumentType.getBool(context, "toggle");
        
        for (ServerPlayer player : players) {
            if (canSee) ServerTeamWarManager.addPlayer(player);
            else ServerTeamWarManager.removePlayer(player);
        }
        
        return 1;
    }
    
    private static int setDisplaySelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer self = context.getSource().getPlayerOrException();
        boolean canSee = BoolArgumentType.getBool(context, "toggle");
        
        if (canSee) ServerTeamWarManager.addPlayer(self);
        else ServerTeamWarManager.removePlayer(self);
        
        return 1;
    }
    
    private static int toggleDisplay(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer self = source.getPlayerOrException();
        boolean canSee = ServerTeamWarManager.WAR_BAR.getPlayers().contains(self);
        
        if (canSee) {
            ServerTeamWarManager.removePlayer(self);
            
        } else {
            ServerTeamWarManager.addPlayer(self);
        }
        
        return 1;
    }
}

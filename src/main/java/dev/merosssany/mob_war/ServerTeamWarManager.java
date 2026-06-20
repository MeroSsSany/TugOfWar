package dev.merosssany.mob_war;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public class ServerTeamWarManager {
    public static final ServerBossEvent WAR_BAR = new ServerBossEvent(
            Component.literal("TEAM_WAR_EVENT"),
            BossEvent.BossBarColor.WHITE, // Color doesn't matter since your client code overrides it
            BossEvent.BossBarOverlay.PROGRESS
    );

    public static boolean isWarActive(Level level) {
        var scoreboard = level.getScoreboard();
        int i = 0;
        
        for (PlayerTeam team : scoreboard.getPlayerTeams()) {
            if (team.getCollisionRule() == Team.CollisionRule.PUSH_OTHER_TEAMS) {
                i++;
                if (i >= 2) return true;
            }
        }
        
        return false;
    }

    public static void addPlayer(ServerPlayer player) {
        if (isWarActive(player.serverLevel())) {
            WAR_BAR.addPlayer(player);
        }
    }
    
    public static void removePlayer(ServerPlayer player) {
        if (isWarActive(player.serverLevel())) {
            WAR_BAR.removePlayer(player);
        }
    }

    public static void updateWarState(ServerLevel level) {
        if (!isWarActive(level)) return;
        Scoreboard scoreboard = level.getScoreboard();
        
        int totalLivingWarMobs = 0;

        // Loop through all loaded mobs in this dimension
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity instanceof Mob mob && mob.isAlive()) {
                PlayerTeam team = scoreboard.getPlayersTeam(mob.getScoreboardName());
                
                // If the mob belongs to a valid war team, count it
                if (team != null && team.getCollisionRule() == Team.CollisionRule.PUSH_OTHER_TEAMS) {
                    totalLivingWarMobs++;
                }
            }
        }
        
        if (isWarActive(level)) WAR_BAR.setProgress((float) totalLivingWarMobs / 100.0F);
        else WAR_BAR.setProgress(0);
    }
}
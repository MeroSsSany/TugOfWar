package dev.merosssany.mob_war;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

import java.util.*;

public class TeamBossbar {
    private final Map<PlayerTeam, Float> cachedFightingTeams = new LinkedHashMap<>();
    private long lastCacheTime = 0;
    
    @SubscribeEvent
    public void bossbar(CustomizeGuiOverlayEvent.BossEventProgress e) {
        if (!e.getBossEvent().getName().getString().equals("TEAM_WAR_EVENT")) return;
        
        e.setCanceled(true);
        
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        
        Map<PlayerTeam, Float> teams = getFightingTeamsCached(level);
        if (teams.isEmpty()) return;
        
        float totalHealth = 0;
        for (float teamHealth : teams.values()) {
            totalHealth += teamHealth;
        }
        
        if (totalHealth == 0) return;
        
        GuiGraphics graphics = e.getGuiGraphics();
        Font font = Minecraft.getInstance().font;
        
        int maxWidth = 182;
        int barX = e.getX();
        int barY = e.getY();
        int height = 5;
        
        int currentXOffset = barX;
        
        int topTextAvailableX = barX;
        int bottomTextAvailableX = barX;
        
        // Render Background Shadow Plate
        graphics.fill(barX - 1, barY - 1, barX + maxWidth + 1, barY + height + 1, 0xFF000000);
        
        for (Map.Entry<PlayerTeam, Float> team : teams.entrySet()) {
            float teamHealth = team.getValue();
            if (teamHealth <= 0) continue;
            
            double ratio = (double) teamHealth / totalHealth;
            int segmentWidth = (int) (maxWidth * ratio);
            
            int color = 0xFFFFFFFF;
            if (team.getKey().getColor().getColor() != null) {
                color = team.getKey().getColor().getColor() | 0xFF000000;
            }
            
            // Draw colored segment
            graphics.fill(currentXOffset, barY, currentXOffset + segmentWidth, barY + height, color);
            
            Component displayName = team.getKey().getDisplayName();
            int textWidth = font.width(displayName);
            
            int targetTextX = currentXOffset + (segmentWidth / 2) - (textWidth / 2);
            
            // Text overlapping boundary checks
            if (targetTextX >= topTextAvailableX) {
                graphics.drawString(font, displayName, targetTextX, barY - font.lineHeight - 1, color, true);
                topTextAvailableX = targetTextX + textWidth + 6;
            } else if (targetTextX >= bottomTextAvailableX) {
                graphics.drawString(font, displayName, targetTextX, barY + height + 1, color, true);
                bottomTextAvailableX = targetTextX + textWidth + 6;
            }
            
            currentXOffset += segmentWidth;
        }
    }
    
    public Map<PlayerTeam, Float> getFightingTeamsCached(ClientLevel level) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastCacheTime > 250) {
            cachedFightingTeams.clear();
            
            for (Entity entity : level.entitiesForRendering()) {
                if (entity instanceof LivingEntity living && living.isAlive()) {
                    PlayerTeam team = living.getTeam();
                    
                    if (team == null || team.getCollisionRule() != Team.CollisionRule.PUSH_OTHER_TEAMS) {
                        continue;
                    }
                    
                    cachedFightingTeams.putIfAbsent(team, 0f);
                    cachedFightingTeams.put(team, cachedFightingTeams.get(team) + living.getHealth());
                }
            }
            
            lastCacheTime = currentTime;
        }
        return cachedFightingTeams;
    }
}
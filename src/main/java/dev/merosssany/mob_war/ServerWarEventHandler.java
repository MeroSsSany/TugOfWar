package dev.merosssany.mob_war;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class ServerWarEventHandler {

    @SubscribeEvent
    public void onMobDeath(LivingDeathEvent event) {
        Level level = event.getEntity().level();
        
        if (!level.isClientSide() && event.getEntity() instanceof Mob) {
            if (ServerTeamWarManager.isWarActive(level) && level instanceof ServerLevel serverLevel) {
                // Something died! Force recalculate the bar segments
                ServerTeamWarManager.updateWarState(serverLevel);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerTeamWarManager.addPlayer(player);
        }
    }
}
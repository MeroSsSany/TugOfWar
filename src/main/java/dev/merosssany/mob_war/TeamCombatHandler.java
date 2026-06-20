package dev.merosssany.mob_war;

import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

public class TeamCombatHandler {
    @SubscribeEvent
    public void onMobSpawn(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob) {
            mob.targetSelector.addGoal(1, new TargetTeamGoal(mob));
        }
    }
}
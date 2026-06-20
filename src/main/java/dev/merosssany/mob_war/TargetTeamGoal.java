package dev.merosssany.mob_war;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TargetTeamGoal extends Goal {
    private final Mob mob;
    private LivingEntity target;
    
    public TargetTeamGoal(Mob mob) {
        this.mob = mob;
    }
    
    @Override
    public boolean canUse() {
        PlayerTeam thisTeam = mob.getTeam();
        if (thisTeam == null) return false;
        
        List<LivingEntity> entities = mob.level().getEntitiesOfClass(
                LivingEntity.class,
                mob.getBoundingBox().inflate(32),
                entity -> entity != mob
                        && entity.isAlive()
                        && entity.getTeam() != null
                        && !entity.getTeam().equals(thisTeam)
                        && !entity.isSpectator()
                        && (!(entity instanceof Player player && (player.isCreative() || player.isSpectator())))
        );
        
        if (!entities.isEmpty()) {
            int randomIndex = ThreadLocalRandom.current().nextInt(0, entities.size());
            target = entities.get(randomIndex);
            return true;
        }
        
        return false;
    }
    
    @Override
    public boolean canContinueToUse() {
        if (target == null || !target.isAlive() || mob.getTarget() != target) {
            return false;
        }
        
        PlayerTeam thisTeam = mob.getTeam();
        PlayerTeam enemyTeam = target.getTeam();
        
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        
        return thisTeam != null && enemyTeam != null && !enemyTeam.equals(thisTeam);
    }
    
    @Override
    public void start() {
        mob.setTarget(target);
        super.start();
    }
    
    @Override
    public void stop() {
        target = null;
        super.stop();
    }
}
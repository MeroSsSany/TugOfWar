package dev.merosssany.mob_war;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(MobWar.MODID)
public class MobWar {
    public static final String MODID = "tugofwar";
    
    public MobWar(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(new TeamCombatHandler());
        NeoForge.EVENT_BUS.register(new ServerWarEventHandler());
        NeoForge.EVENT_BUS.register(new ModCommands());
        NeoForge.EVENT_BUS.register(new TeamBossbar());
    }
}

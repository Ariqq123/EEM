package com.azreyzaako.eem.listeners;

import com.azreyzaako.eem.EEM;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;

public class EffectListener implements Listener {

    private final EEM plugin;

    public EffectListener(EEM plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPotionEffect(EntityPotionEffectEvent event) {
        if (event.getAction() == EntityPotionEffectEvent.Action.ADDED || 
            event.getAction() == EntityPotionEffectEvent.Action.CHANGED) {
            
            if (event.getNewEffect() != null && plugin.getDisabledEffects().contains(event.getNewEffect().getType())) {
                event.setCancelled(true);
            }
        }
    }
}

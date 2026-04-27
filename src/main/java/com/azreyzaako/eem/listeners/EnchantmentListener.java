package com.azreyzaako.eem.listeners;

import com.azreyzaako.eem.EEM;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Iterator;
import java.util.Map;

public class EnchantmentListener implements Listener {

    private final EEM plugin;

    public EnchantmentListener(EEM plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEnchantItem(EnchantItemEvent event) {
        Map<Enchantment, Integer> limits = plugin.getEnchantmentLimits();
        Map<Enchantment, Integer> enchantsToAdd = event.getEnchantsToAdd();
        
        Iterator<Map.Entry<Enchantment, Integer>> iterator = enchantsToAdd.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Enchantment, Integer> entry = iterator.next();
            Enchantment enchant = entry.getKey();
            int level = entry.getValue();

            if (limits.containsKey(enchant)) {
                int maxLevel = limits.get(enchant);
                if (maxLevel == 0) {
                    iterator.remove();
                } else if (level > maxLevel) {
                    entry.setValue(maxLevel);
                }
            }
        }
        
        if (enchantsToAdd.isEmpty()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        ItemStack result = event.getResult();
        if (result == null || result.getType().isAir()) {
            return;
        }

        Map<Enchantment, Integer> limits = plugin.getEnchantmentLimits();
        boolean modified = false;

        ItemMeta meta = result.getItemMeta();
        if (meta != null) {
            // Normal enchantments
            for (Map.Entry<Enchantment, Integer> limitEntry : limits.entrySet()) {
                Enchantment enchant = limitEntry.getKey();
                int maxLevel = limitEntry.getValue();

                if (meta.hasEnchant(enchant)) {
                    int currentLevel = meta.getEnchantLevel(enchant);
                    if (maxLevel == 0) {
                        meta.removeEnchant(enchant);
                        modified = true;
                    } else if (currentLevel > maxLevel) {
                        // To update an enchantment level safely, we remove it and re-add it if needed, or use addEnchant with ignoreLevelRestriction.
                        // ItemMeta.addEnchant handles overwriting if force is true.
                        meta.addEnchant(enchant, maxLevel, true);
                        modified = true;
                    }
                }
            }

            // Book enchantments
            if (meta instanceof EnchantmentStorageMeta) {
                EnchantmentStorageMeta bookMeta = (EnchantmentStorageMeta) meta;
                for (Map.Entry<Enchantment, Integer> limitEntry : limits.entrySet()) {
                    Enchantment enchant = limitEntry.getKey();
                    int maxLevel = limitEntry.getValue();

                    if (bookMeta.hasStoredEnchant(enchant)) {
                        int currentLevel = bookMeta.getStoredEnchantLevel(enchant);
                        if (maxLevel == 0) {
                            bookMeta.removeStoredEnchant(enchant);
                            modified = true;
                        } else if (currentLevel > maxLevel) {
                            bookMeta.addStoredEnchant(enchant, maxLevel, true);
                            modified = true;
                        }
                    }
                }
            }

            if (modified) {
                result.setItemMeta(meta);
                event.setResult(result);
            }
        }
    }
}

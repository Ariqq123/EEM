package com.azreyzaako.eem;

import com.azreyzaako.eem.listeners.EffectListener;
import com.azreyzaako.eem.listeners.EnchantmentListener;
import com.cryptomorin.xseries.XEnchantment;
import com.cryptomorin.xseries.XPotion;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class EEM extends JavaPlugin implements CommandExecutor {

    private final Map<Enchantment, Integer> enchantmentLimits = new HashMap<>();
    private final Set<PotionEffectType> disabledEffects = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfiguration();

        getServer().getPluginManager().registerEvents(new EnchantmentListener(this), this);
        getServer().getPluginManager().registerEvents(new EffectListener(this), this);

        getCommand("eem").setExecutor(this);

        getLogger().info("EEM has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("EEM has been disabled!");
    }

    public void loadConfiguration() {
        reloadConfig();
        enchantmentLimits.clear();
        disabledEffects.clear();

        ConfigurationSection limitsSection = getConfig().getConfigurationSection("enchantment-limits");
        if (limitsSection != null) {
            for (String enchantName : limitsSection.getKeys(false)) {
                Optional<XEnchantment> xEnchant = XEnchantment.matchXEnchantment(enchantName);
                if (xEnchant.isPresent() && xEnchant.get().getEnchant() != null) {
                    int maxLevel = limitsSection.getInt(enchantName);
                    if (maxLevel < 0) {
                        getLogger().warning("Invalid negative enchantment limit for " + enchantName + ": " + maxLevel + ". Treating as disabled.");
                        maxLevel = 0;
                    }
                    enchantmentLimits.put(xEnchant.get().getEnchant(), maxLevel);
                } else {
                    getLogger().warning("Unknown enchantment in config: " + enchantName);
                }
            }
        }

        List<String> effects = getConfig().getStringList("disabled-effects");
        for (String effectName : effects) {
            Optional<XPotion> xPotion = XPotion.matchXPotion(effectName);
            if (xPotion.isPresent() && xPotion.get().getPotionEffectType() != null) {
                disabledEffects.add(xPotion.get().getPotionEffectType());
            } else {
                getLogger().warning("Unknown potion effect in config: " + effectName);
            }
        }
    }

    public Map<Enchantment, Integer> getEnchantmentLimits() {
        return enchantmentLimits;
    }

    public Set<PotionEffectType> getDisabledEffects() {
        return disabledEffects;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("eem")) {
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                if (sender.hasPermission("eem.admin")) {
                    loadConfiguration();
                    sender.sendMessage(ChatColor.GREEN + "EEM configuration reloaded.");
                    return true;
                } else {
                    sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
                    return true;
                }
            }
        }
        return false;
    }
}

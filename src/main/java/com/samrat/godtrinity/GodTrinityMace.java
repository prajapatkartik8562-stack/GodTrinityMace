package com.samrat.godtrinity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class GodTrinityMace extends JavaPlugin implements Listener {
    private NamespacedKey relicKey;
    private NamespacedKey formKey;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    private static final String[] FORMS = {
        "CELESTIAL BURST", "STORM HALO", "SOLAR WINGS"
    };

    @Override
    public void onEnable() {
        relicKey = new NamespacedKey(this, "god_trinity_relic");
        formKey = new NamespacedKey(this, "god_trinity_form");
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("God Trinity Mace cosmetic relic enabled.");
    }

    private ItemStack createRelic() {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§d✦ §lGOD TRINITY RELIC §d✦");
        meta.setLore(java.util.List.of(
            "§7A relic of three celestial forms.",
            "§eRight-click §7to unleash a visual effect.",
            "§bSneak + right-click §7to change form.",
            "§8Cosmetic only — no damage or combat buffs."
        ));
        meta.getPersistentDataContainer().set(relicKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(formKey, PersistentDataType.INTEGER, 0);
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("godtrinity")) return false;
        if (!sender.hasPermission("godtrinity.admin")) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }
        if (args.length == 0 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage("§dUsage: /godtrinity give [player]");
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage("§cThat player is not online.");
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage("§cConsole usage: /godtrinity give <player>");
            return true;
        }

        Map<Integer, ItemStack> leftovers = target.getInventory().addItem(createRelic());
        leftovers.values().forEach(item -> target.getWorld().dropItemNaturally(target.getLocation(), item));
        target.sendMessage("§d✦ You received the §lGOD TRINITY RELIC§r§d!");
        if (sender != target) sender.sendMessage("§aGave the relic to " + target.getName() + ".");
        return true;
    }

    @EventHandler
    public void onRelicUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(relicKey, PersistentDataType.BYTE)) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        int form = meta.getPersistentDataContainer().getOrDefault(formKey, PersistentDataType.INTEGER, 0);

        if (player.isSneaking()) {
            form = (form + 1) % FORMS.length;
            meta.getPersistentDataContainer().set(formKey, PersistentDataType.INTEGER, form);
            meta.setLore(java.util.List.of(
                "§7A relic of three celestial forms.",
                "§eRight-click §7to unleash a visual effect.",
                "§bSneak + right-click §7to change form.",
                "§dCurrent form: §f" + FORMS[form],
                "§8Cosmetic only — no damage or combat buffs."
            ));
            item.setItemMeta(meta);
            player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1.5f);
            player.sendMessage("§d✦ Form changed: §f" + FORMS[form]);
            return;
        }

        long now = System.currentTimeMillis();
        long readyAt = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now < readyAt) {
            player.sendMessage("§cRelic recharging: " + ((readyAt - now + 999) / 1000) + "s");
            return;
        }
        cooldowns.put(player.getUniqueId(), now + 4000L);
        playForm(player, form);
    }

    private void playForm(Player player, int form) {
        Location center = player.getLocation().add(0, 1.0, 0);
        switch (form) {
            case 0 -> {
                player.getWorld().spawnParticle(Particle.END_ROD, center, 90, 1.2, 1.0, 1.2, 0.08);
                player.getWorld().spawnParticle(Particle.FLASH, center, 1);
                player.getWorld().playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.4f);
                player.sendMessage("§d✦ Celestial Burst!");
            }
            case 1 -> {
                for (int i = 0; i < 3; i++) {
                    double y = 0.35 + i * 0.45;
                    for (int j = 0; j < 24; j++) {
                        double angle = (Math.PI * 2 * j) / 24.0;
                        Location point = center.clone().add(Math.cos(angle) * 1.1, y, Math.sin(angle) * 1.1);
                        player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, point, 1, 0, 0, 0, 0);
                    }
                }
                player.getWorld().playSound(center, Sound.BLOCK_BEACON_POWER_SELECT, 1f, 0.8f);
                player.sendMessage("§b⚡ Storm Halo!");
            }
            default -> {
                player.getWorld().spawnParticle(Particle.FLAME, center, 55, 0.7, 1.0, 0.7, 0.025);
                player.getWorld().spawnParticle(Particle.WAX_ON, center, 35, 0.8, 0.8, 0.8, 0.1);
                player.getWorld().spawnParticle(Particle.END_ROD, center, 25, 0.5, 1.0, 0.5, 0.04);
                player.getWorld().playSound(center, Sound.ITEM_TOTEM_USE, 0.7f, 1.7f);
                player.sendMessage("§6✧ Solar Wings!");
            }
        }
    }
}

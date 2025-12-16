package com.lingnc.battertotem;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionEffectType.Category;

public class TotemListener implements Listener {
    private final BatterTotem plugin;

    public TotemListener(BatterTotem plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityResurrect(EntityResurrectEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Player player)) {
            return;
        }

        if (!plugin.isFeatureEnabled()) {
            return;
        }

        if (!player.hasPermission("battertotem.use")) {
            return;
        }

        // If the event is already allowed, the player is using a hand-held totem.
        if (!event.isCancelled()) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        int totemSlot = findTotemSlot(inventory);
        if (totemSlot < 0) {
            return;
        }

        consumeTotem(inventory, totemSlot);
        event.setCancelled(false);
        applyResurrectionEffects(player);
    }

    private int findTotemSlot(PlayerInventory inventory) {
        List<Integer> slots = new ArrayList<>();
        if (plugin.isPriorityHotbar()) {
            addHotbar(slots);
            addStorage(slots);
        } else {
            addStorage(slots);
            addHotbar(slots);
        }

        for (int slot : slots) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && item.getType() == Material.TOTEM_OF_UNDYING) {
                return slot;
            }
        }
        return -1;
    }

    private void addHotbar(List<Integer> slots) {
        for (int i = 0; i <= 8; i++) {
            slots.add(i);
        }
    }

    private void addStorage(List<Integer> slots) {
        if (!plugin.isAllowInnerInventory()) {
            return;
        }
        for (int i = 9; i <= 35; i++) {
            slots.add(i);
        }
    }

    private void consumeTotem(PlayerInventory inventory, int slot) {
        ItemStack stack = inventory.getItem(slot);
        if (stack == null) {
            return;
        }
        int newAmount = stack.getAmount() - 1;
        if (newAmount <= 0) {
            inventory.setItem(slot, null);
        } else {
            stack.setAmount(newAmount);
        }
    }

    private void applyResurrectionEffects(Player player) {
        player.setHealth(Math.max(1.0, player.getHealth()));
        removeHarmfulEffects(player);

        if (plugin.shouldApplyPotionEffects()) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 900, 1, false, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 1, false, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 800, 0, false, true, true));
        }

        player.playEffect(EntityEffect.TOTEM_RESURRECT);
        if (plugin.shouldPlaySound()) {
            player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
        }
        if (plugin.shouldPlayParticles()) {
            player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.0, 0), 50, 0.3, 0.7, 0.3, 0.1);
        }

        grantTotemAdvancement(player);
    }

    private void removeHarmfulEffects(Player player) {
        for (PotionEffect effect : player.getActivePotionEffects()) {
            PotionEffectType type = effect.getType();
            Category category = type.getEffectCategory();
            if (category == Category.HARMFUL) {
                player.removePotionEffect(type);
            }
        }
    }

    /**
     * 手动给予玩家原版 "超越生死" (Postmortal) 成就。
     */
    private void grantTotemAdvancement(Player player) {
        NamespacedKey key = NamespacedKey.minecraft("adventure/totem_of_undying");
        Advancement advancement = Bukkit.getAdvancement(key);
        if (advancement == null) {
            return;
        }

        AdvancementProgress progress = player.getAdvancementProgress(advancement);
        if (progress.isDone()) {
            return;
        }

        for (String criteria : progress.getRemainingCriteria()) {
            progress.awardCriteria(criteria);
        }
    }
}

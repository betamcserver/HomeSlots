package org.betamc.homeslots;

import com.legacyminecraft.poseidon.event.profile.PlayerProfileIdChangedEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.UUID;

/**
 * Migrates additional home slots when a player's UUID changes. Changes are
 * batched and saved once on the next tick.
 */
public class ProfileMigrationListener implements Listener {

    private final HomeSlotsPlugin plugin;

    private boolean flushScheduled;
    private int rekeyed;
    private int skipped;

    public ProfileMigrationListener(HomeSlotsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onProfileIdChanged(PlayerProfileIdChangedEvent event) {
        UUID oldId = event.getOldId();
        UUID newId = event.getNewId();
        HomeSlotsStorage storage = plugin.storage();
        if (oldId.equals(newId) || !storage.hasAdditionalHomeSlots(oldId)) return;

        if (storage.hasAdditionalHomeSlots(newId)) {
            Bukkit.getLogger().warning("[HomeSlots] Not migrating home slots of " + event.getProfile().getName()
                    + " from " + oldId + " to " + newId + ": home slots are already stored for the new UUID");
            skipped++;
            scheduleFlush();
            return;
        }

        storage.rekeyAdditionalHomeSlots(oldId, newId);
        rekeyed++;
        scheduleFlush();
    }

    private void scheduleFlush() {
        if (flushScheduled) return;
        flushScheduled = true;
        Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, this::flush, 1L);
    }

    private void flush() {
        flushScheduled = false;
        if (rekeyed > 0) {
            plugin.storage().save();
        }
        Bukkit.getLogger().info("[HomeSlots] Profile migration: " + rekeyed + " re-keyed, " + skipped + " skipped");
        rekeyed = 0;
        skipped = 0;
    }
}

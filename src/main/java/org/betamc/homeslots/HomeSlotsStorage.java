package org.betamc.homeslots;

import me.zavdav.zcore.player.OfflinePlayer;
import org.bukkit.util.config.Configuration;

import java.io.File;
import java.util.UUID;

public class HomeSlotsStorage extends Configuration {

    public HomeSlotsStorage(HomeSlotsPlugin plugin) {
        super(new File(plugin.getDataFolder(), "storage.yml"));
        load();
    }

    public int getAdditionalHomeSlots(OfflinePlayer player) {
        return getInt(player.getUuid().toString(), 0);
    }

    public void incrementAdditionalHomeSlots(OfflinePlayer player) {
        setProperty(player.getUuid().toString(), getAdditionalHomeSlots(player) + 1);
    }

    public boolean hasAdditionalHomeSlots(UUID uuid) {
        return getProperty(uuid.toString()) != null;
    }

    /**
     * Moves the additional home slots of {@code oldId} to {@code newId} without
     * saving. The caller must make sure that nothing is stored for {@code newId}.
     */
    public void rekeyAdditionalHomeSlots(UUID oldId, UUID newId) {
        Object slots = getProperty(oldId.toString());
        if (slots == null) return;
        removeProperty(oldId.toString());
        setProperty(newId.toString(), slots);
    }

}

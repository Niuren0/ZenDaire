package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.configuration.Configuration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

public class JumpPadListener implements Listener {

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        Configuration config = ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration();

        if (!config.getBoolean("jump-pad.enabled", true)) return;

        String worldName = config.getString("jump-pad.world", "world");
        if (!player.getWorld().getName().equalsIgnoreCase(worldName)) return;

        if (!player.isOnGround()) return;
        if (player.getVelocity().getY() > 0.1) return;

        String materialName = config.getString("jump-pad.material", "LIGHT_WEIGHTED_PRESSURE_PLATE").toUpperCase();
        Material material = Material.matchMaterial(materialName.toUpperCase());
        if (material == null) return;

        Block block = player.getLocation().getBlock();
        if (block.getType() != material) return;

        double forwardPower = config.getDouble("jump-pad.forward-power", 1.5);
        double upwardPower = config.getDouble("jump-pad.upward-power", 1.0);

        Vector launch = player.getLocation().getDirection().normalize().multiply(forwardPower);
        launch.setY(upwardPower);
        player.setVelocity(launch);

        String soundName = config.getString("jump-pad.sound");
        if (soundName != null && !soundName.trim().isEmpty()) {
            try {
                Sound sound = Sound.valueOf(soundName.toUpperCase());
                player.playSound(player.getLocation(), sound, 1f, 1f);
            } catch (IllegalArgumentException ignored) {}
        }

        String particleName = config.getString("jump-pad.particle");
        if (particleName != null && !particleName.trim().isEmpty()) {
            try {
                Particle particle = Particle.valueOf(particleName.toUpperCase());
                player.spawnParticle(particle, player.getLocation(), 10);
            } catch (IllegalArgumentException ignored) {}
        }
    }
}

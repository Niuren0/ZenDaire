package com.softepen.zenDaire.manager;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.util.NLogger;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;

import java.io.File;
import java.util.Random;

public class WorldManager {

    public World createVoidWorld(String name) {
        if (Bukkit.getWorld(name) != null) {
            NLogger.warn("Dünya zaten mevcut: " + name);
            return null;
        }

        WorldCreator creator = new WorldCreator(name);
        creator.generator(new VoidWorldGenerator());
        creator.environment(World.Environment.NORMAL);
        creator.type(WorldType.FLAT);
        creator.generateStructures(false);

        World world = creator.createWorld();
        if (world == null) {
            NLogger.error("Dünya oluşturulamadı: " + name);
            return null;
        }

        world.setSpawnFlags(false, false);
        world.setAutoSave(false);

        world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
        world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        world.setGameRule(GameRule.DO_FIRE_TICK, false);
        world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        world.setGameRule(GameRule.FALL_DAMAGE, false);
        world.setGameRule(GameRule.SHOW_DEATH_MESSAGES, false);

        return world;
    }

    public boolean deleteWorldFile(File path) {
        if (!path.exists()) return false;

        File[] files = path.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteWorldFile(file);
                } else {
                    if (!file.delete()) {
                        NLogger.warn("Silinemedi: " + file.getAbsolutePath());
                    }
                }
            }
        }

        return path.delete();
    }

    public void deleteWorldByName(String worldName) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) return;

        Location fallback = ZenDaire.getInstance().getCacheManager().getLobbyLocation();
        for (Player player : world.getPlayers()) {
            player.teleport(fallback);
        }

        for (Chunk chunk : world.getLoadedChunks()) {
            chunk.unload(false);
        }

        Bukkit.unloadWorld(world, false);

        File worldFolder = new File(Bukkit.getWorldContainer(), worldName);
        if (deleteWorldFile(worldFolder)) {
            NLogger.info("Dünya başarıyla silindi: " + worldName);
        } else {
            NLogger.warn("Dünya silinemedi: " + worldName);
        }
    }

    public static class VoidWorldGenerator extends ChunkGenerator {
        @Override
        public ChunkData generateChunkData(World world, Random random, int chunkX, int chunkZ, BiomeGrid biome) {
            return createChunkData(world);
        }

        @Override
        public boolean isParallelCapable() {
            return true;
        }
    }
}
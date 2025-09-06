package com.softepen.zenDaire.util;

import com.fastasyncworldedit.core.FaweAPI;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.function.pattern.Pattern;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.block.BaseBlock;
import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.block.BlockTypes;
import org.bukkit.Location;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashSet;
import java.util.Set;

public class SchematicUtil {

    public static void paste(String schematicName, Location pasteLocation) {
        File schematicFile = new File(
                "plugins/FastAsyncWorldEdit/schematics/" + schematicName + ".schem"
        );

        if (!schematicFile.exists()) {
            NLogger.warn("Şema dosyası bulunamadı: " + schematicFile.getPath());
            return;
        }

        World worldEditWorld = FaweAPI.getWorld(pasteLocation.getWorld().getName());
        BlockVector3 pasteVector = BlockVector3.at(pasteLocation.getX(), pasteLocation.getY(), pasteLocation.getZ());

        ClipboardFormat format = ClipboardFormats.findByFile(schematicFile);
        try (ClipboardReader reader = format.getReader(new FileInputStream(schematicFile))) {
            Clipboard clipboard = reader.read();

            try (EditSession editSession = WorldEdit.getInstance().newEditSession(worldEditWorld)) {
                Operation operation = new ClipboardHolder(clipboard)
                        .createPaste(editSession)
                        .to(pasteVector)
                        .ignoreAirBlocks(false)
                        .build();
                Operations.complete(operation);
            }
        } catch (Exception e) {
            NLogger.error("Şema yapıştırılırken bir hata oluştu: " + schematicName);
        }
    }

    public static void replaceBlocksInArea(Location min, Location max, BlockType from, BlockType to) {
        if (!min.getWorld().equals(max.getWorld())) {
            throw new IllegalArgumentException("Minimum ve maksimum lokasyonlar farklı dünyalarda olamaz!");
        }

        World worldEditWorld = BukkitAdapter.adapt(min.getWorld());
        BlockVector3 minVector = BukkitAdapter.asBlockVector(min);
        BlockVector3 maxVector = BukkitAdapter.asBlockVector(max);
        Region region = new CuboidRegion(worldEditWorld, minVector, maxVector);

        Set<BlockType> fromSet = new HashSet<>();
        fromSet.add(from);

        replaceBlocks(region, fromSet, to.getDefaultState());
    }

    private static void replaceBlocks(Region region, Set<BlockType> fromSet, Pattern toPattern) {
        if (region == null) {
            return;
        }

        World world = region.getWorld();

        Set<BaseBlock> fromAsBaseBlocks = new HashSet<>();
        for (BlockType type : fromSet) {
            if (type != null) {
                fromAsBaseBlocks.add(type.getDefaultState().toBaseBlock());
            }
        }

        try (EditSession editSession = WorldEdit.getInstance().newEditSession(world)) {
            editSession.replaceBlocks(region, fromAsBaseBlocks, toPattern);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void clearArenaForDeathmatch(Location min, Location max) {
        if (!min.getWorld().equals(max.getWorld())) {
            throw new IllegalArgumentException("Minimum ve maksimum lokasyonlar farklı dünyalarda olamaz!");
        }

        World worldEditWorld = BukkitAdapter.adapt(min.getWorld());
        BlockVector3 minVector = BukkitAdapter.asBlockVector(min);
        BlockVector3 maxVector = BukkitAdapter.asBlockVector(max);
        Region region = new CuboidRegion(worldEditWorld, minVector, maxVector);

        Set<BlockType> fromSet = new HashSet<>();
        fromSet.add(BlockTypes.STRIPPED_BIRCH_WOOD);
        fromSet.add(BlockTypes.STRIPPED_BIRCH_LOG);
        fromSet.add(BlockTypes.BIRCH_WOOD);
        fromSet.add(BlockTypes.BIRCH_LOG);
        fromSet.add(BlockTypes.BIRCH_PLANKS);
        fromSet.add(BlockTypes.BIRCH_DOOR);
        fromSet.add(BlockTypes.BIRCH_BUTTON);
        fromSet.add(BlockTypes.BIRCH_SLAB);
        fromSet.add(BlockTypes.BIRCH_STAIRS);
        fromSet.add(BlockTypes.BIRCH_FENCE);
        fromSet.add(BlockTypes.BIRCH_FENCE_GATE);
        fromSet.add(BlockTypes.BIRCH_TRAPDOOR);
        fromSet.add(BlockTypes.BIRCH_PRESSURE_PLATE);

        fromSet.add(BlockTypes.STRIPPED_OAK_WOOD);
        fromSet.add(BlockTypes.STRIPPED_OAK_LOG);
        fromSet.add(BlockTypes.OAK_WOOD);
        fromSet.add(BlockTypes.OAK_LOG);
        fromSet.add(BlockTypes.OAK_PLANKS);
        fromSet.add(BlockTypes.OAK_DOOR);
        fromSet.add(BlockTypes.OAK_BUTTON);
        fromSet.add(BlockTypes.OAK_SLAB);
        fromSet.add(BlockTypes.OAK_STAIRS);
        fromSet.add(BlockTypes.OAK_FENCE);
        fromSet.add(BlockTypes.OAK_FENCE_GATE);
        fromSet.add(BlockTypes.OAK_TRAPDOOR);
        fromSet.add(BlockTypes.OAK_PRESSURE_PLATE);

        fromSet.add(BlockTypes.CRAFTING_TABLE);
        fromSet.add(BlockTypes.FURNACE);

        fromSet.add(BlockTypes.COBBLESTONE);
        fromSet.add(BlockTypes.COBBLESTONE_SLAB);
        fromSet.add(BlockTypes.COBBLESTONE_STAIRS);
        fromSet.add(BlockTypes.STONE);
        fromSet.add(BlockTypes.STONE_SLAB);
        fromSet.add(BlockTypes.STONE_STAIRS);
        fromSet.add(BlockTypes.STONE_BRICKS);
        fromSet.add(BlockTypes.STONE_BRICK_SLAB);
        fromSet.add(BlockTypes.STONE_BRICK_STAIRS);

        replaceBlocks(region, fromSet, BlockTypes.AIR);
    }
}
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

}
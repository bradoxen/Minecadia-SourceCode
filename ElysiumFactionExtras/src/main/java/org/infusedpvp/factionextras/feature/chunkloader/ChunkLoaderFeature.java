package org.infusedpvp.factionextras.feature.chunkloader;

import lombok.Getter;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.chunkloader.command.ChunkloaderCommand;
import org.infusedpvp.factionextras.feature.chunkloader.listener.ChunkLoaderListener;
import org.infusedpvp.factionextras.feature.chunkloader.manager.ChunkLoaderManager;
import org.infusedpvp.factionextras.feature.chunkloader.struct.ChunkLoaderType;
import org.infusedpvp.factionextras.feature.chunkloader.struct.Chunkloader;
import org.infusedpvp.factionextras.feature.chunkloader.struct.LocationAPI;
import org.infusedpvp.factionextras.feature.chunkloader.task.ChunkLoaderTask;
import org.infusedpvp.features.Feature;

import java.io.*;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ChunkLoaderFeature extends Feature {

    @Getter
    private ChunkLoaderManager manager;
    private File saveFile;

    public ChunkLoaderFeature() {
        super("Chunk_Loaders", "&b&lChunk Loader &8➼ &7");
    }

    @Override
    public void onEnable() {
        this.manager = new ChunkLoaderManager(this);
        this.saveFile = new File(FactionExtras.getInstance().getDataFolder(), "data" + File.separator + "chunkloaders.dat");
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new ChunkloaderCommand(this));
        Bukkit.getPluginManager().registerEvents(new ChunkLoaderListener(this), FactionExtras.getInstance());
        RunnableBuilder.bind(new ChunkLoaderTask(this)).runSyncTimer(100L, 10L);
        setup();
        readLocations();
        RunnableBuilder.bind(this::writeLocations).runSyncTimer(0L, 10 * 60 * 20L);
    }

    @Override
    public void onDisable() {
        writeLocations();
    }

    @SneakyThrows
    public void setup() {
        if(!saveFile.exists()) {
            new File(FactionExtras.getInstance().getDataFolder(), "data").mkdirs();
            saveFile.createNewFile();
        }
    }

    @SneakyThrows
    public void readLocations() {
        BufferedReader reader = new BufferedReader(new FileReader(saveFile));
        Scanner scanner = new Scanner(reader);
        while (scanner.hasNext()) {
            LocationAPI api = LocationAPI.deserialize(scanner.next());
            Location location = new Location(api.getWorld(), api.getX(), api.getY(), api.getZ());
            if(location.getBlock().getType() != Material.BEACON) {
                continue;
            }
            Chunkloader chunkloader = new Chunkloader(location, ChunkLoaderType.NORMAL);
        }
        scanner.close();
        reader.close();
    }

    @SneakyThrows
    public void writeLocations() {
        PrintWriter writer = new PrintWriter(new FileWriter(saveFile));
        writer.write("");
        for(Chunkloader chunkloader : getManager().getPlacedLoaders().keySet()) {
            if(chunkloader.getLocation().getBlock().getType() != Material.BEACON) {
                chunkloader.remove();
                continue;
            }
            LocationAPI api = new LocationAPI(chunkloader.getLocation(), chunkloader.getLastTimeStarted());
            writer.println(api.serialize());
        }
        writer.close();
    }
}
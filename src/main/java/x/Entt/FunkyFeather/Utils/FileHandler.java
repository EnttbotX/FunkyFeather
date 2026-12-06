package x.Entt.FunkyFeather.Utils;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import x.Entt.FunkyFeather.FF;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class FileHandler {
    private final FF plugin;
    private final File dataFolder;
    private final Map<String, FileConfiguration> configurations = new HashMap<>();

    public FileHandler(FF plugin) {
        this.plugin = plugin;
        this.dataFolder = plugin.getDataFolder();
    }

    public void saveDefaults() {
        dataFolder.mkdirs();

        for (FileType type : FileType.values()) {
            String name = type.getFileName();
            File file = getFile(name);

            if (!file.exists())
                plugin.saveResource(name + ".yml", false);

            load(name);
        }
    }

    public FileConfiguration get(FileType type) {
        return get(type.getFileName());
    }

    public FileConfiguration get(String name) {
        File file = getFile(name);

        if (!file.exists()) return null;
        return configurations.computeIfAbsent(name, key -> YamlConfiguration.loadConfiguration(file));
    }

    public FileConfiguration load(FileType type) {
        return load(type.getFileName());
    }

    public FileConfiguration load(String name) {
        FileConfiguration configuration =
                YamlConfiguration.loadConfiguration(getFile(name));

        configurations.put(name, configuration);
        return configuration;
    }

    public void save(FileType type) {
        save(type.getFileName());
    }

    public void save(String name) {
        FileConfiguration configuration = get(name);

        if (configuration == null)
            configuration = new YamlConfiguration();

        save(name, configuration);
    }

    public void save(FileType type, FileConfiguration configuration) {
        save(type.getFileName(), configuration);
    }

    public void save(String name, FileConfiguration configuration) {
        File file = getFile(name);

        try {
            file.getParentFile().mkdirs();

            if (!file.exists())
                file.createNewFile();

            configuration.save(file);
            configurations.put(name, configuration);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + file.getName(), e);
        }
    }

    public Map<String, FileConfiguration> loadFiles(String directory) {
        File folder = new File(dataFolder, directory);

        if (!folder.exists() || !folder.isDirectory())
            return Map.of();

        File[] files = folder.listFiles((dir, name) ->
                name.endsWith(".yml")
        );

        if (files == null)
            return Map.of();

        Map<String, FileConfiguration> loaded = new HashMap<>();

        for (File file : files) {
            String name = file.getName().replaceFirst("\\.yml$", "");
            String path = directory + "/" + name;

            FileConfiguration configuration =
                    YamlConfiguration.loadConfiguration(file);

            configurations.put(path, configuration);
            loaded.put(name, configuration);
        }

        return loaded;
    }

    public File getFile(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Invalid file name: " + name);

        File file = new File(dataFolder, name + ".yml");

        if (!file.toPath().normalize().startsWith(dataFolder.toPath().normalize()))
            throw new IllegalArgumentException("Invalid file path: " + name);

        return file;
    }
}
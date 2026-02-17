package fr.heko.configuration;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import fr.heko.Main;

public class CustomConfig {
    private final Main main;
    private final String fileName;
    private File configFile;
    private FileConfiguration fileConfiguration;

    public CustomConfig(Main main, String fileName) {
        this.main = main;
        this.fileName = fileName;
        create();
    }

    public void create() {
        configFile = new File(main.getDataFolder(), fileName);

        if (!configFile.exists()){
            main.saveResource(fileName, false);
        }
        fileConfiguration = YamlConfiguration.loadConfiguration(configFile);

        try (InputStreamReader reader = new InputStreamReader(main.getResource(fileName), StandardCharsets.UTF_8)) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(reader);
            fileConfiguration.setDefaults(defConfig);
        } catch (IOException ignored) {}
    }

    public FileConfiguration get() {
        return fileConfiguration;
    }

    public void save() {
        try {
            fileConfiguration.save(configFile);
        } catch(IOException e) {
            main.getLogger().severe("Impossible de sauvegarder "+fileName);
            e.printStackTrace();
        }
    }

    public void reload() {
        fileConfiguration = YamlConfiguration.loadConfiguration(configFile);
        main.getLogger().info(fileName+" rechargé !");
    }
}

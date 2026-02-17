package fr.heko.configuration;

import fr.heko.Main;

public class ConfigManager {
    private final Main main;

    public CustomConfig config;
    public CustomConfig messages;
    public CustomConfig settings;

    public ConfigManager(Main main){
        this.main = main;
    }
    
    public void loadAllConfigs(){
        config = new CustomConfig(main, "config.yml");
        messages = new CustomConfig(main, "messages.yml");
        settings = new CustomConfig(main, "settings.yml");
    }

    public void reloadAllConfigs() {
        config.reload();
        messages.reload();
        settings.reload();
    }
}

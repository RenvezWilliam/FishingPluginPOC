package fr.heko;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import fr.heko.configuration.ConfigManager;
import fr.heko.fishing.FishingListener;
import fr.heko.fishing.FishingSession;

public class Main extends JavaPlugin {
  private static final Logger LOGGER=Logger.getLogger("fishing");
  private ConfigManager configManager;

  private Map<UUID, FishingSession> sessions = new HashMap<>();

  public void onEnable()
  {
    configManager = new ConfigManager(this);
    configManager.loadAllConfigs();

    getServer().getPluginManager().registerEvents(new FishingListener(this), this);

    LOGGER.info("fishing enabled");
  }

  public void putSessionToSessions(Player p, FishingSession s) {
    sessions.put(p.getUniqueId(), s);
  }

  public boolean isInSession(Player p) {
    return sessions.containsKey(p.getUniqueId());
  }

  public FishingSession getSession(Player p) {
    return sessions.get(p.getUniqueId());
  }

  public void removeSession(Player p){
    sessions.remove(p.getUniqueId());
  }

  public ConfigManager getConfigManager() {
    return configManager;
  }

}

package fr.heko.fishing;

import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import fr.heko.Main;
import net.kyori.adventure.text.Component;

public class FishingListener implements Listener {
    private Main main;
    
    public FishingListener(Main main) {
        this.main = main;
    }

    // Si le joueur pêche (et/ou qu'une nouvelle action arrive)
    @EventHandler
    public void onFish(PlayerFishEvent e) {
        Player player = e.getPlayer();
        FishingSession session = main.getSession(player);

        // On ne veut bloquer la pêche vanilla si le mini-jeu est lancé
        if (!(session == null)) {
            if (e.getState() == PlayerFishEvent.State.LURED) {
                e.setCancelled(false);
                return;
            }
        }

        if (e.getState() == PlayerFishEvent.State.FISHING) {
            FishHook hook = e.getHook();

            hook.setMinWaitTime(20); //temps min : 1 seconde
            hook.setMaxWaitTime(60); //temps max : 3 secondes
        }

        // Ca mord, on lance une session de pêche (mini-jeu)
        if (e.getState() == PlayerFishEvent.State.BITE) {
            FishingSession s = new FishingSession();
            s.hook = e.getHook();
            s.state = FishingState.PULLING;
            s.progress = 30;
            s.requiredProgress = 100;
            s.timeBeforeChange = 10;
            s.timeBeforeUnprogress = 10;
            s.timeBeforePlayingSound = 0;

            main.putSessionToSessions(player, s);
            startFishingGame(player, s);

            FishHook hook = e.getHook();
            hook.setMaxWaitTime(20*999999); //temps max : beaucoup secondes
            hook.setMinWaitTime(20*999999); //temps min : beaucoup secondes
        }

        
        // On ne veut pas qu'il attrape le poisson, on lui donnera nous-même
        if (e.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            e.setCancelled(true);
        }

        // On empêche au joueur de reprendre sa canne s'il est en session de pêche, ce serait dommage pour le mini-jeu
        if (e.getState() == PlayerFishEvent.State.REEL_IN) {
            if (main.isInSession(player)) {
                e.setCancelled(true);
            }
        }
    }

    // Interaction avec le mini-jeu.
    @EventHandler
    public void interactGame(PlayerInteractEvent e) {
        if (! e.getAction().isRightClick()) return;


        Player player = e.getPlayer();
        FishingSession session = main.getSession(player);

        if (session == null) return;

        if (session.state == FishingState.PULLING) {
            session.progress -= 7; // retire 7 points si le joueur tire alors que le poisson tire aussi
        } else {
            session.progress += 3; // ajoute 3 points si le joueur tire et que le poisson se repose
        }

        // Joue le son adéquat
        if (session.state == FishingState.RESTING) {
            double pitch = (double) session.progress / session.requiredProgress * 1.5;
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.1f, (float) pitch);
        } else {
            player.playSound(player.getLocation(), Sound.ITEM_LEAD_BREAK, 0.8f, 1.0f);
        }

        // Condition de fin de jeu
        if (session.progress >= session.requiredProgress) {
            winFishingGame(player);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.1f, 2.0f);
        } else if (session.progress <= 0) {
            failFishingGame(player);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BANJO, 0.2f, 0.0f);
        }
    }

    // Lance le jeu (l'"""ia""" du poisson) 
    public void startFishingGame(Player p, FishingSession s) {
        Bukkit.getScheduler().runTaskTimer(main, task -> {
            FishingSession session = main.getSession(p);
            // Retire la session si elle n'a plus lieu d'exister
            if (session == null
                || !p.isOnline()
                || session.hook == null
                || session.hook.isDead()
                || p.getInventory().getItemInMainHand().getType() != Material.FISHING_ROD) {
                task.cancel();
                return;
            }
            // timer
            s.timeBeforeChange -= 1;
            s.timeBeforeUnprogress -= 1;

            // si le poisson tire : son + particule
            if (s.state == FishingState.PULLING) {
                s.timeBeforePlayingSound -= 1;
                if (s.timeBeforePlayingSound <= 0) {
                    float pitch = 0.8f + ThreadLocalRandom.current().nextFloat() * 0.4f;
                    p.playSound(p.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 0.8f, pitch);
                    s.timeBeforePlayingSound = 1;
                }
                

                if (s.state == FishingState.PULLING && s.hook != null) {
                Location loc = session.hook.getLocation().add(0, 0.3, 0); // un peu au-dessus du hook
                p.getWorld().spawnParticle(Particle.BUBBLE_POP, loc, 5, 0.3, 0, 0.3, 0.05);
}
            }

            // Changement d'état
            if (s.timeBeforeChange <= 0) {
                s.state = (s.state == FishingState.PULLING) ? FishingState.RESTING : FishingState.PULLING;
                s.timeBeforeChange = ThreadLocalRandom.current().nextInt(5,30);
            }

            // Progrès qui diminue dans le temps
            if (s.timeBeforeUnprogress <= 0) {
                s.progress -= 1;
                s.timeBeforeUnprogress = 5;
            }

            p.sendActionBar(Component.text(buildBar(s)));
        }, 2, 2);
    }

    private String buildBar(FishingSession s) {

    int totalBars = 30;

    double percent = (double) s.progress / s.requiredProgress;
    int filled = (int) (percent * totalBars) + 1;

    StringBuilder bar = new StringBuilder();

    for (int i = 0; i < totalBars; i++) {
        if (i < filled) {
            bar.append("█");
        } else {
            bar.append("░");
        }
    }

    String color = (s.state == FishingState.PULLING) ? "§c" : "§a";

    return "🐟 " + color + bar + " §r🎣";
}

    public void winFishingGame(Player p) {
        main.removeSession(p);
        p.sendMessage("§aPoisson attrapé !");
        
        p.getWorld().dropItem(p.getLocation(), new ItemStack(Material.COD));
    }

    public void failFishingGame(Player p) {
        main.removeSession(p);
        p.sendMessage("§cLe poisson s'est échappé...");
    }


}

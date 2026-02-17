package fr.heko.fishing;

import org.bukkit.entity.FishHook;

public class FishingSession {
    public FishHook hook;
    public FishingState state;
    public int timeBeforeChange;
    public int timeBeforeUnprogress;
    public int timeBeforePlayingSound;
    public int progress;
    public int requiredProgress;
}

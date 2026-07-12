package com.crimsonwarpedcraft.vibebuilder.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Typed access to config.yml with sane defaults for every value, so a
 * missing or partial config never breaks the plugin.
 */
public class ConfigManager {
    private final JavaPlugin plugin;

    private String geminiApiKey;
    private String geminiModel;
    private double temperature;
    private int maxOutputTokens;
    private int requestTimeoutSeconds;
    private String extraInstructions;
    private int blocksPerTick;
    private int maxMillisPerTick;
    private int maxTotalBlocks;
    private int undoHistory;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    /** Reloads all values from disk. */
    public final void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.geminiApiKey = config.getString("gemini_api_key", "");
        this.geminiModel = config.getString("gemini_model", "gemini-2.5-flash");
        this.temperature = config.getDouble("generation.temperature", 0.85);
        this.maxOutputTokens = config.getInt("generation.max_output_tokens", 32768);
        this.requestTimeoutSeconds = Math.max(10,
                config.getInt("generation.request_timeout_seconds", 120));
        this.extraInstructions = config.getString("generation.extra_instructions", "");
        this.blocksPerTick = Math.max(1, config.getInt("build.blocks_per_tick", 1500));
        this.maxMillisPerTick = Math.max(1, config.getInt("build.max_millis_per_tick", 4));
        this.maxTotalBlocks = Math.max(100, config.getInt("build.max_total_blocks", 500000));
        this.undoHistory = Math.max(1, config.getInt("undo.history", 5));
    }

    public String getGeminiApiKey() {
        return geminiApiKey;
    }

    public String getGeminiModel() {
        return geminiModel;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getMaxOutputTokens() {
        return maxOutputTokens;
    }

    public int getRequestTimeoutSeconds() {
        return requestTimeoutSeconds;
    }

    public String getExtraInstructions() {
        return extraInstructions;
    }

    public int getBlocksPerTick() {
        return blocksPerTick;
    }

    public int getMaxMillisPerTick() {
        return maxMillisPerTick;
    }

    public int getMaxTotalBlocks() {
        return maxTotalBlocks;
    }

    public int getUndoHistory() {
        return undoHistory;
    }
}

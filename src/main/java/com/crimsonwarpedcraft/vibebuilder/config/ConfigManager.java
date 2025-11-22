package com.crimsonwarpedcraft.vibebuilder.config;

import com.crimsonwarpedcraft.vibebuilder.VibeBuilderPlugin;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {
    private final VibeBuilderPlugin plugin;
    private String geminiApiKey;
    private String geminiModel;
    private String systemInstructions;

    public ConfigManager(VibeBuilderPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();
        
        this.geminiApiKey = config.getString("gemini_api_key", "");
        this.geminiModel = config.getString("gemini_model", "gemini-1.5-flash");
        this.systemInstructions = config.getString("system_instructions", "");
    }

    public String getGeminiApiKey() {
        return geminiApiKey;
    }

    public String getGeminiModel() {
        return geminiModel;
    }

    public String getSystemInstructions() {
        return systemInstructions;
    }
}


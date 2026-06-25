package com.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;
import java.util.List;

public class AuthConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("serverlogin.json");

    public static String PASSWORD = "change_it";
    public static int MAX_ATTEMPTS = 3;
    public static int TIMEOUT_SECONDS = 30;
    public static List<String> ADMINS;
    public static String loginPrompt = "§eThis server is password-protected.\n§aUse /login <password> to join.";

    public static void load() {
        File file = CONFIG_PATH.toFile();
        if (!file.exists()) {
            createFile();
        }
        try (Reader reader = new FileReader(file)) {
            DefaultConfig cfg = GSON.fromJson(reader, DefaultConfig.class);
            if (cfg == null) cfg = new DefaultConfig();
            PASSWORD = cfg.password;
            MAX_ATTEMPTS = cfg.maxAttempts;
            TIMEOUT_SECONDS = cfg.loginTimeoutSeconds;
            ADMINS = cfg.adminPlayers;
        } catch (IOException e) {
            System.err.println("[ServerLogin] Failed to read config, using defaults: " + e.getMessage());
        }
    }

    private static void createFile() {
        File file = CONFIG_PATH.toFile();
        try (Writer writer = new FileWriter(file)) {
            GSON.toJson(new DefaultConfig(), writer);
        } catch (IOException e) {
            System.err.println("[ServerLogin] Failed to save config: " + e.getMessage());
        }
    }
}
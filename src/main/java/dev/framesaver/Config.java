package dev.framesaver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;

/** Settings from config/framesaver.json. A value of 0 turns that optimization off. */
public final class Config {
	public int backgroundFps = 15;
	public int itemDistance = 24;
	public int experienceOrbDistance = 24;
	public int itemFrameDistance = 48;
	public int armorStandDistance = 48;
	public int paintingDistance = 64;
	public int blockEntityDistance = 48;
	public int mobDistance = 80;
	public int maxNewParticlesPerTick = 400;
	public int maxDropsDrawn = 256;
	public int targetFps = 60;
	public boolean hideBehindWalls = true;

	private static Config instance = load();
	private static long lastCheck;
	private static long lastModified = modified();

	public static Config get() {
		return instance;
	}

	/** Picks up edits to the file while the game is running. */
	public static void reloadIfChanged() {
		long now = System.nanoTime();
		if (now - lastCheck < 1_000_000_000L) return;
		lastCheck = now;

		if (modified() != lastModified) {
			instance = load();
			lastModified = modified();
		}
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("framesaver.json");
	}

	private static long modified() {
		try {
			return Files.getLastModifiedTime(file()).toMillis();
		} catch (IOException e) {
			return 0;
		}
	}

	private static Config load() {
		Path file = file();
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		Config config = new Config();

		try {
			if (Files.exists(file)) {
				Config read = gson.fromJson(Files.readString(file), Config.class);
				if (read != null) config = read;
			}
			// Written back so that new settings show up in an older file
			Files.createDirectories(file.getParent());
			Files.writeString(file, gson.toJson(config));
		} catch (IOException | JsonParseException e) {
			// A broken file is left untouched and the defaults are used
			System.err.println("[FrameSaver] Could not use " + file + ": " + e.getMessage());
		}

		return config;
	}
}

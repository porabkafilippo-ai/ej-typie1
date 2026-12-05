package pl.pvpvisuals;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Prosty config: config/pvpvisuals_lines.txt - jedna linijka tekstu na wiersz (cytaty, teksty piosenek itp.). */
public class Config {
    public static final List<String> lines = new ArrayList<>();
    public static boolean purpleTint = true;
    public static int lineSeconds = 5;

    public static void load() {
        lines.clear();
        try {
            Path p = FabricLoader.getInstance().getConfigDir().resolve("pvpvisuals_lines.txt");
            if (!Files.exists(p)) {
                Files.writeString(p, "Wpisz tu swoje linijki\nJedna na wiersz\nZmieniaja sie co kilka sekund\n");
            }
            for (String s : Files.readAllLines(p)) if (!s.isBlank()) lines.add(s.trim());
        } catch (Exception ignored) {}
        if (lines.isEmpty()) lines.add("PvP Visuals");
    }
}

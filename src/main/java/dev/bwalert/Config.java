package dev.bwalert;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.util.*;

public class Config {
    public boolean enabled = true;
    public int cooldownSec = 10;
    public int range = 40;
    public final Set<Integer> items = new LinkedHashSet<>();

    // имя -> id предмета в 1.8.9
    public static final Map<String, Integer> ALIASES = new LinkedHashMap<>();
    static {
        ALIASES.put("fireball", 385);
        ALIASES.put("tnt", 46);
        ALIASES.put("bow", 261);
        ALIASES.put("pearl", 368);
        ALIASES.put("gapple", 322);
        ALIASES.put("obsidian", 49);
        ALIASES.put("water", 326);
        ALIASES.put("egg", 344);
        ALIASES.put("sponge", 19);
        ALIASES.put("diamondsword", 276);
        ALIASES.put("ironsword", 267);
        ALIASES.put("stick", 280);
        ALIASES.put("potion", 373);
        ALIASES.put("shears", 359);
    }

    private File file() {
        return new File(FabricLoader.getInstance().getConfigDir().toFile(), "bwalert.properties");
    }

    public void load() {
        items.clear();
        Properties p = new Properties();
        File f = file();
        if (f.exists()) {
            try (FileInputStream in = new FileInputStream(f)) {
                p.load(in);
            } catch (IOException ignored) {}
        }
        enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
        cooldownSec = parse(p.getProperty("cooldown"), 10);
        range = parse(p.getProperty("range"), 40);
        String list = p.getProperty("items", "385,46,261");
        for (String s : list.split(",")) {
            if (!s.trim().isEmpty()) items.add(parse(s.trim(), -1));
        }
        items.remove(-1);
    }

    public void save() {
        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled));
        p.setProperty("cooldown", String.valueOf(cooldownSec));
        p.setProperty("range", String.valueOf(range));
        StringBuilder sb = new StringBuilder();
        for (int id : items) sb.append(id).append(',');
        p.setProperty("items", sb.toString());
        try (FileOutputStream out = new FileOutputStream(file())) {
            p.store(out, "BW Item Alert");
        } catch (IOException ignored) {}
    }

    private static int parse(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    public static String nameOf(int id) {
        for (Map.Entry<String, Integer> e : ALIASES.entrySet()) {
            if (e.getValue() == id) return e.getKey();
        }
        return "id:" + id;
    }

    public static Integer resolve(String s) {
        s = s.toLowerCase();
        if (ALIASES.containsKey(s)) return ALIASES.get(s);
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }
}

package dev.bwalert;

import net.minecraft.client.MinecraftClient;

public class Commands {
    /** @return true если сообщение было командой мода (и его не нужно слать на сервер) */
    public static boolean handle(String raw) {
        if (!raw.startsWith(".ba")) return false;
        String[] a = raw.trim().split("\\s+");
        if (!a[0].equals(".ba")) return false;

        MinecraftClient mc = MinecraftClient.getInstance();
        Config c = BwAlert.CONFIG;
        String sub = a.length > 1 ? a[1].toLowerCase() : "help";

        switch (sub) {
            case "on": c.enabled = true; c.save(); Tracker.msg(mc, "§a[BW] Включено"); break;
            case "off": c.enabled = false; c.save(); Tracker.msg(mc, "§c[BW] Выключено"); break;
            case "list": {
                StringBuilder sb = new StringBuilder();
                for (int id : c.items) sb.append(Config.nameOf(id)).append(", ");
                Tracker.msg(mc, "§e[BW] Отслеживаю: §f" + (sb.length() == 0 ? "ничего" : sb));
                break;
            }
            case "add":
            case "remove": {
                if (a.length < 3) { Tracker.msg(mc, "§c[BW] Укажи предмет: .ba " + sub + " <имя|id>"); break; }
                Integer id = Config.resolve(a[2]);
                if (id == null) { Tracker.msg(mc, "§c[BW] Неизвестный предмет. Список имён: .ba names"); break; }
                if (sub.equals("add")) c.items.add(id); else c.items.remove(id);
                c.save();
                Tracker.msg(mc, "§a[BW] Готово: " + sub + " " + Config.nameOf(id));
                break;
            }
            case "names":
                Tracker.msg(mc, "§e[BW] Имена: §f" + String.join(", ", Config.ALIASES.keySet()));
                break;
            case "cooldown":
            case "range": {
                if (a.length < 3) { Tracker.msg(mc, "§c[BW] Укажи число: .ba " + sub + " <число>"); break; }
                try {
                    int v = Math.max(1, Integer.parseInt(a[2]));
                    if (sub.equals("cooldown")) c.cooldownSec = v; else c.range = v;
                    c.save();
                    Tracker.msg(mc, "§a[BW] " + sub + " = " + v);
                } catch (NumberFormatException e) {
                    Tracker.msg(mc, "§c[BW] Нужно число");
                }
                break;
            }
            default:
                Tracker.msg(mc, "§e[BW] Команды: §f.ba on | off | list | names | add <предмет> | remove <предмет> | cooldown <сек> | range <блоки>");
        }
        return true;
    }
}

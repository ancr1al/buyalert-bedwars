package dev.bwalert;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;

import java.util.HashMap;
import java.util.Map;

public class Tracker {
    // "ник:id" -> время последнего оповещения
    private static final Map<String, Long> last = new HashMap<>();

    public static void tick(MinecraftClient mc) {
        Config c = BwAlert.CONFIG;
        if (!c.enabled || mc.world == null || mc.player == null) return;
        if (mc.player.age % 5 != 0) return; // проверяем 4 раза в секунду

        long now = System.currentTimeMillis();
        for (Object o : mc.world.playerEntities) {
            PlayerEntity p = (PlayerEntity) o;
            if (p == mc.player) continue;
            if (mc.player.distanceTo(p) > c.range) continue;

            ItemStack stack = p.inventory.getMainHandStack();
            if (stack == null) continue;
            int id = Item.getRawId(stack.getItem());
            if (!c.items.contains(id)) continue;

            String name = p.getGameProfile().getName();
            String key = name + ":" + id;
            Long prev = last.get(key);
            if (prev != null && now - prev < c.cooldownSec * 1000L) continue;
            last.put(key, now);

            msg(mc, "§c[BW] §f" + name + " §7держит §c" + Config.nameOf(id)
                    + " §7(" + Math.round(mc.player.distanceTo(p)) + "м)");
        }
    }

    public static void msg(MinecraftClient mc, String s) {
        mc.inGameHud.getChatHud().addMessage(new LiteralText(s));
    }
}

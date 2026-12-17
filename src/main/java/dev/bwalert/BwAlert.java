package dev.bwalert;

import net.fabricmc.api.ClientModInitializer;

public class BwAlert implements ClientModInitializer {
    public static final Config CONFIG = new Config();

    @Override
    public void onInitializeClient() {
        CONFIG.load();
    }
}

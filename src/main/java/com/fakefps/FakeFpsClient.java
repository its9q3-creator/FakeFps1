package com.fakefps;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class FakeFpsClient implements ClientModInitializer {
    private static FakeFpsConfig config;
    private static KeyBinding toggleKey;
    private static final Random RANDOM = new Random();

    private static float shown = 0;
    private static int target = 0;
    private static long nextChange = 0;

    @Override
    public void onInitializeClient() {
        config = FakeFpsConfig.load();
        shown = (config.min + config.max) / 2f;

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fakefps.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_END, "category.fakefps"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                config.enabled = !config.enabled;
                config.save();
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("fakefps")
                    .then(ClientCommandManager.literal("toggle").executes(ctx -> {
                        config.enabled = !config.enabled;
                        config.save();
                        ctx.getSource().sendFeedback(Text.literal("FakeFPS: " + (config.enabled ? "ON" : "OFF")));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("range")
                            .then(ClientCommandManager.argument("min", IntegerArgumentType.integer(1, 100000))
                                    .then(ClientCommandManager.argument("max", IntegerArgumentType.integer(1, 100000))
                                            .executes(ctx -> {
                                                int a = IntegerArgumentType.getInteger(ctx, "min");
                                                int b = IntegerArgumentType.getInteger(ctx, "max");
                                                config.min = Math.min(a, b);
                                                config.max = Math.max(a, b);
                                                config.save();
                                                ctx.getSource().sendFeedback(Text.literal(
                                                        "FakeFPS range: " + config.min + " - " + config.max));
                                                return 1;
                                            })))));
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!config.enabled || mc.options.hudHidden) return;

            long now = System.currentTimeMillis();
            if (now >= nextChange) {
                target = config.min + RANDOM.nextInt(Math.max(1, config.max - config.min + 1));
                nextChange = now + 300 + RANDOM.nextInt(400);
            }
            shown += (target - shown) * 0.15f;

            context.drawTextWithShadow(mc.textRenderer, Math.round(shown) + " fps", 4, 4, 0xFFFFFF);
        });
    }
  }

package com.example.aimassist.main.config;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class AimAssistConfigScreen extends Screen implements IConfigScreenFactory {
    private final Screen parent;

    public AimAssistConfigScreen(Screen parent) {
        super(Component.literal("Aim Assist Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        // 添加配置选项组件
        addRenderableWidget(Button.builder(Component.literal("Back"), button -> {
            minecraft.setScreen(parent);
        }).bounds(10, 10, 100, 20).build());
    }

    @Override
    public Screen createScreen(ModContainer modContainer, Screen screen) {
        return new AimAssistConfigScreen(parent);
    }
}

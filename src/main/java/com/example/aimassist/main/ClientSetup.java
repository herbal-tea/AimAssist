// ClientSetup.java
package com.example.aimassist.main;

import com.example.aimassist.main.config.KeyBindings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * 客户端设置类
 * 处理客户端专用的初始化任务
 */
@EventBusSubscriber(modid = "aimassist", value = Dist.CLIENT)
public class ClientSetup {
    /**
     * 客户端设置事件处理
     * 在FML客户端设置阶段调用
     *
     * @param event FML客户端设置事件
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // 客户端设置初始化代码
        // 可以在这里添加其他客户端初始化逻辑
    }

    /**
     * 注册按键绑定事件处理
     * 在按键映射注册阶段调用
     *
     * @param event 按键映射注册事件
     */
    @SubscribeEvent
    public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
        // 注册自定义按键绑定
        event.register(KeyBindings.ENTITY_LOCK_KEY);
    }
}

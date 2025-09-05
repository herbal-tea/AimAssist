// MouseInputHandler.java
package com.example.aimassist.main;

import com.example.aimassist.main.config.KeyBindings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

/**
 * 鼠标输入事件处理器
 * 处理鼠标相关的输入事件
 */
@EventBusSubscriber(modid = "aimassist", value = Dist.CLIENT)
public class MouseInputHandler {

    /**
     * 键盘输入事件处理
     * 处理键盘按键事件
     *
     * @param event 键盘输入事件
     */
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        handleKeyInput();
    }

    /**
     * 鼠标按键事件处理
     * 处理鼠标按键事件
     *
     * @param event 鼠标按键事件
     */
    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        handleKeyInput();
    }

    /**
     * 统一按键输入处理方法
     * 检查自定义按键是否被触发
     */
    private static void handleKeyInput() {
        // 检查实体锁定按键是否被按下
        if (KeyBindings.ENTITY_LOCK_KEY.consumeClick()) {
            ClientEvents.handleMiddleClick();
        }
    }
}

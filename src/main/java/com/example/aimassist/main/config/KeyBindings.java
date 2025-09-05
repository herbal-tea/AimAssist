// KeyBindings.java
package com.example.aimassist.main.config;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * 自定义按键绑定定义类
 * 定义模组使用的按键绑定
 */
public class KeyBindings {
    /**
     * 实体锁定按键绑定
     * 默认绑定到鼠标中键
     */
    public static final KeyMapping ENTITY_LOCK_KEY = new KeyMapping(
            "key.aimassist.lock_entity",           // 翻译键
            KeyConflictContext.IN_GAME,            // 冲突上下文 - 仅在游戏中生效
            InputConstants.Type.MOUSE,             // 输入类型 - 鼠标
            GLFW.GLFW_MOUSE_BUTTON_MIDDLE,         // 默认按键 - 鼠标中键
            "key.categories.aimassist"             // 按键分类
    );
}

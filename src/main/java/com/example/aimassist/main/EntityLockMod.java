// EntityLockMod.java
// 主 Mod 类
package com.example.aimassist.main;

import com.example.aimassist.main.config.AimAssistConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(EntityLockMod.MODID)
public class EntityLockMod {
    public static final String MODID = "aimassist";

    public EntityLockMod(ModContainer modContainer) {
        // 注册客户端配置文件
        modContainer.registerConfig(ModConfig.Type.CLIENT, AimAssistConfig.SPEC);

        // 注册客户端事件处理器
        ClientEvents.init();
    }
}

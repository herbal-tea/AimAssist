// AimAssistConfig.java
package com.example.aimassist.main.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Aim Assist Mod的配置类
 * 定义所有可由用户自定义的配置选项
 * 使用NeoForge的配置系统，支持自动保存和加载
 */
public class AimAssistConfig {
    // 配置构建器，用于定义所有配置选项
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // 平滑过渡速度配置项
    public static final ModConfigSpec.DoubleValue SMOOTHING_SPEED;

    // 最大锁定距离配置项
    public static final ModConfigSpec.DoubleValue MAX_LOCK_DISTANCE;

    // 实体类型过滤配置项
    public static final ModConfigSpec.ConfigValue<String> ENTITY_TYPE_FILTERS;

    // 锁定成功时显示的消息
    public static final ModConfigSpec.ConfigValue<String> LOCK_MESSAGE;

    // 取消锁定时显示的消息
    public static final ModConfigSpec.ConfigValue<String> UNLOCK_MESSAGE;

    // 未找到可锁定实体时显示的消息
    public static final ModConfigSpec.ConfigValue<String> NO_ENTITY_MESSAGE;

    // 静态初始化块，在类加载时执行
    static {
        // 直接定义配置项，不使用额外的分类
        SMOOTHING_SPEED = BUILDER
                .comment("平滑过渡速度 (0.0 - 1.0, 值越大越快)")
                .defineInRange("smoothing_speed", 0.2, 0.01, 1.0);

        MAX_LOCK_DISTANCE = BUILDER
                .comment("最大锁定距离 (方块)")
                .defineInRange("max_lock_distance", 128.0, 1.0, 512.0);

        ENTITY_TYPE_FILTERS = BUILDER
                .comment("允许锁定的实体类型 (逗号分隔, 留空表示允许所有实体)")
                .define("entity_type_filters", "");

        LOCK_MESSAGE = BUILDER
                .comment("锁定实体时的消息")
                .define("lock_message", "已锁定实体: %s");

        UNLOCK_MESSAGE = BUILDER
                .comment("取消锁定时的消息")
                .define("unlock_message", "取消实体锁定");

        NO_ENTITY_MESSAGE = BUILDER
                .comment("未找到可锁定实体时的消息")
                .define("no_entity_message", "未找到可锁定的实体");
    }

    // 构建最终的配置规范
    public static final ModConfigSpec SPEC = BUILDER.build();
}

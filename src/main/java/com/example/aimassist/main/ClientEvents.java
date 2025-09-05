// ClientEvents.java
package com.example.aimassist.main;

import com.example.aimassist.main.config.AimAssistConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@EventBusSubscriber(value = Dist.CLIENT, modid = "aimassist")
public class ClientEvents {
    private static Entity lockedEntity = null;
    private static final Minecraft minecraft = Minecraft.getInstance();

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        // 如果已锁定实体，调整视角跟随实体
        if (lockedEntity != null && lockedEntity.isAlive()) {
            // 在跟踪过程中检查距离
            if (isWithinDistanceLimit(lockedEntity)) {
                smoothLookAtEntity(lockedEntity);
            } else {
                // 距离超出限制，取消锁定
                Entity entity = lockedEntity;
                lockedEntity = null;
                if (minecraft.player != null) {
                    minecraft.player.displayClientMessage(
                            net.minecraft.network.chat.Component.literal("目标距离过远，已取消锁定"), true);
                }
            }
        } else if (lockedEntity != null) {
            // 实体已不存在，取消锁定
            lockedEntity = null;
        }
    }

    // 处理鼠标输入
    public static void handleMiddleClick() {
        if (minecraft.player == null) return;

        // 检查配置是否已加载
        if (!isConfigLoaded()) {
            minecraft.player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("配置尚未加载完成，请稍后再试"), true);
            return;
        }

        if (lockedEntity != null) {
            // 如果已锁定实体，取消锁定
            lockedEntity = null;
            minecraft.player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            AimAssistConfig.UNLOCK_MESSAGE.get()), true);
        } else {
            // 使用自定义的视线检测（准星对准的实体）
            Entity targetEntity = getEntityFromCustomRayTrace();

            if (targetEntity != null) {
                // 检查目标实体是否在允许的最大距离内
                if (isWithinDistanceLimit(targetEntity)) {
                    // 检查目标实体类型是否被允许锁定
                    if (isAllowedEntityType(targetEntity)) {
                        lockedEntity = targetEntity;
                        minecraft.player.displayClientMessage(
                                net.minecraft.network.chat.Component.literal(
                                        String.format(AimAssistConfig.LOCK_MESSAGE.get(),
                                                lockedEntity.getName().getString())), true);
                    } else {
                        minecraft.player.displayClientMessage(
                                net.minecraft.network.chat.Component.literal(
                                        "该实体类型不允许锁定"), true);
                    }
                } else {
                    minecraft.player.displayClientMessage(
                            net.minecraft.network.chat.Component.literal(
                                    "目标距离过远"), true);
                }
            } else {
                minecraft.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                AimAssistConfig.NO_ENTITY_MESSAGE.get()), true);
            }
        }
    }

    // 自定义视线检测方法（支持远距离）
    private static Entity getEntityFromCustomRayTrace() {
        if (minecraft.level == null || minecraft.player == null) return null;

        // 获取玩家眼睛位置和视线方向
        Vec3 playerEyePos = minecraft.player.getEyePosition();
        Vec3 lookVec = minecraft.player.getViewVector(1.0F);

        // 使用配置的最大距离
        double maxDistance = AimAssistConfig.MAX_LOCK_DISTANCE.get();
        Vec3 endPos = playerEyePos.add(lookVec.scale(maxDistance));

        // 首先检查原生视线检测结果
        HitResult hitResult = minecraft.hitResult;
        if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hitResult;
            Entity entity = entityHit.getEntity();
            // 确保是生物实体且不是玩家自己
            if (entity instanceof LivingEntity && entity != minecraft.player && entity.isAlive()) {
                return entity;
            }
        }

        // 如果原生检测没有找到合适的实体，进行自定义检测
        Entity closestEntity = null;
        double closestDistance = maxDistance;
        double minAngle = 0.1; // 最小角度阈值（约5.7度）

        // 获取范围内的所有生物实体
        List<Entity> entities = minecraft.level.getEntities(
                minecraft.player,
                minecraft.player.getBoundingBox().inflate(maxDistance),
                entity -> entity instanceof LivingEntity &&
                        entity != minecraft.player &&
                        entity.isAlive()
        );

        for (Entity entity : entities) {
            // 检查实体类型是否允许
            if (!isAllowedEntityType(entity)) continue;

            Vec3 entityPos = entity.position();
            Vec3 entityEyePos = new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());

            // 计算到实体的距离
            double distance = playerEyePos.distanceTo(entityPos);
            if (distance > maxDistance) continue;

            // 计算实体到视线的角度偏差
            Vec3 toEntity = entityEyePos.subtract(playerEyePos).normalize();
            double angle = Math.acos(Math.max(-1.0, Math.min(1.0, toEntity.dot(lookVec))));

            // 如果角度在阈值内且距离更近
            if (angle <= minAngle && distance < closestDistance) {
                closestDistance = distance;
                closestEntity = entity;
            }
        }

        return closestEntity;
    }

    public static void resetMiddleClick() {
        // 按键重置逻辑（如果需要）
    }

    // 平滑视角转向实体的方法
    private static void smoothLookAtEntity(Entity entity) {
        if (minecraft.player == null) return;

        // 检查配置是否已加载
        if (!isConfigLoaded()) return;

        // 使用更精确的位置计算（使用眼睛位置而不是身体中心）
        Vec3 playerEyePos = minecraft.player.getEyePosition();
        Vec3 entityEyePos = new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());

        double deltaX = entityEyePos.x - playerEyePos.x;
        double deltaY = entityEyePos.y - playerEyePos.y;
        double deltaZ = entityEyePos.z - playerEyePos.z;

        double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

        float targetYaw = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90F;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(deltaY, horizontalDistance));

        // 平滑过渡视角 - 使用配置的速度值
        float currentYaw = minecraft.player.getYRot();
        float currentPitch = minecraft.player.getXRot();

        float smoothedYaw = currentYaw + (targetYaw - currentYaw) *
                AimAssistConfig.SMOOTHING_SPEED.get().floatValue();
        float smoothedPitch = currentPitch + (targetPitch - currentPitch) *
                AimAssistConfig.SMOOTHING_SPEED.get().floatValue();

        minecraft.player.setYRot(smoothedYaw);
        minecraft.player.setXRot(smoothedPitch);
    }

    // 检查实体是否在允许的最大锁定距离内
    private static boolean isWithinDistanceLimit(Entity entity) {
        if (minecraft.player == null) return false;

        // 检查配置是否已加载
        if (!isConfigLoaded()) return true; // 如果配置未加载，不进行距离限制

        // 使用眼睛位置计算距离，更准确
        Vec3 playerEyePos = minecraft.player.getEyePosition();
        Vec3 entityPos = entity.position();
        double distance = playerEyePos.distanceTo(entityPos);

        // 添加一个小的缓冲区以避免精度问题
        double maxDistance = AimAssistConfig.MAX_LOCK_DISTANCE.get() + 1.0;
        return distance <= maxDistance;
    }

    // 检查实体类型是否在允许锁定的类型列表中
    private static boolean isAllowedEntityType(Entity entity) {
        // 检查配置是否已加载
        if (!isConfigLoaded()) return true; // 如果配置未加载，允许所有实体类型

        String filters = AimAssistConfig.ENTITY_TYPE_FILTERS.get();
        if (filters == null || filters.trim().isEmpty()) {
            return true; // 没有过滤器，允许所有实体类型
        }

        Set<String> allowedTypes = new HashSet<>(
                Arrays.asList(filters.toLowerCase().split(",")));

        EntityType<?> entityType = entity.getType();
        String entityTypeName = EntityType.getKey(entityType).toString().toLowerCase();

        return allowedTypes.contains(entityTypeName) ||
                allowedTypes.contains(entityType.getDescription().getString().toLowerCase());
    }

    // 检查配置是否已加载
    private static boolean isConfigLoaded() {
        try {
            // 尝试访问一个配置值来检查配置是否已加载
            AimAssistConfig.SMOOTHING_SPEED.get();
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public static void init() {
        // 初始化
    }
}

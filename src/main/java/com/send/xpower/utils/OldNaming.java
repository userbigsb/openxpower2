package com.send.xpower.utils;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;

public class OldNaming {
    // 修改1: ServerboundChatPacket -> ServerboundChatCommandPacket 或 ServerboundChatPacket
    // 在 1.20.1 中，聊天包拆分成了命令和普通聊天
    public static ServerboundChatPacket C01PacketChatMessage(String message) {
        return new ServerboundChatPacket(
                message,
                Instant.now(),
                0L,
                null,
                new LastSeenMessages.Update(0, new BitSet())
        );
    }

    public static ServerboundInteractPacket C02PacketUseEntity(Entity target) {
        return ServerboundInteractPacket.createAttackPacket(target, false);
    }

    public static StatusOnly C03PacketPlayer(boolean onGround) {
        return new StatusOnly(onGround);
    }

    public static Pos C04PacketPlayerPosition(double x, double y, double z, boolean onGround) {
        return new Pos(x, y, z, onGround);
    }

    public static Rot C05PacketPlayerLook(float yaw, float pitch, boolean onGround) {
        return new Rot(yaw, pitch, onGround);
    }

    public static PosRot C06PacketPlayerPosLook(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        return new PosRot(x, y, z, yaw, pitch, onGround);
    }

    public static ServerboundPlayerActionPacket C07PacketPlayerDigging(Action action, BlockPos pos, Direction direction) {
        return new ServerboundPlayerActionPacket(action, pos, direction);
    }

    public static ServerboundUseItemPacket C08PacketPlayerUseItem(InteractionHand hand) {
        return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND,0);
    }

    public static ServerboundUseItemOnPacket C08PacketPlayerUseItemOnBlock(InteractionHand hand, BlockHitResult blockHitResult) {
        return new ServerboundUseItemOnPacket(hand, blockHitResult,0);
    }

    public static ServerboundSetCarriedItemPacket C09PacketHeldItemChange(int slot) {
        return new ServerboundSetCarriedItemPacket(slot);
    }

    public static ServerboundSwingPacket C0APacketAnimation(InteractionHand hand) {
        return new ServerboundSwingPacket(hand);
    }

    public static ServerboundContainerClickPacket C0EPacketClickWindow(
            int containerId, int stateId, int slotNum, int buttonNum, ClickType clickType, ItemStack item, Int2ObjectMap<ItemStack> changedSlots
    ) {
        return new ServerboundContainerClickPacket(containerId, stateId, slotNum, buttonNum, clickType, item, changedSlots);
    }

    // 修改2: ServerboundPongPacket 在 1.20.1 中已经移除或改名
    // 现在使用 ServerboundKeepAlivePacket 或 ServerboundPongPacket (如果存在)
    // 注意: 在 1.20.1 中，pong 包的处理方式已经改变
    public static ServerboundPongPacket C0FPacketConfirmTransaction(int id) {
        return new ServerboundPongPacket(id);
    }

    public static ServerboundPlayerCommandPacket C0BPacketEntityAction(
            Player player, ServerboundPlayerCommandPacket.Action action
    ) {
        return new ServerboundPlayerCommandPacket(player, action);
    }

    public static ServerboundPlayerAbilitiesPacket C13PacketPlayerAbilities(Abilities abilities) {
        return new ServerboundPlayerAbilitiesPacket(abilities);
    }

    // 修改3: ClientboundPingPacket -> ClientboundKeepAlivePacket
    // 在 1.20.1 中，ping 包改名为 keep alive 包
    public static ClientboundKeepAlivePacket S32PacketConfirmTransaction(int id) {
        return new ClientboundKeepAlivePacket(id);
    }
}
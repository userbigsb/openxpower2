package com.send.xpower.modules;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.ClickBlockEvent;
import com.send.xpower.events.Render3DEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.RenderUtils;
import com.send.xpower.utils.player.rotation.RotationUtils;
import com.send.xpower.utils.player.rotation.Vector2f;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.List;
import java.util.*;
import java.util.Map.Entry;

public class BedBreaker extends Module {
    private static final Map<Block, DyeColor> bedColorMap = new HashMap<Block, DyeColor>() {
        {
            this.put(Blocks.WHITE_BED, DyeColor.WHITE);
            this.put(Blocks.ORANGE_BED, DyeColor.ORANGE);
            this.put(Blocks.MAGENTA_BED, DyeColor.MAGENTA);
            this.put(Blocks.LIGHT_BLUE_BED, DyeColor.LIGHT_BLUE);
            this.put(Blocks.YELLOW_BED, DyeColor.YELLOW);
            this.put(Blocks.LIME_BED, DyeColor.LIME);
            this.put(Blocks.PINK_BED, DyeColor.PINK);
            this.put(Blocks.GRAY_BED, DyeColor.GRAY);
            this.put(Blocks.LIGHT_GRAY_BED, DyeColor.LIGHT_GRAY);
            this.put(Blocks.CYAN_BED, DyeColor.CYAN);
            this.put(Blocks.PURPLE_BED, DyeColor.PURPLE);
            this.put(Blocks.BLUE_BED, DyeColor.BLUE);
            this.put(Blocks.BROWN_BED, DyeColor.BROWN);
            this.put(Blocks.GREEN_BED, DyeColor.GREEN);
            this.put(Blocks.RED_BED, DyeColor.RED);
            this.put(Blocks.BLACK_BED, DyeColor.BLACK);
        }
    };
    private final List<Block> bedBlocks = new ArrayList<>(
            Arrays.asList(
                    Blocks.WHITE_BED,
                    Blocks.ORANGE_BED,
                    Blocks.MAGENTA_BED,
                    Blocks.LIGHT_BLUE_BED,
                    Blocks.YELLOW_BED,
                    Blocks.LIME_BED,
                    Blocks.PINK_BED,
                    Blocks.GRAY_BED,
                    Blocks.LIGHT_GRAY_BED,
                    Blocks.CYAN_BED,
                    Blocks.PURPLE_BED,
                    Blocks.BLUE_BED,
                    Blocks.BROWN_BED,
                    Blocks.GREEN_BED,
                    Blocks.RED_BED,
                    Blocks.BLACK_BED
            )
    );
    public final ListValue throughWallsValue = new ListValue("ThroughWalls", new String[]{"None", "Raycast", "Around", "Heypixel"}, "Heypixel");
    private final FloatValue rangeValue = new FloatValue("Range", 5.0F, 1.0F, 6.0F);
    private final ListValue actionValue = new ListValue("Action", new String[]{"Destroy", "Use"}, "Destroy");
    private final BoolValue instantValue = new BoolValue("Instant", false);
    private final BoolValue swingValue = new BoolValue("Swing", true);
    public final BoolValue rotationsValue = new BoolValue("Rotations", true);
    private final BoolValue surroundingsValue = new BoolValue("Surroundings", true);
    private final BoolValue noHitValue = new BoolValue("NoHit", false);
    private final BoolValue NoBlinkValue = new BoolValue("NoBlinkValue", true);
    private final BoolValue Render = new BoolValue("Render", false);
    private final BoolValue AutoSaveTeams = new BoolValue("AutoSaveTeams", false);
    public BlockPos pos;
    public float destroyProgress;
    private DyeColor teamColor = null;
    private DyeColor lastTeamColor = null;
    private BlockPos oldPos;
    private int blockHitDelay;
    private int lastAutoPlayStart = -1;
    public Vector2f vecrotation;

    public BedBreaker() {
        super("BedBreaker", Category.World);
        this.addValue(this.throughWallsValue);
        this.addValue(this.rangeValue);
        this.addValue(this.actionValue);
        this.addValue(this.instantValue);
        this.addValue(this.swingValue);
        this.addValue(this.rotationsValue);
        this.addValue(this.surroundingsValue);
        this.addValue(this.noHitValue);
        this.addValue(this.NoBlinkValue);
        this.addValue(this.Render);
        this.addValue(this.AutoSaveTeams);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        LocalPlayer localplayer = mc.player;
        ClientLevel clientlevel = mc.level;
        MultiPlayerGameMode multiplayergamemode = mc.gameMode;
        if (localplayer != null && multiplayergamemode != null && clientlevel != null) {
            if (this.AutoSaveTeams.get()) {
                int i = AutoPlay.Start;
                if (i != this.lastAutoPlayStart) {
                    this.lastAutoPlayStart = i;
                    this.SaveTeams();
                }
            }

            if (this.noHitValue.get()) {
                Killaura killaura = XPowerClient.moduleManager.getModule(Killaura.class);
                if (killaura.getState() && killaura.AllTarget != null) {
                    return;
                }
            }

            if (!this.NoBlinkValue.get() || !XPowerClient.moduleManager.getModule(Blink.class).getState()) {
                if (this.pos == null
                        || !this.bedBlocks.contains(clientlevel.getBlockState(this.pos).getBlock())
                        || localplayer.position()
                        .distanceTo(new Vec3((double) this.pos.getX() + 0.5, (double) this.pos.getY() + 0.5, (double) this.pos.getZ() + 0.5))
                        > (double) this.rangeValue.get()) {
                    this.pos = this.findTargetBlock(localplayer, clientlevel);
                }

                if (this.throughWallsValue.get().equals("Heypixel")) {
                    BlockPos blockpos1 = this.findTargetBlock(localplayer, clientlevel);
                    if (blockpos1 != null) {
                        if (clientlevel.getBlockState(blockpos1.above()).isSolidRender(clientlevel, blockpos1.above())) {
                            this.pos = blockpos1.above();
                        } else {
                            this.pos = blockpos1;
                        }
                    }
                }

                if (this.pos == null) {
                    this.destroyProgress = 0.0F;
                } else {
                    BlockPos blockpos2 = this.pos;
                    vecrotation = RotationUtils.getRotations(blockpos2,1).toVec2f();
                    if (vecrotation != null) {
                        boolean flag = false;
                        if (this.surroundingsValue.get() && !this.throughWallsValue.get().equals("Heypixel")) {
                            Vec3 vec3 = localplayer.getEyePosition(1.0F);
                            BlockHitResult blockhitresult = clientlevel.clip(
                                    new ClipContext(
                                            vec3,
                                            new Vec3((double) blockpos2.getX() + 0.5, (double) blockpos2.getY() + 0.5, (double) blockpos2.getZ() + 0.5),
                                            ClipContext.Block.COLLIDER,
                                            Fluid.NONE,
                                            localplayer
                                    )
                            );
                            BlockPos blockpos = blockhitresult.getBlockPos();
                            if (!clientlevel.isEmptyBlock(blockpos)) {
                                if (!blockpos2.equals(blockpos)) {
                                    flag = true;
                                }

                                this.pos = blockpos;
                                blockpos2 = this.pos;
                                vecrotation = RotationUtils.getRotations(blockpos2,1).toVec2f();
                                if (vecrotation == null) {
                                    return;
                                }
                            }
                        }

                        if (this.oldPos != null && !this.oldPos.equals(blockpos2)) {
                            this.destroyProgress = 0.0F;
                        }

                        this.oldPos = blockpos2;
                        if (this.blockHitDelay > 0) {
                            this.blockHitDelay--;
                        } else {

                            if (!this.actionValue.get().equalsIgnoreCase("destroy") && !flag) {
                                if (this.actionValue.get().equalsIgnoreCase("use")
                                        && multiplayergamemode.useItemOn(
                                        localplayer,
                                        InteractionHand.MAIN_HAND,
                                        new BlockHitResult(
                                                new Vec3((double) blockpos2.getX(), (double) blockpos2.getY(), (double) blockpos2.getZ()),
                                                Direction.DOWN,
                                                this.pos,
                                                false
                                        )
                                )
                                        == InteractionResult.SUCCESS) {
                                    if (this.swingValue.get()) {
                                        localplayer.swing(InteractionHand.MAIN_HAND);
                                    }

                                    this.blockHitDelay = 4;
                                    this.destroyProgress = 0.0F;
                                    this.pos = null;
                                }
                            } else {
                                XPowerClient.eventManager.callEvent(new ClickBlockEvent(blockpos2));
                                if (this.instantValue.get()) {
                                    localplayer.connection.send(OldNaming.C07PacketPlayerDigging(Action.START_DESTROY_BLOCK, blockpos2, Direction.DOWN));
                                    if (this.swingValue.get()) {
                                        localplayer.swing(InteractionHand.MAIN_HAND);
                                    }

                                    localplayer.connection.send(OldNaming.C07PacketPlayerDigging(Action.STOP_DESTROY_BLOCK, blockpos2, Direction.DOWN));
                                    this.destroyProgress = 0.0F;
                                    return;
                                }

                                BlockState blockstate = clientlevel.getBlockState(blockpos2);
                                if (this.destroyProgress == 0.0F) {
                                    localplayer.connection.send(OldNaming.C07PacketPlayerDigging(Action.START_DESTROY_BLOCK, blockpos2, Direction.DOWN));
                                    if (localplayer.getAbilities().instabuild || blockstate.getDestroyProgress(localplayer, localplayer.level(), blockpos2) >= 1.0F) {
                                        if (this.swingValue.get()) {
                                            localplayer.swing(InteractionHand.MAIN_HAND);
                                        }

                                        multiplayergamemode.destroyBlock(blockpos2);
                                        this.destroyProgress = 0.0F;
                                        this.pos = null;
                                        return;
                                    }
                                }

                                if (this.swingValue.get()) {
                                    localplayer.swing(InteractionHand.MAIN_HAND);
                                }

                                this.destroyProgress = this.destroyProgress + blockstate.getDestroyProgress(localplayer, localplayer.level(), blockpos2);
                                clientlevel.destroyBlockProgress(localplayer.getId(), blockpos2, (int) (this.destroyProgress * 10.0F) - 1);
                                if (this.destroyProgress >= 1.0F) {
                                    if (this.swingValue.get()) {
                                        localplayer.swing(InteractionHand.MAIN_HAND);
                                    }

                                    localplayer.connection.send(OldNaming.C07PacketPlayerDigging(Action.STOP_DESTROY_BLOCK, blockpos2, Direction.DOWN));
                                    multiplayergamemode.destroyBlock(blockpos2);
                                    this.blockHitDelay = 4;
                                    this.destroyProgress = 0.0F;
                                    this.pos = null;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @EventTarget
    private void onRender3D(Render3DEvent event) {
        if (this.Render.get()) {
            RenderUtils.drawBlockBox(event.getPoseStack(), this.pos, Color.RED, true);
        }
    }

    private BlockPos findTargetBlock(LocalPlayer player, ClientLevel world) {
        int i = Mth.ceil(this.rangeValue.get()) + 1;
        double d0 = Double.MAX_VALUE;
        BlockPos blockpos = null;

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                for (int l = -i; l <= i; l++) {
                    BlockPos blockpos1 = new BlockPos((int)player.getX() +  j, (int) (player.getY() + k), (int) (player.getZ() +  l));
                    Block block = world.getBlockState(blockpos1).getBlock();
                    if (this.bedBlocks.contains(block)) {
                        double d1 = player.position()
                                .distanceTo(new Vec3((double) blockpos1.getX() + 0.5, (double) blockpos1.getY() + 0.5, (double) blockpos1.getZ() + 0.5));
                        if (!(d1 > (double) this.rangeValue.get()) && !(d0 < d1) && (this.isHitable(blockpos1, player, world) || this.surroundingsValue.get())) {
                            d0 = d1;
                            blockpos = blockpos1;
                        }
                    }
                }
            }
        }

        return blockpos;
    }

    private boolean isHitable(BlockPos blockPos, LocalPlayer player, ClientLevel world) {
        String s = this.throughWallsValue.get().toLowerCase();
        switch (s) {
            case "raycast":
                Vec3 vec3 = player.getEyePosition(1.0F);
                BlockHitResult blockhitresult = world.clip(
                        new ClipContext(
                                vec3,
                                new Vec3((double) blockPos.getX() + 0.5, (double) blockPos.getY() + 0.5, (double) blockPos.getZ() + 0.5),
                                ClipContext.Block.COLLIDER,
                                Fluid.NONE,
                                player
                        )
                );
                return blockhitresult.getType() == Type.BLOCK && blockhitresult.getBlockPos().equals(blockPos);
            case "around":
                return !world.getBlockState(blockPos.below()).isSolidRender(world, blockPos.below())
                        || !world.getBlockState(blockPos.above()).isSolidRender(world, blockPos.above())
                        || !world.getBlockState(blockPos.north()).isSolidRender(world, blockPos.north())
                        || !world.getBlockState(blockPos.east()).isSolidRender(world, blockPos.east())
                        || !world.getBlockState(blockPos.south()).isSolidRender(world, blockPos.south())
                        || !world.getBlockState(blockPos.west()).isSolidRender(world, blockPos.west());
            default:
                return true;
        }
    }

    private DyeColor getArmorColor(ItemStack itemStack) {
        if (itemStack.getItem() instanceof DyeableLeatherItem) {
            int i = ((DyeableLeatherItem) itemStack.getItem()).getColor(itemStack);

            for (DyeColor dyecolor : DyeColor.values()) {
                float[] afloat = dyecolor.getTextureDiffuseColors();
                int j = (int) (afloat[0] * 255.0F) << 16 | (int) (afloat[1] * 255.0F) << 8 | (int) (afloat[2] * 255.0F);
                if (j == i) {
                    return dyecolor;
                }
            }
        }

        return null;
    }

    @Override
    public void onEnabled() {
        if (this.AutoSaveTeams.get()) {
            this.SaveTeams();
        }
    }

    private void SaveTeams() {
        LocalPlayer localplayer = mc.player;
        if (localplayer != null) {
            DyeColor dyecolor = this.getArmorColor(localplayer.getInventory().getArmor(3));
            DyeColor dyecolor1 = this.getArmorColor(localplayer.getInventory().getArmor(2));
            if (dyecolor == null && dyecolor1 == null) {
                Chat.print("[BedBreaker] 未能找到您所在队伍，无法自动加白");
            } else {
                if (this.lastTeamColor != null) {
                    this.bedBlocks.addAll(bedColorMap.entrySet().stream().filter(entry -> entry.getValue() == this.lastTeamColor).map(Entry::getKey).toList());
                    Chat.print("[BedBreaker] 已将 " + this.lastTeamColor.getName() + " 队伍的床移除白名单");
                }

                this.teamColor = dyecolor != null ? dyecolor : dyecolor1;
                this.bedBlocks.removeIf(bed -> bedColorMap.get(bed) == this.teamColor);
                Chat.print(
                        "[BedBreaker] 检测到当前队伍为 "
                                + this.teamColor.getName()
                                + "，已自动加白对应的床"
                );
                this.lastTeamColor = this.teamColor;
            }
        }
    }
}

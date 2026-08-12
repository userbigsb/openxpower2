package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.AttackEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

public class AttackEffects extends Module {
    private final ListValue particle = new ListValue(
            "Particle",
            new String[]{
                    "None",
                    "Blood",
                    "Fire",
                    "Heart",
                    "Water",
                    "Smoke",
                    "Magic",
                    "Crits",
                    "Ash",
                    "Soul",
                    "Campfire",
                    "Flame",
                    "Witch",
                    "DragonBreath",
                    "EndRod",
                    "Snowball",
                    "Slime",
                    "Explosion"
            },
            "Fire"
    );
    private final IntValue amount = new IntValue("ParticleAmount", 1, 1, 20);
    private final ListValue sound = new ListValue(
            "Sound",
            new String[]{
                    "None", "Hit", "Orb", "Totem", "Explosion", "Anvil", "Firework", "Blaze", "Sword", "Critical", "Shield", "Crossbow", "Trident", "Smash", "Thunder"
            },
            "Hit"
    );
    private final FloatValue volume = new FloatValue("SoundVolume", 1.0F, 0.0F, 1.0F);

    public AttackEffects() {
        super("AttackEffects", Category.Render);
        this.addValue(this.particle);
        this.addValue(this.volume);
        this.addValue(this.amount);
        this.addValue(this.sound);
    }

    @EventTarget
    private void onAttack(AttackEvent event) {
        if (mc.player != null && mc.level != null) {
            if (event.getTarget() instanceof LivingEntity livingentity) {
                for (int i = 0; i < this.amount.get(); i++) {
                    BlockPos blockpos = livingentity.blockPosition();
                    String s = this.particle.get().toLowerCase();
                    switch (s) {
                        case "blood":
                            mc.level
                                    .addParticle(
                                            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                                            (double) blockpos.getX() + 0.5,
                                            (double) blockpos.getY() + 1.0,
                                            (double) blockpos.getZ() + 0.5,
                                            0.0,
                                            0.0,
                                            0.0
                                    );
                            break;
                        case "fire":
                            mc.level.addParticle(ParticleTypes.LAVA, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "heart":
                            mc.level.addParticle(ParticleTypes.HEART, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "water":
                            mc.level.addParticle(ParticleTypes.FALLING_WATER, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "smoke":
                            mc.level.addParticle(ParticleTypes.SMOKE, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "magic":
                            mc.level.addParticle(ParticleTypes.ENCHANTED_HIT, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "crits":
                            mc.level.addParticle(ParticleTypes.CRIT, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "ash":
                            mc.level.addParticle(ParticleTypes.ASH, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "soul":
                            mc.level.addParticle(ParticleTypes.SOUL, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "campfire":
                            mc.level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "flame":
                            mc.level.addParticle(ParticleTypes.FLAME, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "witch":
                            mc.level.addParticle(ParticleTypes.WITCH, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "dragonbreath":
                            mc.level.addParticle(ParticleTypes.DRAGON_BREATH, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "endrod":
                            mc.level.addParticle(ParticleTypes.END_ROD, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "snowball":
                            mc.level.addParticle(ParticleTypes.ITEM_SNOWBALL, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "slime":
                            mc.level.addParticle(ParticleTypes.ITEM_SLIME, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                            break;
                        case "explosion":
                            mc.level.addParticle(ParticleTypes.EXPLOSION, livingentity.getX(), livingentity.getY(), livingentity.getZ(), 0.0, 0.0, 0.0);
                    }
                }

                SoundManager soundmanager = mc.getSoundManager();

                // 修改: SimpleSoundInstance 的构造方法变了
                String soundType = this.sound.get();
                SimpleSoundInstance simplesoundinstance;
                switch (soundType) {
                    case "Hit":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.ARROW_HIT, this.volume.get());
                        break;
                    case "Orb":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, this.volume.get());
                        break;
                    case "Totem":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.TOTEM_USE, this.volume.get());
                        break;
                    case "Explosion":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.GENERIC_EXPLODE, this.volume.get());
                        break;
                    case "Anvil":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.ANVIL_LAND, this.volume.get());
                        break;
                    case "Firework":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_BLAST, this.volume.get());
                        break;
                    case "Blaze":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.BLAZE_SHOOT, this.volume.get());
                        break;
                    case "Sword":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.PLAYER_ATTACK_SWEEP, this.volume.get());
                        break;
                    case "Critical":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.PLAYER_ATTACK_CRIT, this.volume.get());
                        break;
                    case "Shield":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.SHIELD_BLOCK, this.volume.get());
                        break;
                    case "Crossbow":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.CROSSBOW_SHOOT, this.volume.get());
                        break;
                    case "Trident":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.TRIDENT_THROW, this.volume.get());
                        break;
                    case "Smash":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.STONE_BREAK, this.volume.get());
                        break;
                    case "Thunder":
                        simplesoundinstance = SimpleSoundInstance.forUI(SoundEvents.LIGHTNING_BOLT_IMPACT, this.volume.get());
                        break;
                    default:
                        simplesoundinstance = null;
                        break;
                }

                if (simplesoundinstance != null) {
                    soundmanager.play(simplesoundinstance);
                }
            }
        }
    }
}
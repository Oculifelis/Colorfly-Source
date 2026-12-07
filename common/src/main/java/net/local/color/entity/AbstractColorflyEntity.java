package net.local.color.entity;

import java.util.Set;
import net.local.color.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Shared colorfly behaviour, ported from the original 1.19.3 class with the same values. */
public abstract class AbstractColorflyEntity extends TamableAnimal {
    private static final TargetingConditions CLOSE_PLAYER_PREDICATE = TargetingConditions.forNonCombat().range(1);
    private static final TargetingConditions CLOSE_ENTITY_PREDICATE = TargetingConditions.forNonCombat().range(1);
    private static final EntityDataAccessor<Boolean> FROM_BOTTLE = SynchedEntityData.defineId(AbstractColorflyEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SCARED = SynchedEntityData.defineId(AbstractColorflyEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final Set<Item> CAPTURE = Set.of(Items.GLASS_BOTTLE);

    /** Blink signals in index order; the entity event for index i is EVENT_BASE - i. */
    public static final String[] SIGNALS = {"idle", "sos", "human", "dark", "wet", "storm", "fairy", "bat", "camel", "cat",
            "fowl", "cow", "fox", "frog", "steed", "mule", "bird", "pig", "hare", "sheep", "frosty", "crush", "squid", "bee",
            "goat", "fe", "llama", "po", "bear", "wolf", "glow"};
    private static final int[] DELAYS = {0, 440, 680, 580, 280, 680, 780, 360, 700, 340, 740, 560, 580, 700, 460, 520,
            580, 460, 480, 620, 980, 820, 760, 280, 540, 220, 740, 380, 500, 740, 720};
    private static final byte EVENT_BASE = -64;
    private static final int SOS = 1, DARK = 3, WET = 4, STORM = 5, GLOW = 30, IDLE = 0;
    /** Signals picked from the nearest mob's type, through entity type tags color:blink/NAME. */
    private static final int[] TAGGED = {6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30};
    @SuppressWarnings("unchecked")
    private static final TagKey<EntityType<?>>[] TAGS = new TagKey[TAGGED.length];
    static {
        for (int i = 0; i < TAGGED.length; i++) TAGS[i] = ModTags.blink(SIGNALS[TAGGED[i]]);
    }

    protected int ticksAnimDelay;
    protected int ticksSinceScared;

    /** Client side: the blink playing now and the tick it started on. */
    public int clientAnim = -1;
    public int clientAnimStart;

    protected AbstractColorflyEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.FLYING_SPEED, 0.25)
                .add(Attributes.MOVEMENT_SPEED, 0.1);
    }

    // Saved and synced data
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SCARED, false);
        builder.define(FROM_BOTTLE, false);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(SCARED, input.getBooleanOr("Scared", false));
        this.setFromBottle(input.getBooleanOr("FromBottle", false));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Scared", this.entityData.get(SCARED));
        output.putBoolean("FromBottle", this.isFromBottle());
    }

    // Blinks
    public void blinkController() {
        int signal = this.setBlink();
        this.level().broadcastEntityEvent(this, (byte) (EVENT_BASE - signal));
        this.ticksAnimDelay = DELAYS[signal];
    }

    @Override
    public void handleEntityEvent(byte id) {
        int signal = EVENT_BASE - id;
        if (signal >= 0 && signal < SIGNALS.length) {
            this.clientAnim = signal;
            this.clientAnimStart = this.tickCount;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public void setFromBottle(boolean fromBottle) {
        this.entityData.set(FROM_BOTTLE, fromBottle);
    }

    public boolean isFromBottle() {
        return this.entityData.get(FROM_BOTTLE);
    }

    public boolean isScared() {
        if (this.level() instanceof ServerLevel sl && sl.getNearestPlayer(CLOSE_PLAYER_PREDICATE, this) != null) {
            this.entityData.set(SCARED, true);
            return true;
        }
        this.entityData.set(SCARED, false);
        return false;
    }

    protected boolean inCobweb() {
        return this.level().getBlockState(this.blockPosition()).getBlock() instanceof WebBlock;
    }

    /** Picks the signal: SOS near a trapped fly, the nearest mob's signal, weather at night, or the glow. */
    public int setBlink() {
        long time = this.level().getOverworldClockTime() % 24000;
        int morse = GLOW;
        if (!(this.level() instanceof ServerLevel sl)) return morse;
        if (sl.getNearestEntity(PathfinderMob.class, CLOSE_ENTITY_PREDICATE, this, this.getX(), this.getY(), this.getZ(),
                this.getBoundingBox().inflate(10)) != null) {
            if (sl.getNearestPlayer(CLOSE_PLAYER_PREDICATE, this) != null || this.inCobweb()) {
                morse = SOS;
            } else {
                PathfinderMob near = sl.getNearestEntity(PathfinderMob.class, CLOSE_ENTITY_PREDICATE, this,
                        this.getX(), this.getY(), this.getZ(), this.getBoundingBox().inflate(20));
                morse = IDLE;
                if (near != null) {
                    for (int i = 0; i < TAGS.length; i++) {
                        if (near.getType().builtInRegistryHolder().is(TAGS[i])) {
                            morse = TAGGED[i];
                            break;
                        }
                    }
                }
            }
        } else if (time <= 1000 || time >= 13000) {
            if (this.level().isRaining()) {
                morse = this.level().isThundering() ? STORM : WET;
            } else {
                morse = DARK;
            }
        }
        return morse;
    }

    public boolean canBlink() {
        long time = this.level().getOverworldClockTime() % 24000;
        int light = this.level().getMaxLocalRawBrightness(this.blockPosition());
        if (!this.isScared() && this.ticksSinceScared >= 100) {
            return (time <= 1000 || time >= 13000) || this.level().isRaining() || this.level().isThundering() || light < 10 || this.inCobweb();
        }
        return false;
    }

    // Tick
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.blinkTick(19);
    }

    protected void blinkTick(int chance) {
        if (this.isScared()) {
            this.ticksSinceScared = 0;
        } else {
            ++this.ticksSinceScared;
        }
        if (this.ticksAnimDelay <= 0) {
            if (this.canBlink() && this.random.nextInt(chance) == 0) {
                this.blinkController();
            }
        } else {
            this.ticksAnimDelay--;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.inCobweb()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0, 0, 0));
        }
    }

    // Goals
    class AvoidDaylightGoal extends FleeSunGoal {
        private int timer = reducedTickDelay(100);

        AvoidDaylightGoal(double speed) {
            super(AbstractColorflyEntity.this, speed);
        }

        @Override
        public boolean canUse() {
            if (AbstractColorflyEntity.this.navigation.isDone()) {
                return false;
            }
            Level level = AbstractColorflyEntity.this.level();
            if (level.isThundering() && level.canSeeSky(this.mob.blockPosition())) {
                return this.setWantedPos();
            } else if (this.timer > 0) {
                --this.timer;
                return false;
            } else {
                this.timer = 100;
                BlockPos pos = this.mob.blockPosition();
                return level.isBrightOutside() && level.canSeeSky(pos) && !((ServerLevel) level).isVillage(pos) && this.setWantedPos();
            }
        }
    }

    static class ColorflyLookControl extends LookControl {
        ColorflyLookControl(Mob mob) {
            super(mob);
        }

        @Override
        protected boolean resetXRotOnTick() {
            return true;
        }
    }

    static class ColorflyOntoOrganicGoal extends WaterAvoidingRandomFlyingGoal {
        ColorflyOntoOrganicGoal(PathfinderMob mob, double speed) {
            super(mob, speed);
        }

        @Override
        protected @Nullable Vec3 getPosition() {
            Vec3 target = null;
            if (this.mob.isInWater()) {
                target = LandRandomPos.getPos(this.mob, 10, 10);
            }
            if (this.mob.getRandom().nextFloat() >= this.probability) {
                target = this.locatePlantBlock();
            }
            return target == null ? super.getPosition() : target;
        }

        private @Nullable Vec3 locatePlantBlock() {
            BlockPos origin = this.mob.blockPosition();
            BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos below = new BlockPos.MutableBlockPos();
            Level level = this.mob.level();
            for (BlockPos pos : BlockPos.betweenClosed(
                    Mth.floor(this.mob.getX() - 3.0), Mth.floor(this.mob.getY() - 3.0), Mth.floor(this.mob.getZ() - 3.0),
                    Mth.floor(this.mob.getX() + 3.0), Mth.floor(this.mob.getY() + 3.0), Mth.floor(this.mob.getZ() + 3.0))) {
                if (origin.equals(pos)) continue;
                BlockState state = level.getBlockState(below.setWithOffset(pos, Direction.DOWN));
                boolean organic = state.getBlock() instanceof LeavesBlock || state.getBlock() instanceof VegetationBlock;
                if (organic && level.isEmptyBlock(pos) && level.isEmptyBlock(above.setWithOffset(pos, Direction.UP))) {
                    double dx = pos.getX() - this.mob.getX();
                    double dy = pos.getY() - this.mob.getY();
                    double dz = pos.getZ() - this.mob.getZ();
                    // The original stops at the first match and only uses it when it is 2+ blocks away.
                    return Math.sqrt(dx * dx + dy * dy + dz * dz) >= 2 ? Vec3.atBottomCenterOf(pos) : null;
                }
            }
            return null;
        }
    }

    // Capture with a glass bottle
    protected boolean capture(net.minecraft.world.entity.player.Player player, ItemStack held, Item bottle) {
        if (!this.level().isClientSide() && CAPTURE.contains(held.getItem())) {
            held.shrink(1);
            this.discard();
            if (!player.getInventory().add(new ItemStack(bottle))) {
                player.drop(new ItemStack(bottle), false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
            return true;
        }
        return false;
    }

    // Damage
    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    // Entity settings
    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel level) {
        return 0;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    // Collision
    @Override
    protected void doPush(Entity entity) {
        if (entity instanceof AbstractColorflyEntity) {
            super.doPush(entity);
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {}

    // Sounds
    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected float getSoundVolume() {
        return 0.0F;
    }

    // Spawning
    public static boolean isDark(ServerLevelAccessor level) {
        long time = level.getLevel().getDefaultClockTime() % 24000;
        return time <= 1000 || time >= 13000;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.isFromBottle();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.hasCustomName() && !this.isFromBottle();
    }

    public static <T extends Mob> boolean canSpawn(EntityType<T> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (!isDark(level)) {
            return false;
        }
        return reason == EntitySpawnReason.SPAWNER || level.getBlockState(pos.below()).is(ModTags.COLORFLY_SPAWNABLE_ON);
    }
}

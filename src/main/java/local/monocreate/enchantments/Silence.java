package local.monocreate.enchantments;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@Mod(Silence.MOD_ID)
public final class Silence {
    public static final String MOD_ID = "monocreate_enchantments";
    public static final ResourceKey<Enchantment> KEY = ResourceKey.create(Registries.ENCHANTMENT, id("silence"));
    private static final TagKey<Item> MELEE = TagKey.create(Registries.ITEM, id("silence_melee"));
    private static final TagKey<Item> RANGED = TagKey.create(Registries.ITEM, id("silence_ranged"));
    private static final String SILENT_SHOT = MOD_ID + ":silent_shot";

    public Silence() {
        NeoForge.EVENT_BUS.addListener(this::onGameEvent);
        NeoForge.EVENT_BUS.addListener(this::onProjectileJoin);
        NeoForge.EVENT_BUS.addListener(this::onEntitySound);
        NeoForge.EVENT_BUS.addListener(this::onPositionSound);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean enchanted(ItemStack stack) {
        // Read the stored component directly: works on client and server, without recursive hooks.
        for (var entry : stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
            if (entry.getKey().is(KEY) && entry.getIntValue() > 0) return true;
        }
        return false;
    }

    private static boolean ranged(ItemStack stack) {
        // Explicit defense even against command-added enchantments or broad external tags.
        return !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("create:potato_cannon")
                && stack.is(RANGED) && enchanted(stack);
    }

    public static boolean melee(ItemStack stack) {
        return stack.is(MELEE) && enchanted(stack);
    }

    private static ItemStack usedWeapon(LivingEntity entity) {
        return entity.isUsingItem() ? entity.getUseItem() : entity.getItemInHand(entity.getUsedItemHand());
    }

    private static boolean fullLeather(LivingEntity entity) {
        return armor(entity, EquipmentSlot.HEAD, Items.LEATHER_HELMET)
                && armor(entity, EquipmentSlot.CHEST, Items.LEATHER_CHESTPLATE)
                && armor(entity, EquipmentSlot.LEGS, Items.LEATHER_LEGGINGS)
                && armor(entity, EquipmentSlot.FEET, Items.LEATHER_BOOTS);
    }

    private static boolean armor(LivingEntity entity, EquipmentSlot slot, Item item) {
        ItemStack stack = entity.getItemBySlot(slot);
        return stack.is(item) && enchanted(stack);
    }

    private void onProjectileJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getEntity() instanceof Projectile projectile)) return;
        ItemStack weapon = projectile instanceof AbstractArrow arrow ? arrow.getWeaponItem() : null;
        if (weapon == null && projectile.getOwner() instanceof LivingEntity owner) weapon = usedWeapon(owner);
        // Snapshot at launch so changing hands/items cannot silence a noisy projectile later.
        projectile.getPersistentData().putBoolean(SILENT_SHOT, weapon != null && ranged(weapon));
    }

    private void onGameEvent(VanillaGameEvent event) {
        Holder<GameEvent> type = event.getVanillaEvent();
        Entity cause = event.getCause();
        if ((type.equals(GameEvent.STEP) || type.equals(GameEvent.HIT_GROUND)
                || type.equals(GameEvent.SWIM) || type.equals(GameEvent.SPLASH))
                && cause instanceof LivingEntity living && fullLeather(living)) {
            event.setCanceled(true);
        } else if (type.equals(GameEvent.PROJECTILE_SHOOT)) {
            // Vanilla emits this at the projectile, but identifies its OWNER as the cause.
            Vec3 pos = event.getEventPosition();
            for (Projectile projectile : event.getLevel().getEntitiesOfClass(Projectile.class,
                    new AABB(pos, pos).inflate(0.01))) {
                if (projectile.getOwner() == cause && projectile.position().distanceToSqr(pos) < 0.000001
                        && projectile.getPersistentData().getBoolean(SILENT_SHOT)) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
        // Deliberately leave projectile impacts, damage, deaths, blocks and containers alone.
    }

    private void onEntitySound(PlayLevelSoundEvent.AtEntity event) {
        if (event.getEntity() instanceof LivingEntity living && quietSound(event, living)) event.setCanceled(true);
    }

    private void onPositionSound(PlayLevelSoundEvent.AtPosition event) {
        if (event.getSound() == null) return;
        // Position sounds carry no source entity. Match exact coordinates, never a broad silence aura.
        Vec3 pos = event.getPosition();
        String sound = event.getSound().value().getLocation().toString();
        if (SilencePolicy.soundKind(sound) == SilencePolicy.SoundKind.OTHER) return;
        boolean blockCentered = sound.equals("minecraft:block.amethyst_block.resonate");
        for (LivingEntity living : event.getLevel().getEntitiesOfClass(LivingEntity.class,
                new AABB(pos, pos).inflate(blockCentered ? 1.0 : 0.01))) {
            boolean matches = living.position().distanceToSqr(pos) < 0.000001;
            if (blockCentered) matches = Vec3.atCenterOf(living.blockPosition()).distanceToSqr(pos) < 0.000001;
            if (matches && quietSound(event, living)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    private static boolean quietSound(PlayLevelSoundEvent event, LivingEntity living) {
        if (event.getSound() == null) return false;
        String sound = event.getSound().value().getLocation().toString();
        return switch (SilencePolicy.soundKind(sound)) {
            case MELEE -> melee(living.getMainHandItem());
            case RANGED -> ranged(usedWeapon(living));
            case STARLIGHT -> {
                ItemStack weapon = usedWeapon(living);
                yield BuiltInRegistries.ITEM.getKey(weapon.getItem()).toString().equals("tide:starlight_bow") && ranged(weapon);
            }
            case MOVEMENT -> fullLeather(living);
            case OTHER -> false;
        };
    }
}

import local.monocreate.enchantments.SilencePolicy;
import local.monocreate.enchantments.SilencePolicy.SoundKind;

public final class SilencePolicyTest {
    private static void check(String sound, SoundKind expected) {
        if (SilencePolicy.soundKind(sound) != expected) throw new AssertionError(sound);
    }

    public static void main(String[] args) {
        check("minecraft:entity.player.attack.sweep", SoundKind.MELEE);
        check("create:cardboard_bonk", SoundKind.MELEE);
        check("minecraft:entity.arrow.shoot", SoundKind.RANGED);
        check("supplementaries:item.slingshot.release", SoundKind.RANGED);
        check("supplementaries:item.slingshot.charge_0", SoundKind.RANGED);
        check("minecraft:block.amethyst_block.resonate", SoundKind.STARLIGHT);
        check("minecraft:block.stone.step", SoundKind.MOVEMENT);
        check("minecraft:entity.player.swim", SoundKind.MOVEMENT);
        check("minecraft:entity.player.splash.high_speed", SoundKind.MOVEMENT);
        check("minecraft:entity.player.big_fall", SoundKind.MOVEMENT);
        for (String sound : new String[] {"minecraft:entity.arrow.hit", "minecraft:entity.player.hurt",
                "minecraft:entity.warden.hurt", "minecraft:entity.warden.sniff", "minecraft:entity.zombie.death",
                "minecraft:block.chest.open", "create:potato_hit", "minecraft:block.stone.break"}) {
            check(sound, SoundKind.OTHER);
        }
        System.out.println("PASS: sound policy (18 cases)");
    }
}

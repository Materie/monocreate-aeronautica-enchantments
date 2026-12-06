package local.monocreate.enchantments;

/** Sound classification without game dependencies, so balance boundaries can be unit tested. */
public final class SilencePolicy {
    public enum SoundKind { MELEE, RANGED, STARLIGHT, MOVEMENT, OTHER }

    private SilencePolicy() {}

    public static SoundKind soundKind(String sound) {
        if (sound.startsWith("minecraft:entity.player.attack.") || sound.equals("create:cardboard_bonk")) {
            return SoundKind.MELEE;
        }
        if (sound.equals("minecraft:entity.arrow.shoot") || sound.startsWith("supplementaries:item.slingshot.")) {
            return SoundKind.RANGED;
        }
        if (sound.equals("minecraft:block.amethyst_block.resonate")) return SoundKind.STARLIGHT;
        if (sound.endsWith(".step") || sound.contains(".swim") || sound.contains(".splash")
                || sound.equals("minecraft:entity.player.small_fall") || sound.equals("minecraft:entity.player.big_fall")) {
            return SoundKind.MOVEMENT;
        }
        return SoundKind.OTHER;
    }
}

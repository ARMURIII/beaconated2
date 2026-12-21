package com.thatoneaiguy.beaconated.init;

import com.thatoneaiguy.beaconated.Beaconated;
import com.thatoneaiguy.beaconated.statuseffect.SolidifiedHeartStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public class BeaconatedEffects {

    public static final RegistryEntry<StatusEffect> SOLIDIFIED_HEART = registerStatusEffect("solidified_heart",
            new SolidifiedHeartStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFF891C));

    public static <T extends StatusEffect> RegistryEntry.Reference<T> registerStatusEffect(String name, T effect) {
        return Registry.registerReference(Registries.STATUS_EFFECT, Beaconated.id(name), effect);
    }

    public static void register() {
    }
}

package com.thatoneaiguy.beaconated.init;

import com.thatoneaiguy.beaconated.Beaconated;
import com.thatoneaiguy.beaconated.items.VibraniumScythe;
import com.thatoneaiguy.beaconated.items.VibraniumPendant;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.component.type.WeaponComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.SmithingTemplateItem;
import net.minecraft.item.equipment.trim.ArmorTrimMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.List;
import java.util.function.Function;

public class BeaconatedItems {
    public static final RegistryKey<ArmorTrimMaterial> VIBRANIUM_TRIM_MATERIAL = RegistryKey.of(RegistryKeys.TRIM_MATERIAL,Beaconated.id("vibranium"));

    public static final Item VIBRANIUM_INGOT = registerItem("vibranium_ingot",
            new Item.Settings().trimMaterial(VIBRANIUM_TRIM_MATERIAL).rarity(Rarity.UNCOMMON).fireproof()
    );

    public static final Item VIBRANIUM_UPGRADE_SMITHING_TEMPLATE = registerItem("vibranium_upgrade_smithing_template", BeaconatedItems::createVibraniumUpgrade,
            new Item.Settings().rarity(Rarity.UNCOMMON).fireproof()
    );

    public static SmithingTemplateItem createVibraniumUpgrade(Item.Settings settings) {
        return new SmithingTemplateItem(
                Text.translatable(Beaconated.id("smithing_template.vibranium_upgrade.applies_to").toTranslationKey("item")).formatted(Formatting.BLUE),
                Text.translatable(Beaconated.id("smithing_template.vibranium_upgrade.ingredients").toTranslationKey("item")).formatted(Formatting.BLUE),
                Text.translatable(Beaconated.id("smithing_template.vibranium_upgrade.base_slot_description").toTranslationKey("item")),
                Text.translatable(Beaconated.id("smithing_template.vibranium_upgrade.additions_slot_description").toTranslationKey("item")),
                List.of(Identifier.ofVanilla("container/slot/hoe")),
                List.of(Identifier.ofVanilla("container/slot/ingot")),
                settings
        );
    }

    public static final VibraniumScythe VIBRANIUM_SCYTHE = registerItem("vibranium_scythe", VibraniumScythe::new, new Item.Settings()
            .attributeModifiers(AttributeModifiersComponent.builder()
                    .add(EntityAttributes.ATTACK_DAMAGE,
                            new EntityAttributeModifier(Beaconated.id("base_attack_damage"),8,
                                    EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND,
                            VibraniumScythe.Pendant.INSTANCE
                    )
                    .add(EntityAttributes.ATTACK_SPEED,
                            new EntityAttributeModifier(Beaconated.id("base_attack_speed"),-3,
                                    EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND,
                            VibraniumScythe.Pendant.INSTANCE
                    )
                    .add(EntityAttributes.ENTITY_INTERACTION_RANGE,
                            new EntityAttributeModifier(Beaconated.id("entity_interaction_range"),.5,
                                    EntityAttributeModifier.Operation.ADD_VALUE),
                            AttributeModifierSlot.MAINHAND,
                            VibraniumScythe.Pendant.INSTANCE
                    )
                    .build())
            .component(
                    DataComponentTypes.TOOL,
                    new ToolComponent(
                            List.of(
                                    ToolComponent.Rule.ofNeverDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)),
                                    ToolComponent.Rule.ofAlwaysDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.HOE_MINEABLE), 9)
                            ),
                            1.0F,
                            1,
                            true
                    )
            )
            .component(
                    DataComponentTypes.WEAPON,
                    new WeaponComponent(1, 2)
            )
            .rarity(Rarity.UNCOMMON).fireproof().maxCount(1));

    public static final VibraniumPendant VIBRANIUM_PENDANT = registerItem("vibranium_pendant",VibraniumPendant::new, new Item.Settings().rarity(Rarity.UNCOMMON).fireproof().maxCount(1));

    public static final Item GILDED_DIARY = registerItem("gilded_diary",new Item.Settings().rarity(Rarity.UNCOMMON).fireproof().enchantable(80));

    public static Item registerItem(String name, Item.Settings settings) {
        return registerItem(name,Item::new,settings);
    }
    public static <T extends Item> T registerItem(String name, Function<Item.Settings, T> factory, Item.Settings settings) {
        var key = RegistryKey.of(RegistryKeys.ITEM, Beaconated.id(name));
        return Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
    }

    public static void register() {
    }
}


package dev.marmite.hammercompat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.Tool;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import pro.mikey.justhammers.HammerItem;

@Mod("justhammers_material_compat")
public final class HammerMaterialCompat {
    public HammerMaterialCompat(IEventBus modBus) {
        modBus.addListener(EventPriority.LOWEST, this::extendToolRules);
    }

    private void extendToolRules(ModifyDefaultComponentsEvent event) {
        event.modifyMatching(
            (item, components) -> item instanceof HammerItem && components.get(DataComponents.TOOL) != null,
            (components, registries, itemKey) -> {
                Tool original = components.get(DataComponents.TOOL);
                float speed = original.rules().stream()
                    .filter(rule -> rule.blocks().unwrapKey().filter(BlockTags.MINEABLE_WITH_PICKAXE::equals).isPresent())
                    .flatMap(rule -> rule.speed().stream())
                    .findFirst()
                    .orElse(original.defaultMiningSpeed());

                var blocks = registries.lookupOrThrow(Registries.BLOCK);
                // Tool uses the first matching drop decision, so keep every original rule ahead of the additions.
                var rules = new ArrayList<>(original.rules());
                rules.add(Tool.Rule.minesAndDrops(blocks.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL), speed));
                rules.add(Tool.Rule.minesAndDrops(blocks.getOrThrow(BlockTags.MINEABLE_WITH_AXE), speed));
                components.set(DataComponents.TOOL, new Tool(List.copyOf(rules), original.defaultMiningSpeed(),
                    original.damagePerBlock(), original.canDestroyBlocksInCreative()));
            }
        );
    }
}

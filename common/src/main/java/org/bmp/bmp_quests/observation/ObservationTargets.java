package org.bmp.bmp_quests.observation;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.ftb.mods.ftbquests.quest.task.ObservationTask;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.stream.Stream;

/** Use the task's public serialization contract, including for legacy ordinal-based tasks. */
public final class ObservationTargets {
    private ObservationTargets() {}

    public static List<Item> resolve(ObservationTask task) {
        CompoundTag tag = new CompoundTag();
        task.writeData(tag, task.getQuestFile().holderLookup());
        return resolve(tag.getString("observation_type"), tag.getString("to_observe"));
    }

    static List<Item> resolve(String type, String target) {
        if (target.isBlank()) return List.of();
        if (type.equals("block_state") || type.equals("block_entity")) {
            try {
                var reader = new StringReader(target);
                var result = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), reader, type.equals("block_entity"));
                if (reader.canRead()) return List.of();
                return items(Stream.of(result.blockState().getBlock()));
            } catch (CommandSyntaxException | IllegalArgumentException invalid) {
                return List.of();
            }
        }
        boolean tag = type.equals("block_tag");
        ResourceLocation id = ResourceLocation.tryParse(tag && target.startsWith("#") ? target.substring(1) : target);
        if (id == null || (!tag && !id.toString().equals(target))) return List.of();
        return switch (type) {
            case "block" -> items(BuiltInRegistries.BLOCK.getOptional(id).stream());
            case "block_tag" -> items(BuiltInRegistries.BLOCK.getTag(TagKey.create(Registries.BLOCK, id))
                    .stream().flatMap(set -> set.stream()).map(holder -> holder.value()));
            case "block_entity_type" -> {
                var entityType = BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(id);
                if (entityType.isEmpty()) yield List.of();
                var matches = BuiltInRegistries.BLOCK.stream()
                        .filter(block -> entityType.get().isValid(block.defaultBlockState()))
                        .map(Block::asItem).distinct().limit(2).toList();
                yield matches.size() == 1 && matches.getFirst() != Items.AIR ? matches : List.of();
            }
            default -> List.of();
        };
    }

    private static List<Item> items(Stream<Block> blocks) {
        return blocks.map(Block::asItem).filter(item -> item != Items.AIR).distinct().toList();
    }
}

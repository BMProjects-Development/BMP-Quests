package org.bmp.bmp_quests.test;

import dev.ftb.mods.ftbquests.quest.*;
import net.minecraft.nbt.CompoundTag;
import org.bmp.bmp_quests.Constants;
import org.bmp.bmp_quests.bulk.BulkEditor;
import org.bmp.bmp_quests.image.DynamicImage;
import org.bmp.bmp_quests.image.ImageVisibility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Opt-in comparison of identical workloads in a disposable server, with no connected players. */
final class IntegrationBenchmark {
    private IntegrationBenchmark() {}

    static void run(ServerQuestFile file, List<Quest> quests) {
        var conditions = quests.stream().limit(64)
                .map(q -> new ImageVisibility.Condition(q.id, ImageVisibility.Mode.COMPLETED)).toList();
        var rule = new ImageVisibility(ImageVisibility.Mode.CONDITIONS, 0, true, conditions);
        TeamData empty = new TeamData(java.util.UUID.randomUUID(), file);
        List<ChapterImage> images = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            var image = new ChapterImage(file.newID(), quests.getFirst().getChapter());
            ((DynamicImage)(Object)image).bmpquests$setVisibility(rule);
            images.add(image);
        }
        Runnable scan = () -> {
            for (var image : images) {
                if (image.shouldShowImage(empty)) throw new AssertionError("Unexpected visible image");
            }
        };
        measure("steady_1000x64", scan);
        measure("invalidated_1000x64", () -> {
            empty.clearCachedProgress();
            scan.run();
        });
        var plan = new CompoundTag();
        plan.putLongArray("targets", quests.stream().mapToLong(q -> q.id).toArray());
        plan.putString("locale", "ru_ru");
        var properties = new CompoundTag();
        properties.putDouble("size", 3);
        plan.put("properties", properties);
        measure("edit_undo_100", () -> {
            var edit = BulkEditor.prepare(file, plan);
            if (!edit.apply(file) || !edit.applyUndo(file)) throw new AssertionError("Benchmark edit failed");
        });
    }

    private static void measure(String name, Runnable operation) {
        for (int i = 0; i < 20; i++) operation.run();
        long[] times = new long[51];
        for (int i = 0; i < times.length; i++) {
            long start = System.nanoTime();
            operation.run();
            times[i] = System.nanoTime() - start;
        }
        Arrays.sort(times);
        Constants.LOG.info("BMPQUESTS_BENCH {} median_us={}", name, times[times.length / 2] / 1000);
    }
}

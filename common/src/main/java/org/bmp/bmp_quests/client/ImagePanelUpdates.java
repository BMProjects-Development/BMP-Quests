package org.bmp.bmp_quests.client;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.ftb.mods.ftblibrary.util.client.ClientUtils;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterImageButton;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.ChapterImage;
import dev.ftb.mods.ftbquests.quest.Movable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class ImagePanelUpdates {
    private ImagePanelUpdates() {}

    public static void register() {
        ClientTickEvent.CLIENT_POST.register(client -> {
            QuestScreen screen = ClientUtils.getCurrentGuiAs(QuestScreen.class);
            if (screen != null) screen.getSelectedChapter().ifPresent(chapter -> {
                if (!chapter.getImages().isEmpty()) refresh(screen.questPanel, chapter.getImages());
            });
        });
    }

    // Compare with the actual widgets, including after a native refresh or a chapter switch.
    private static void refresh(QuestPanel panel, Iterable<ChapterImage> images) {
        ClientQuestFile file = ClientQuestFile.getInstance();
        Set<Movable> displayed = Collections.newSetFromMap(new IdentityHashMap<>());
        for (var widget : panel.getWidgets()) {
            if (widget instanceof ChapterImageButton button) displayed.add(button.moveAndDeleteFocus());
        }
        boolean editing = file.canEdit();
        for (ChapterImage image : images) {
            if ((editing || image.shouldShowImage(file.selfTeamData)) != displayed.remove(image)) {
                panel.withPreservedPos(QuestPanel::refreshWidgets);
                return;
            }
        }
        if (!displayed.isEmpty()) panel.withPreservedPos(QuestPanel::refreshWidgets);
    }
}

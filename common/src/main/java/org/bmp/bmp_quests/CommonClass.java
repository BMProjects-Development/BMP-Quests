package org.bmp.bmp_quests;

import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import dev.ftb.mods.ftblibrary.util.NetworkHelper;
import org.bmp.bmp_quests.client.ImagePanelUpdates;
import org.bmp.bmp_quests.client.ObservationRecipes;
import org.bmp.bmp_quests.net.BulkEditMessage;

public final class CommonClass {
    private CommonClass() {}
    public static void init() {
        EnvExecutor.runInEnv(Env.CLIENT, () -> ImagePanelUpdates::register);
        EnvExecutor.runInEnv(Env.CLIENT, () -> ObservationRecipes::register);
        NetworkHelper.registerC2S(BulkEditMessage.TYPE, BulkEditMessage.STREAM_CODEC, BulkEditMessage::handle);
        Constants.LOG.info("BMP Quests initialized");
    }
}

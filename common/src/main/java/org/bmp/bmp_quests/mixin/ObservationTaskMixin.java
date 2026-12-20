package org.bmp.bmp_quests.mixin;

import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.AbstractBooleanTask;
import dev.ftb.mods.ftbquests.quest.task.ObservationTask;
import net.minecraft.client.gui.screens.Screen;
import org.bmp.bmp_quests.client.ObservationRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ObservationTask.class, remap = false)
public abstract class ObservationTaskMixin extends AbstractBooleanTask {
    protected ObservationTaskMixin(long id, Quest quest) { super(id, quest); }

    // TaskButton already routes only left clicks here. canClick governs submission, not browsing.
    @Inject(method = "onButtonClicked", at = @At("TAIL"))
    private void bmpquests$recipes(Button button, boolean canClick, CallbackInfo ci) {
        if (!Screen.hasAltDown() && !Screen.hasControlDown() && !Screen.hasShiftDown()) {
            ObservationRecipes.open((ObservationTask)(Object)this);
        }
    }

    @Override
    public void addMouseOverText(TooltipList list, TeamData team) {
        super.addMouseOverText(list, team);
        if (ObservationRecipes.available((ObservationTask)(Object)this)) list.translate("bmpquests.observation.recipes");
    }
}

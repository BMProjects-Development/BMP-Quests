package org.bmp.bmp_quests.client;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.platform.Platform;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import dev.ftb.mods.ftblibrary.icon.ItemIcon;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleTextButton;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.ui.misc.AbstractButtonListScreen;
import dev.ftb.mods.ftbquests.FTBQuests;
import dev.ftb.mods.ftbquests.quest.task.ObservationTask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.bmp.bmp_quests.observation.ObservationTargets;

import java.util.List;

public final class ObservationRecipes {
    private ObservationRecipes() {}

    public static void register() {
        if (Platform.isModLoaded("emi")) Emi.register();
    }

    private static boolean hasViewer() {
        return FTBQuests.getRecipeModHelper().isRecipeModAvailable() || Platform.isModLoaded("emi");
    }

    public static boolean available(ObservationTask task) {
        return task.isValid() && hasViewer() && !ObservationTargets.resolve(task).isEmpty();
    }

    public static void open(ObservationTask task) {
        if (!task.isValid() || !hasViewer()) return;
        var items = ObservationTargets.resolve(task);
        if (items.size() == 1) show(items.getFirst().getDefaultInstance());
        else if (!items.isEmpty()) new Picker(items).openGui();
    }

    private static void show(ItemStack stack) {
        var helper = FTBQuests.getRecipeModHelper();
        if (Platform.isModLoaded("emi")) Emi.show(stack);
        else if (helper.isRecipeModAvailable()) helper.showRecipes(stack);
    }

    private static final class Emi {
        private static Screen book;
        private static InventoryScreen parent;

        static void register() {
            ClientTickEvent.CLIENT_POST.register(client -> {
                if (parent == null) return;
                boolean returning = client.screen == parent;
                if (!returning && EmiApi.getHandledScreen() == parent) return;
                Screen previous = book;
                book = null;
                parent = null;
                if (returning && client.player != null && client.player.isAlive()) client.setScreen(previous);
            });
        }

        static void show(ItemStack stack) {
            var client = Minecraft.getInstance();
            Screen previous = client.screen;
            // The JEI bridge can itself open EMI. Dispatch once and follow either route.
            var helper = FTBQuests.getRecipeModHelper();
            if (helper.isRecipeModAvailable()) helper.showRecipes(stack);
            else EmiApi.displayRecipes(EmiStack.of(stack));
            // EMI inserts a synthetic inventory when invoked outside a container.
            // Follow only this exact parent, including through nested recipe pages.
            if (client.screen != previous && EmiApi.getHandledScreen() instanceof InventoryScreen inventory) {
                book = previous;
                parent = inventory;
            }
        }
    }

    private static final class Picker extends AbstractButtonListScreen {
        private final List<Item> items;

        Picker(List<Item> items) {
            this.items = items;
            setTitle(Component.translatable("bmpquests.observation.pick"));
            showBottomPanel(false);
            showCloseButton(true);
            setHasSearchBox(true);
        }

        @Override public boolean onInit() {
            setSize(Math.min(300, getWindow().getGuiScaledWidth() - 20), getWindow().getGuiScaledHeight() * 3 / 4);
            return true;
        }

        @Override public void addButtons(Panel panel) {
            for (var item : items) {
                ItemStack stack = item.getDefaultInstance();
                panel.add(new SimpleTextButton(panel, stack.getHoverName(), ItemIcon.getItemIcon(stack)) {
                    @Override public void onClicked(MouseButton button) {
                        if (!button.isLeft()) return;
                        Picker.this.onBack();
                        show(stack);
                    }
                });
            }
        }

        @Override protected void doCancel() { onBack(); }
        @Override protected void doAccept() { onBack(); }
    }
}

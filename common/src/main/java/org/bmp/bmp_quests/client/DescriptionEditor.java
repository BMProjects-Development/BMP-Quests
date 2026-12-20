package org.bmp.bmp_quests.client;

import dev.ftb.mods.ftblibrary.config.ConfigCallback;
import dev.ftb.mods.ftblibrary.config.ListConfig;
import dev.ftb.mods.ftblibrary.config.StringConfig;
import dev.ftb.mods.ftbquests.client.gui.MultilineTextEditorScreen;
import net.minecraft.network.chat.Component;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Bind only the public constructors. The preview width was added in 2101.1.40. */
final class DescriptionEditor {
    private static final MethodHandle CREATE = constructor();

    private DescriptionEditor() {}

    private static MethodHandle constructor() {
        var lookup = MethodHandles.publicLookup();
        var legacy = MethodType.methodType(void.class, Component.class, ListConfig.class, ConfigCallback.class);
        try {
            try {
                var modern = lookup.findConstructor(MultilineTextEditorScreen.class, legacy.insertParameterTypes(1, int.class));
                return MethodHandles.insertArguments(modern, 1, 200);
            } catch (NoSuchMethodException oldVersion) {
                return lookup.findConstructor(MultilineTextEditorScreen.class, legacy);
            }
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    static void open(ListConfig<String, StringConfig> lines, ConfigCallback callback) {
        Component title = Component.translatable("bmpquests.field.description");
        try {
            var editor = (MultilineTextEditorScreen) CREATE.invokeExact(title, lines, callback);
            editor.openGui();
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Cannot create the FTB Quests description editor", e);
        }
    }
}

package com.github.johannsoetbeer.pathfinder.settings;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(
        name = "com.github.johannsoetbeer.pathfinder.settings.PathfinderSettingsState",
        storages = @Storage("PathfinderSettings.xml")
)

public class PathfinderSettingsState implements PersistentStateComponent<PathfinderSettingsState> {

    public String apiKey = "";

    public static PathfinderSettingsState getInstance() {
        return com.intellij.openapi.application.ApplicationManager.getApplication()
                .getService(PathfinderSettingsState.class);
    }

    @Nullable
    @Override
    public PathfinderSettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull PathfinderSettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}

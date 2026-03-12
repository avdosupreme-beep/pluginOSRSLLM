package com.osrsllm.plugin;

import com.google.inject.Provides;
import com.osrsllm.plugin.api.BackendClient;
import com.osrsllm.plugin.ui.OsrsLlmPanel;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

@PluginDescriptor(
    name = "OSRS LLM",
    description = "Ask wiki-grounded OSRS questions from a sleek sidebar chat panel",
    tags = {"osrs", "wiki", "llm", "assistant", "chat"}
)
public class OsrsLlmPlugin extends Plugin
{
    @Inject
    private ClientToolbar clientToolbar;

    @Inject
    private OsrsLlmConfig config;

    private NavigationButton navigationButton;
    private OsrsLlmPanel panel;

    @Provides
    OsrsLlmConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(OsrsLlmConfig.class);
    }

    @Override
    protected void startUp()
    {
        BackendClient backendClient = new BackendClient(config);
        panel = new OsrsLlmPanel(backendClient);

        BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/com/osrsllm/plugin/osrsllm_icon.png");
        navigationButton = NavigationButton.builder()
            .tooltip("OSRS LLM")
            .icon(icon)
            .priority(6)
            .panel(panel)
            .build();

        clientToolbar.addNavigation(navigationButton);
    }

    @Override
    protected void shutDown()
    {
        if (navigationButton != null)
        {
            clientToolbar.removeNavigation(navigationButton);
            navigationButton = null;
        }

        panel = null;
    }
}

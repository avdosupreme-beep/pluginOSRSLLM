package com.osrsllm.plugin;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("osrsllm")
public interface OsrsLlmConfig extends Config
{
    @ConfigItem(
        keyName = "backendBaseUrl",
        name = "Backend base URL",
        description = "Base URL for the OSRSLLM backend service"
    )
    default String backendBaseUrl()
    {
        return "http://localhost:8081";
    }

    @ConfigItem(
        keyName = "requestTimeoutMillis",
        name = "Request timeout",
        description = "Time in milliseconds to wait for a backend response"
    )
    default int requestTimeoutMillis()
    {
        return 15000;
    }
}

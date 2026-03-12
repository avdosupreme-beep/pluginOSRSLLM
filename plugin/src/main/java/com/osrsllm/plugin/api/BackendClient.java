package com.osrsllm.plugin.api;

import com.google.gson.Gson;
import com.osrsllm.plugin.OsrsLlmConfig;
import com.osrsllm.plugin.model.AskRequest;
import com.osrsllm.plugin.model.AskResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class BackendClient
{
    private static final Gson GSON = new Gson();

    private final OsrsLlmConfig config;

    public BackendClient(OsrsLlmConfig config)
    {
        this.config = config;
    }

    public AskResponse ask(String question) throws IOException
    {
        URI uri = URI.create(config.backendBaseUrl() + "/api/v1/ask");
        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setConnectTimeout(config.requestTimeoutMillis());
        connection.setReadTimeout(config.requestTimeoutMillis());
        connection.setDoOutput(true);

        String payload = GSON.toJson(new AskRequest(question));
        try (OutputStream outputStream = connection.getOutputStream())
        {
            outputStream.write(payload.getBytes(StandardCharsets.UTF_8));
        }

        int status = connection.getResponseCode();
        InputStream stream = status >= 200 && status < 300
            ? connection.getInputStream()
            : connection.getErrorStream();

        String body;
        try (Scanner scanner = new Scanner(stream, StandardCharsets.UTF_8))
        {
            scanner.useDelimiter("\\A");
            body = scanner.hasNext() ? scanner.next() : "";
        }

        if (status < 200 || status >= 300)
        {
            throw new IOException("Backend returned status " + status + ": " + body);
        }

        return GSON.fromJson(body, AskResponse.class);
    }
}

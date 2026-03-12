# OSRS LLM Plugin Package

This folder is the RuneLite-facing plugin package.

## What belongs in Plugin Hub

- The Java plugin code in `src/main/java`
- The plugin resources in `src/main/resources`
- `build.gradle.kts`
- `gradle.properties`
- `runelite-plugin.properties`
- `icon.png`

## What does not belong in Plugin Hub

- Your backend service
- API keys
- Secret server config

The backend should be hosted separately and the plugin should call it over HTTP.

## Local plugin flow

1. Start the backend from the repository root `backend/` folder.
2. Open this `plugin/` folder as the plugin project or copy it into a fresh Plugin Hub template repo.
3. Run the RuneLite development client from your plugin template setup.
4. Open the plugin config and point it at your backend URL.

## Submission note

For actual Plugin Hub submission, this plugin folder should live in its own public GitHub repository based on the Plugin Hub template. Keep the backend in a separate repository or deployment target.

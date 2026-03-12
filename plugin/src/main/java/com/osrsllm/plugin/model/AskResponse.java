package com.osrsllm.plugin.model;

import java.util.List;

public class AskResponse
{
    private String answer;
    private List<SourceLink> sources;
    private DebugMetadata debug;

    public String getAnswer()
    {
        return answer;
    }

    public List<SourceLink> getSources()
    {
        return sources;
    }

    public DebugMetadata getDebug()
    {
        return debug;
    }

    public static class DebugMetadata
    {
        private int retrieved_pages;

        public int getRetrievedPages()
        {
            return retrieved_pages;
        }
    }
}

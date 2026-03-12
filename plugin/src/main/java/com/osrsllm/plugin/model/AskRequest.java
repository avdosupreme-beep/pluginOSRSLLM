package com.osrsllm.plugin.model;
public class AskRequest
{
    private final String question;
    public AskRequest(String question)
    {
        this.question = question;
    }
    public String getQuestion()
    {
        return question;
    }
}

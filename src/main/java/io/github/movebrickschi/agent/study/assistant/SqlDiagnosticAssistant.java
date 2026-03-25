package io.github.movebrickschi.agent.study.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface SqlDiagnosticAssistant {

    @SystemMessage("{{systemPrompt}}")
    String analyze(@V("systemPrompt") String systemPrompt, @UserMessage String sql);
}
package io.github.movebrickschi.agent.study.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * CodeAuditAssistant
 *
 * @author Liu Chunchi
 */
public interface CodeAuditAssistant {

    @SystemMessage("{{systemPrompt}}")
    String audit(@V("systemPrompt") String systemPrompt, @UserMessage String code);
}

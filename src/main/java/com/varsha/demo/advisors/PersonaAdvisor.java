package com.varsha.demo.advisors;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.prompt.Prompt;

public class PersonaAdvisor implements BaseAdvisor {

    private final String persona;
    private final int order;

    public PersonaAdvisor(String persona, int order) {
        this.persona = persona;
        this.order = order;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        Prompt augmented = chatClientRequest.prompt()
                .augmentSystemMessage("You are "+persona+" , stay in this character and respond about the given topic in just 2 lines.");


        return chatClientRequest.mutate()
                .prompt(augmented)
                .build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        return chatClientResponse;
    }

    @Override
    public int getOrder() {
        return order;
    }
}

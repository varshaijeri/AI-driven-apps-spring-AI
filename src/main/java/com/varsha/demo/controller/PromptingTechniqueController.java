package com.varsha.demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

//Role-prompting
//Output-constraint
//few-shot prompting
//Structured-prompt
//Prompt security-awareness

@RestController
@RequestMapping("/prompt")
public class PromptingTechniqueController {

    private ChatClient chatClient;

    @Value("classpath:/prompts/few-shots.st")
    private Resource fewShotsPrompt;

    @Value("classpath:/prompts/structure-prompt.st")
    private Resource structurePrompt;

    public PromptingTechniqueController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/output-contraint")
    public String outputConstraint(@RequestParam String task){
        return "<pre>"+chatClient.prompt()
                .user("Give me a list of daily to do list response for "+task+
                        "and I want my response in a json format."+
                        "Response jaon object should include only these fields: name of the task, start date,end date and whether its it is completed or not.")
                .call()
                .content()+"</pre>";
    }

    @GetMapping("few-shots-prompt")
    public String fewShotsPrompt(@RequestParam String userMessage){
        PromptTemplate promptTemplate = new PromptTemplate(fewShotsPrompt);
        Prompt prompt =  promptTemplate.create(Map.of("USER_MESSAGE", userMessage));

        return "<pre>"+
                chatClient.prompt(prompt)
                        .call()
                        .content()
                +"</pre>";
    }

    @GetMapping("structure-prompt")
    public String structurePrompt(){
        PromptTemplate promptTemplate = new PromptTemplate(structurePrompt);
        Prompt prompt = promptTemplate.create();

        return "<pre>"+
                chatClient.prompt(prompt)
                        .call()
                        .content()
                +"</pre>";
    }
}

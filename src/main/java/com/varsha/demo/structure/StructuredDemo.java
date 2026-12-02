package com.varsha.demo.structure;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("structure")
public class StructuredDemo {

    private final ChatClient chatClient;

    public StructuredDemo(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/course-summary")
    public CourseSummary courseSummary(@RequestParam String topic){
        String prompt = """
        Create a course summary for the topic - %s. 
        Include a title, the difficulty level, list 4-6 objectives for learning this topic and 
        estimated hours for completing the course""".formatted(topic);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(CourseSummary.class);
    }
}

package com.varsha.demo.advisors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/advisor")
public class AdvisorController {

    private final ChatClient chatClient;

    public AdvisorController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/logging")
    public String getLogs(@RequestParam String topic){
        SimpleLoggerAdvisor advisor = SimpleLoggerAdvisor.builder()
                .requestToString(req -> "PROMPT IS: "+req.prompt().getContents())
                .responseToString(res -> "Results: "+res.getResult().getOutput().getText())
                .build();
        return chatClient.prompt()
                .user("tell me some fun facts of this topid "+topic)
//                .advisors(new SimpleLoggerAdvisor())
                .advisors(advisor)
                .call()
                .content();
    }

    @GetMapping("/safegaurd")
    public String safegaurdAdvisor(@RequestParam String topic){
        SafeGuardAdvisor advisor = SafeGuardAdvisor.builder()
                .sensitiveWords(List.of("password", "credit card", "bomb", "explosives"))
                .failureResponse("Cannot help you with that")
                .build();

        return chatClient.prompt()
                .user("tell me something about "+topic)
                .advisors(advisor)
                .call()
                .content();
    }

//    http://localhost:8080/api/advisor/persona?persona=funny%20person&question=what%20is%20java?
//    http://localhost:8080/api/advisor/persona?persona=software%engineer&question=what%20is%20java?
    @GetMapping("/persona")
    public String safegaurdAdvisor(@RequestParam String persona, @RequestParam String question){

        return chatClient.prompt()
                .user(question)
                .advisors(new PersonaAdvisor(persona, 0))
                .call()
                .content();
    }

    @GetMapping("/disclaimer")
    public String disclaimer(@RequestParam String question){

        return chatClient.prompt()
                .user(question)
                .advisors(new DisclaimerAdvisor(0))
                .call()
                .content();
    }

    @GetMapping("/timing")
    public String timing(@RequestParam String question){

        return chatClient.prompt()
                .user(question)
                .advisors(new TimingAdvisor(0))
                .call()
                .content();
    }

    @GetMapping("/stream")
    public Flux<String> stream(@RequestParam String question){

        return chatClient.prompt()
                .user(question)
                .advisors(new TimingAdvisor(0))
                .stream()
                .content();
    }

    @GetMapping("/chained")
    public String chained(@RequestParam String persona, @RequestParam String question){

        return chatClient.prompt()
                .user(question)
                .advisors(
                        new TimingAdvisor(0),
                        new PersonaAdvisor(persona, 1),
                        new SimpleLoggerAdvisor(-1),
                        new DisclaimerAdvisor(3)
                )
                .call()
                .content();
    }

    @GetMapping("/chained-stream")
    public Flux<String> chainedStream(@RequestParam String persona, @RequestParam String question){

        return chatClient.prompt()
                .user(question)
                .advisors(
                        new TimingAdvisor(0),
                        new PersonaAdvisor(persona, 1)
                )
                .stream()
                .content();
    }
}

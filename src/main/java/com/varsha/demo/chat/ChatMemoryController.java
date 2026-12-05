package com.varsha.demo.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/memory")
public class ChatMemoryController {

    private final ChatClient chatClient;


    public ChatMemoryController(ChatClient.Builder builder) {
        SessionService sessionService = DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();

        this.chatClient = builder
                .defaultSystem("you are a helpful assistant. Be polite and concise in your answers.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .compaction(new TurnCountTrigger(5), WindowCompactionStrategy.builder().lastTurns(5).build())
                        .build()
                )
                .build();

    }

    @PostMapping("/{sessionId}")
    public String chat(@PathVariable String sessionId, @RequestBody String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }
}

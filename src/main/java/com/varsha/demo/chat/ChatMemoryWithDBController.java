package com.varsha.demo.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat-memory")
public class ChatMemoryWithDBController {

    private final ChatClient chatClient;
    private final SessionService sessionService;
    private final JdbcTemplate jdbcTemplate;


    public ChatMemoryWithDBController(ChatClient.Builder builder,
                                      SessionService sessionService,
                                      JdbcTemplate jdbcTemplate) {
        this.sessionService = sessionService;
        this.jdbcTemplate = jdbcTemplate;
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

    @GetMapping
    public List<String> getAllSessionIds() {
        return jdbcTemplate.queryForList(
                "SELECT id FROM AI_SESSION ORDER BY created_at DESC",
                String.class
        );
    }

    @GetMapping("/{sessionId}")
    public List<Map<String, String>> getConversationHistory(@PathVariable String sessionId) {
        return sessionService.getMessages(sessionId).stream()
                .map(msg -> Map.of(
                        "role", msg.getMessageType().getValue(),
                        "content", msg.getText() != null ? msg.getText() : ""
                ))
                .toList();
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> deleteSession(@PathVariable String sessionId) {
        if (sessionService.findById(sessionId) == null) {
            return ResponseEntity.notFound().build();
        }

        sessionService.delete(sessionId);
        return ResponseEntity.noContent().build();
    }
}

package com.varsha.demo.rag;

import org.springframework.ai.document.Document;

public record Citation(String title, String source, double score, String excerpt) {
    static Citation from(Document doc) {
        String text = doc.getText() != null ? doc.getText() : "";
        String excerpt = text.length() > 200 ? text.substring(0, 200) + "..." : text;

        String title = (String) doc.getMetadata().getOrDefault("title", "Unknown");
        String source = (String) doc.getMetadata().getOrDefault("source", "Unknown");
        double score = doc.getScore()!=null ? doc.getScore() : 0.0;

        return new Citation(title, source, score, excerpt);
    }
}

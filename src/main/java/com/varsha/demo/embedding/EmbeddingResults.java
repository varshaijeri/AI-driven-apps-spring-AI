package com.varsha.demo.embedding;

public record EmbeddingResults(String text,
                               int dimensions,
                               float[] embedding) {
}

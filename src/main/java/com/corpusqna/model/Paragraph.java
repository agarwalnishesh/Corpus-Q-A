package com.corpusqna.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a paragraph in the corpus with scoring capabilities
 */
public class Paragraph {
    private String id;
    private String content;
    private String bookTitle;
    private int bookIndex;
    private int paragraphIndex;
    private Map<String, Integer> wordFrequency;
    private double score;

    public Paragraph(String id, String content, String bookTitle, int bookIndex, int paragraphIndex) {
        this.id = id;
        this.content = content;
        this.bookTitle = bookTitle;
        this.bookIndex = bookIndex;
        this.paragraphIndex = paragraphIndex;
        this.wordFrequency = new HashMap<>();
        this.score = 0.0;
        calculateWordFrequency();
    }

    private void calculateWordFrequency() {
        String[] words = content.toLowerCase().split("\\s+");
        for (String word : words) {
            word = word.replaceAll("[^a-zA-Z]", "");
            if (!word.isEmpty()) {
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
            }
        }
    }

    public String getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public int getBookIndex() {
        return bookIndex;
    }

    public int getParagraphIndex() {
        return paragraphIndex;
    }

    public Map<String, Integer> getWordFrequency() {
        return wordFrequency;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public int getWordCount(String word) {
        return wordFrequency.getOrDefault(word.toLowerCase(), 0);
    }

    @Override
    public String toString() {
        return String.format("Paragraph[id=%s, book=%s, score=%.4f, content=%s...]", 
                           id, bookTitle, score, 
                           content.length() > 50 ? content.substring(0, 50) : content);
    }
}

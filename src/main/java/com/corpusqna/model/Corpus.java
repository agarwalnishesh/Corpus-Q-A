package com.corpusqna.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a corpus containing multiple books and paragraphs
 */
public class Corpus {
    private String name;
    private List<Book> books;
    private Map<String, Integer> globalWordFrequency;
    private int totalParagraphs;

    public Corpus(String name) {
        this.name = name;
        this.books = new ArrayList<>();
        this.globalWordFrequency = new HashMap<>();
        this.totalParagraphs = 0;
    }

    public void addBook(Book book) {
        books.add(book);
        totalParagraphs += book.getParagraphs().size();
        
        // Update global word frequency
        for (Paragraph paragraph : book.getParagraphs()) {
            for (Map.Entry<String, Integer> entry : paragraph.getWordFrequency().entrySet()) {
                String word = entry.getKey();
                int count = entry.getValue();
                globalWordFrequency.put(word, globalWordFrequency.getOrDefault(word, 0) + count);
            }
        }
    }

    public String getName() {
        return name;
    }

    public List<Book> getBooks() {
        return books;
    }

    public Map<String, Integer> getGlobalWordFrequency() {
        return globalWordFrequency;
    }

    public int getTotalParagraphs() {
        return totalParagraphs;
    }

    public List<Paragraph> getAllParagraphs() {
        List<Paragraph> allParagraphs = new ArrayList<>();
        for (Book book : books) {
            allParagraphs.addAll(book.getParagraphs());
        }
        return allParagraphs;
    }

    public int getWordFrequency(String word) {
        return globalWordFrequency.getOrDefault(word.toLowerCase(), 0);
    }
}

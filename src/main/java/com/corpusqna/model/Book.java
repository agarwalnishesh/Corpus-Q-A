package com.corpusqna.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a book within the corpus
 */
public class Book {
    private String title;
    private String author;
    private int index;
    private List<Paragraph> paragraphs;

    public Book(String title, String author, int index) {
        this.title = title;
        this.author = author;
        this.index = index;
        this.paragraphs = new ArrayList<>();
    }

    public void addParagraph(Paragraph paragraph) {
        paragraphs.add(paragraph);
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getIndex() {
        return index;
    }

    public List<Paragraph> getParagraphs() {
        return paragraphs;
    }

    public int getParagraphCount() {
        return paragraphs.size();
    }

    @Override
    public String toString() {
        return String.format("Book[title=%s, author=%s, paragraphs=%d]", 
                           title, author, paragraphs.size());
    }
}

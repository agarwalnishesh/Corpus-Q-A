package com.corpusqna.loader;

import com.corpusqna.model.Book;
import com.corpusqna.model.Corpus;
import com.corpusqna.model.Paragraph;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads corpus data from files and builds the corpus structure
 */
public class CorpusLoader {
    
    /**
     * Load general word frequency data from CSV file
     */
    public static Map<String, Integer> loadGeneralWordFrequency(String csvFilePath) throws IOException {
        Map<String, Integer> wordFrequency = new HashMap<>();
        
        try (FileReader reader = new FileReader(csvFilePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withHeader())) {
            
            for (CSVRecord record : csvParser) {
                String word = record.get(0).toLowerCase();
                int frequency = Integer.parseInt(record.get(1));
                wordFrequency.put(word, frequency);
            }
        }
        
        return wordFrequency;
    }
    
    /**
     * Load corpus from a directory containing book files
     */
    public static Corpus loadCorpusFromDirectory(String corpusName, String directoryPath) throws IOException {
        Corpus corpus = new Corpus(corpusName);
        Path dir = Path.of(directoryPath);
        
        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("Path is not a directory: " + directoryPath);
        }
        
        // Load all book files in the directory
        Files.list(dir)
             .filter(path -> path.toString().endsWith(".txt"))
             .sorted()
             .forEach(bookPath -> {
                 try {
                     Book book = loadBookFromFile(bookPath);
                     corpus.addBook(book);
                 } catch (IOException e) {
                     System.err.println("Error loading book from " + bookPath + ": " + e.getMessage());
                 }
             });
        
        return corpus;
    }
    
    /**
     * Load a single book from a text file
     */
    private static Book loadBookFromFile(Path bookPath) throws IOException {
        String fileName = bookPath.getFileName().toString();
        String bookTitle = fileName.replace(".txt", "");
        
        // Extract book index from filename if it exists
        int bookIndex = 0;
        try {
            String indexStr = fileName.replaceAll("[^0-9]", "");
            if (!indexStr.isEmpty()) {
                bookIndex = Integer.parseInt(indexStr);
            }
        } catch (NumberFormatException e) {
            // Use default index
        }
        
        Book book = new Book(bookTitle, "Unknown", bookIndex);
        
        // Read file content and split into paragraphs
        String content = Files.readString(bookPath);
        String[] paragraphs = content.split("\n\n+"); // Split on double newlines
        
        for (int i = 0; i < paragraphs.length; i++) {
            String paragraphText = paragraphs[i].trim();
            if (!paragraphText.isEmpty()) {
                String paragraphId = String.format("%s_%03d", bookTitle, i + 1);
                Paragraph paragraph = new Paragraph(paragraphId, paragraphText, bookTitle, bookIndex, i + 1);
                book.addParagraph(paragraph);
            }
        }
        
        return book;
    }
    
    /**
     * Load sample corpus for testing (creates dummy data)
     */
    public static Corpus createSampleCorpus() {
        Corpus corpus = new Corpus("Sample Corpus");
        
        // Create sample book
        Book book = new Book("Sample Book", "Sample Author", 1);
        
        // Add sample paragraphs
        String[] sampleParagraphs = {
            "Mahatma Gandhi was a great leader of India's independence movement. He advocated for non-violence and civil disobedience.",
            "The partition of India in 1947 was a traumatic event that divided the country along religious lines.",
            "Gandhi's philosophy of Satyagraha emphasized truth and non-violence as means to achieve social change.",
            "During the months around independence, Gandhi worked tirelessly to prevent communal violence.",
            "The Quit India Movement of 1942 was a major campaign against British rule in India."
        };
        
        for (int i = 0; i < sampleParagraphs.length; i++) {
            String paragraphId = String.format("sample_%03d", i + 1);
            Paragraph paragraph = new Paragraph(paragraphId, sampleParagraphs[i], "Sample Book", 1, i + 1);
            book.addParagraph(paragraph);
        }
        
        corpus.addBook(book);
        return corpus;
    }
}

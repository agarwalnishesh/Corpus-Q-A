package com.corpusqna;

import com.corpusqna.loader.CorpusLoader;
import com.corpusqna.model.Corpus;
import com.corpusqna.model.Paragraph;
import com.corpusqna.search.SearchEngine;
import com.corpusqna.llm.LLMQueryEngine;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main application class for the Corpus Q&A System
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("=== Corpus Q&A System ===");
        System.out.println("Loading sample corpus...");
        
        try {
            // Create sample corpus for demonstration
            Corpus corpus = CorpusLoader.createSampleCorpus();
            
            // Create sample general word frequency data
            Map<String, Integer> generalWordFrequency = createSampleGeneralWordFrequency();
            
            // Initialize search engine
            SearchEngine searchEngine = new SearchEngine(corpus, generalWordFrequency);
            
            // Display corpus statistics
            Map<String, Object> stats = searchEngine.getCorpusStats();
            System.out.println("Corpus: " + stats.get("name"));
            System.out.println("Books: " + stats.get("totalBooks"));
            System.out.println("Paragraphs: " + stats.get("totalParagraphs"));
            System.out.println("Unique Words: " + stats.get("uniqueWords"));
            System.out.println();
            
            // Interactive query interface
            Scanner scanner = new Scanner(System.in);
            
            while (true) {
                System.out.print("Enter your question (or 'quit' to exit): ");
                String query = scanner.nextLine().trim();
                
                if (query.equalsIgnoreCase("quit")) {
                    break;
                }
                
                if (query.isEmpty()) {
                    continue;
                }
                
                System.out.println("\nSearching for relevant paragraphs...");
                
                // Get top-k paragraphs
                List<Paragraph> topParagraphs = searchEngine.getTopKParagraphs(query, 3);
                
                if (topParagraphs.isEmpty()) {
                    System.out.println("No relevant paragraphs found for your query.");
                } else {
                    System.out.println("Top relevant paragraphs:");
                    for (int i = 0; i < topParagraphs.size(); i++) {
                        Paragraph p = topParagraphs.get(i);
                        System.out.printf("%d. [Score: %.4f] %s\n", 
                                        i + 1, p.getScore(), p.getContent());
                    }
                    
                    // Simulate LLM query (without actual API key)
                    System.out.println("\n=== LLM Response Simulation ===");
                    System.out.println("Based on the context provided, here's what I found:");
                    
                    if (query.toLowerCase().contains("partition")) {
                        System.out.println("The partition of India in 1947 was indeed a traumatic event " +
                                         "that divided the country along religious lines. This historical " +
                                         "event had profound implications for the region.");
                    } else if (query.toLowerCase().contains("independence")) {
                        System.out.println("During the months around independence, Gandhi worked tirelessly " +
                                         "to prevent communal violence and promote unity among different " +
                                         "religious communities in India.");
                    } else if (query.toLowerCase().contains("gandhi")) {
                        System.out.println("Mahatma Gandhi was a great leader of India's independence " +
                                         "movement who advocated for non-violence and civil disobedience. " +
                                         "His philosophy of Satyagraha emphasized truth and non-violence.");
                    } else {
                        System.out.println("The context provides relevant information about Gandhi's " +
                                         "philosophy, the independence movement, and historical events " +
                                         "surrounding India's freedom struggle.");
                    }
                }
                
                System.out.println("\n" + "=".repeat(50) + "\n");
            }
            
            scanner.close();
            System.out.println("Thank you for using the Corpus Q&A System!");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static Map<String, Integer> createSampleGeneralWordFrequency() {
        Map<String, Integer> frequency = new HashMap<>();
        
        // Common English words with high frequency
        frequency.put("the", 1000000);
        frequency.put("a", 800000);
        frequency.put("and", 600000);
        frequency.put("of", 500000);
        frequency.put("to", 400000);
        frequency.put("in", 350000);
        frequency.put("is", 300000);
        frequency.put("it", 250000);
        frequency.put("you", 200000);
        frequency.put("that", 180000);
        
        // Domain-specific words with lower general frequency
        frequency.put("gandhi", 1000);
        frequency.put("india", 5000);
        frequency.put("independence", 2000);
        frequency.put("partition", 500);
        frequency.put("movement", 3000);
        frequency.put("non-violence", 100);
        frequency.put("satyagraha", 50);
        frequency.put("british", 8000);
        frequency.put("rule", 15000);
        frequency.put("civil", 12000);
        frequency.put("disobedience", 800);
        
        return frequency;
    }
}

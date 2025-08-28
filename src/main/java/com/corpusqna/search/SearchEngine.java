package com.corpusqna.search;

import com.corpusqna.model.Corpus;
import com.corpusqna.model.Paragraph;
import com.corpusqna.scoring.WordScorer;
import com.corpusqna.scoring.ParagraphScorer;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Main search engine that implements the top-k paragraph ranking algorithm
 */
public class SearchEngine {
    private Corpus corpus;
    private WordScorer wordScorer;
    private ParagraphScorer paragraphScorer;
    private Set<String> stopWords;

    public SearchEngine(Corpus corpus, Map<String, Integer> generalWordFrequency) {
        this.corpus = corpus;
        this.wordScorer = new WordScorer(corpus.getGlobalWordFrequency(), generalWordFrequency);
        this.paragraphScorer = new ParagraphScorer(wordScorer);
        this.stopWords = initializeStopWords();
    }

    private Set<String> initializeStopWords() {
        Set<String> stopWords = new HashSet<>();
        stopWords.addAll(Arrays.asList(
            "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
            "has", "he", "in", "is", "it", "its", "of", "on", "that", "the",
            "to", "was", "will", "with", "the", "this", "but", "they", "have",
            "had", "what", "said", "each", "which", "she", "do", "how", "their",
            "if", "up", "out", "many", "then", "them", "these", "so", "some",
            "her", "would", "make", "like", "into", "him", "time", "two", "more",
            "go", "no", "way", "could", "my", "than", "first", "been", "call",
            "who", "its", "now", "find", "down", "day", "did", "get", "come",
            "made", "may", "part"
        ));
        return stopWords;
    }

    /**
     * Find top-k paragraphs for a given query
     */
    public List<Paragraph> getTopKParagraphs(String query, int k) {
        // Preprocess query
        List<String> queryWords = preprocessQuery(query);
        
        // Find matches and score paragraphs
        Map<Paragraph, Double> paragraphScores = new HashMap<>();
        
        for (String word : queryWords) {
            if (stopWords.contains(word.toLowerCase())) {
                continue; // Skip stop words
            }
            
            // Find paragraphs containing this word
            List<Paragraph> matchingParagraphs = findParagraphsContainingWord(word);
            
            for (Paragraph paragraph : matchingParagraphs) {
                double wordScore = wordScorer.scoreWord(word);
                int wordCount = paragraph.getWordCount(word);
                double contribution = wordCount * wordScore;
                
                paragraphScores.merge(paragraph, contribution, Double::sum);
            }
        }
        
        // Sort by score and return top-k
        return paragraphScores.entrySet().stream()
                .sorted(Map.Entry.<Paragraph, Double>comparingByValue().reversed())
                .limit(k)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<String> preprocessQuery(String query) {
        return Arrays.stream(query.toLowerCase().split("\\s+"))
                .map(word -> word.replaceAll("[^a-zA-Z]", ""))
                .filter(word -> !word.isEmpty())
                .collect(Collectors.toList());
    }

    private List<Paragraph> findParagraphsContainingWord(String word) {
        List<Paragraph> matchingParagraphs = new ArrayList<>();
        
        for (com.corpusqna.model.Book book : corpus.getBooks()) {
            for (Paragraph paragraph : book.getParagraphs()) {
                if (paragraph.getWordFrequency().containsKey(word.toLowerCase())) {
                    matchingParagraphs.add(paragraph);
                }
            }
        }
        
        return matchingParagraphs;
    }

    /**
     * Get corpus statistics
     */
    public Map<String, Object> getCorpusStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("name", corpus.getName());
        stats.put("totalBooks", corpus.getBooks().size());
        stats.put("totalParagraphs", corpus.getTotalParagraphs());
        stats.put("uniqueWords", corpus.getGlobalWordFrequency().size());
        return stats;
    }
}

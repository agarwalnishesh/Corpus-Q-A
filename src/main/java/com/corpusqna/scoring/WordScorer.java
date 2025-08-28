package com.corpusqna.scoring;

import java.util.Map;

/**
 * Scores words based on their importance in the specific corpus vs general corpus
 */
public class WordScorer {
    private Map<String, Integer> corpusWordFrequency;
    private Map<String, Integer> generalWordFrequency;

    public WordScorer(Map<String, Integer> corpusWordFrequency, Map<String, Integer> generalWordFrequency) {
        this.corpusWordFrequency = corpusWordFrequency;
        this.generalWordFrequency = generalWordFrequency;
    }

    /**
     * Calculate word score using the formula:
     * s(w) = (frequency(w) in specific corpus + 1) / (frequency(w) in general corpus + 1)
     */
    public double scoreWord(String word) {
        String lowerWord = word.toLowerCase();
        
        int corpusFreq = corpusWordFrequency.getOrDefault(lowerWord, 0);
        int generalFreq = generalWordFrequency.getOrDefault(lowerWord, 0);
        
        // Apply the scoring formula
        double score = (double) (corpusFreq + 1) / (generalFreq + 1);
        
        return score;
    }

    /**
     * Get the frequency of a word in the specific corpus
     */
    public int getCorpusFrequency(String word) {
        return corpusWordFrequency.getOrDefault(word.toLowerCase(), 0);
    }

    /**
     * Get the frequency of a word in the general corpus
     */
    public int getGeneralFrequency(String word) {
        return generalWordFrequency.getOrDefault(word.toLowerCase(), 0);
    }
}

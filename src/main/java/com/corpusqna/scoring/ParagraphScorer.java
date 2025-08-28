package com.corpusqna.scoring;

import com.corpusqna.model.Paragraph;
import java.util.List;

/**
 * Scores paragraphs based on the weighted sum of query word scores
 */
public class ParagraphScorer {
    private WordScorer wordScorer;

    public ParagraphScorer(WordScorer wordScorer) {
        this.wordScorer = wordScorer;
    }

    /**
     * Calculate paragraph score using the formula:
     * score(p) = Σ(fp(wi) * s(wi)) for all query words wi
     * where fp(wi) is the frequency of word wi in paragraph p
     * and s(wi) is the score of word wi
     */
    public double scoreParagraph(Paragraph paragraph, List<String> queryWords) {
        double totalScore = 0.0;
        
        for (String queryWord : queryWords) {
            String lowerQueryWord = queryWord.toLowerCase();
            int wordFrequency = paragraph.getWordCount(lowerQueryWord);
            double wordScore = wordScorer.scoreWord(lowerQueryWord);
            
            totalScore += wordFrequency * wordScore;
        }
        
        return totalScore;
    }

    /**
     * Get the WordScorer instance
     */
    public WordScorer getWordScorer() {
        return wordScorer;
    }
}

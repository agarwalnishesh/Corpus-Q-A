package com.corpusqna;

import com.corpusqna.loader.CorpusLoader;
import com.corpusqna.model.Corpus;
import com.corpusqna.model.Paragraph;
import com.corpusqna.search.SearchEngine;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test class for SearchEngine functionality
 */
public class SearchEngineTest {
    
    private SearchEngine searchEngine;
    private Corpus corpus;
    
    @Before
    public void setUp() {
        // Create sample corpus
        corpus = CorpusLoader.createSampleCorpus();
        
        // Create sample general word frequency
        Map<String, Integer> generalWordFrequency = new HashMap<>();
        generalWordFrequency.put("the", 1000000);
        generalWordFrequency.put("gandhi", 1000);
        generalWordFrequency.put("india", 5000);
        generalWordFrequency.put("partition", 500);
        generalWordFrequency.put("independence", 2000);
        
        searchEngine = new SearchEngine(corpus, generalWordFrequency);
    }
    
    @Test
    public void testGetTopKParagraphs() {
        String query = "Gandhi partition India";
        List<Paragraph> results = searchEngine.getTopKParagraphs(query, 3);
        
        assertNotNull("Results should not be null", results);
        assertTrue("Should return some results", results.size() > 0);
        assertTrue("Should not return more than requested", results.size() <= 3);
        
        // Check that results are sorted by score (descending)
        for (int i = 1; i < results.size(); i++) {
            assertTrue("Results should be sorted by score", 
                      results.get(i-1).getScore() >= results.get(i).getScore());
        }
    }
    
    @Test
    public void testEmptyQuery() {
        String query = "";
        List<Paragraph> results = searchEngine.getTopKParagraphs(query, 3);
        
        assertNotNull("Results should not be null", results);
        assertEquals("Empty query should return no results", 0, results.size());
    }
    
    @Test
    public void testStopWordsFiltering() {
        String query = "the and of in";
        List<Paragraph> results = searchEngine.getTopKParagraphs(query, 3);
        
        // Stop words should be filtered out, so no results expected
        assertEquals("Stop words should be filtered out", 0, results.size());
    }
    
    @Test
    public void testCorpusStats() {
        Map<String, Object> stats = searchEngine.getCorpusStats();
        
        assertNotNull("Stats should not be null", stats);
        assertEquals("Corpus name should match", "Sample Corpus", stats.get("name"));
        assertEquals("Should have 1 book", 1, stats.get("totalBooks"));
        assertTrue("Should have paragraphs", (Integer) stats.get("totalParagraphs") > 0);
        assertTrue("Should have unique words", (Integer) stats.get("uniqueWords") > 0);
    }
}

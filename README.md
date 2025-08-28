# Corpus Q&A System

A Java-based system for querying large corpuses using Large Language Models (LLMs). This project implements the algorithm described in the assignment for finding top-k relevant paragraphs and integrating with LLMs for intelligent question answering.

## Features

### Part 1: Search Results Ranking (50 Marks)
- **Top-k Paragraph Retrieval**: Implements the specified algorithm for finding the most relevant paragraphs
- **Word Scoring**: Calculates word importance using the formula: `s(w) = (frequency(w) in specific corpus + 1) / (frequency(w) in general corpus + 1)`
- **Paragraph Scoring**: Scores paragraphs using weighted sum of query word scores
- **Stop Word Filtering**: Automatically filters out common words that don't add semantic value
- **Efficient Search**: Optimized search mechanism for large corpuses

### Part 2: Querying the LLM (50 Marks)
- **LLM Integration**: Built-in support for ChatGPT and other LLMs via API
- **Context Building**: Intelligently builds context from top-k paragraphs
- **Prompt Engineering**: Optimized prompts for better LLM responses
- **Multiple LLM Support**: Framework for using different LLM providers

## Project Structure

```
src/
├── main/java/com/corpusqna/
│   ├── model/           # Data models (Corpus, Book, Paragraph)
│   ├── search/          # Search engine implementation
│   ├── scoring/         # Word and paragraph scoring algorithms
│   ├── loader/          # Corpus loading utilities
│   ├── llm/             # LLM integration
│   └── Main.java        # Main application
├── test/java/com/corpusqna/
│   └── SearchEngineTest.java
└── resources/            # Configuration and data files
```

## Requirements

- Java 11 or higher
- Maven 3.6+
- OpenAI API key (for ChatGPT integration)

## Dependencies

- Apache Commons CSV: For parsing word frequency data
- Jackson: For JSON processing
- Apache HttpClient: For HTTP API calls
- JUnit: For testing

## Installation

1. Clone the repository:
```bash
git clone https://github.com/agarwalnishesh/Corpus-Q-A.git
cd Corpus-Q-A
```

2. Build the project:
```bash
mvn clean compile
```

3. Run tests:
```bash
mvn test
```

4. Run the application:
```bash
mvn exec:java -Dexec.mainClass="com.corpusqna.Main"
```

## Usage

### Basic Usage

```java
// Load corpus
Corpus corpus = CorpusLoader.createSampleCorpus();

// Load general word frequency data
Map<String, Integer> generalWordFrequency = loadGeneralWordFrequency("word_frequency.csv");

// Initialize search engine
SearchEngine searchEngine = new SearchEngine(corpus, generalWordFrequency);

// Search for top-k paragraphs
List<Paragraph> topParagraphs = searchEngine.getTopKParagraphs("Gandhi partition India", 5);

// Query LLM
LLMQueryEngine llmEngine = new LLMQueryEngine("your-api-key");
String answer = llmEngine.queryLLM("What were Gandhi's views on partition?", topParagraphs);
```

### Loading Your Own Corpus

```java
// Load from directory containing .txt files
Corpus corpus = CorpusLoader.loadCorpusFromDirectory("Gandhi Works", "/path/to/books/");

// Load word frequency data
Map<String, Integer> wordFreq = CorpusLoader.loadGeneralWordFrequency("word_frequency.csv");
```

## Algorithm Details

### Word Scoring Formula
```
s(w) = (frequency(w) in specific corpus + 1) / (frequency(w) in general corpus + 1)
```

### Paragraph Scoring Formula
```
score(p) = Σ(fp(wi) * s(wi))
```
Where:
- `fp(wi)` is the frequency of word `wi` in paragraph `p`
- `s(wi)` is the score of word `wi`

### Search Process
1. Preprocess query (tokenize, remove punctuation)
2. Filter out stop words
3. Find paragraphs containing query words
4. Calculate paragraph scores using the formula above
5. Sort by score and return top-k results

## Configuration

### LLM Configuration
Set your OpenAI API key in the `LLMQueryEngine` constructor:
```java
LLMQueryEngine llmEngine = new LLMQueryEngine("sk-your-api-key-here");
```

### Stop Words
Customize stop words in `SearchEngine.initializeStopWords()` method.

## Testing

Run the test suite:
```bash
mvn test
```

The tests verify:
- Top-k paragraph retrieval
- Word and paragraph scoring
- Stop word filtering
- Corpus statistics

## Performance Considerations

- **Memory**: Large corpuses may require significant memory
- **Search Time**: Linear search through paragraphs (can be optimized with indexing)
- **API Calls**: LLM queries have rate limits and costs

## Future Improvements

- **Indexing**: Implement inverted index for faster search
- **Caching**: Cache LLM responses for repeated queries
- **Multiple LLMs**: Support for different LLM providers
- **Advanced Ranking**: Implement more sophisticated ranking algorithms
- **Web Interface**: Add web-based query interface

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is part of an academic assignment and is provided for educational purposes.

## Contact

For questions or issues, please contact the project maintainers or create an issue on GitHub.

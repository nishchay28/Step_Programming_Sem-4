import java.util.*;

public class Week__1_2 {
    // n-gram size (e.g., 5 words)
    private static final int N_GRAM_SIZE = 5;

    // n-gram -> set of document IDs
    private Map<String, Set<String>> nGramIndex = new HashMap<>();

    // Store documents for analysis
    private Map<String, String> documents = new HashMap<>();

    // Add a document to the system
    public void addDocument(String docId, String content) {
        documents.put(docId, content);
        List<String> nGrams = extractNGrams(content);
        for (String nGram : nGrams) {
            nGramIndex.computeIfAbsent(nGram, k -> new HashSet<>()).add(docId);
        }
    }

    // Extract n-grams from text
    private List<String> extractNGrams(String text) {
        String[] words = text.split("\\s+");
        List<String> nGrams = new ArrayList<>();
        for (int i = 0; i <= words.length - N_GRAM_SIZE; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N_GRAM_SIZE; j++) {
                sb.append(words[i + j]).append(" ");
            }
            nGrams.add(sb.toString().trim());
        }
        return nGrams;
    }

    // Analyze a document against existing ones
    public void analyzeDocument(String docId) {
        String content = documents.get(docId);
        if (content == null) {
            System.out.println("Document not found.");
            return;
        }

        List<String> nGrams = extractNGrams(content);
        Map<String, Integer> matchCount = new HashMap<>();

        for (String nGram : nGrams) {
            if (nGramIndex.containsKey(nGram)) {
                for (String otherDoc : nGramIndex.get(nGram)) {
                    if (!otherDoc.equals(docId)) {
                        matchCount.put(otherDoc, matchCount.getOrDefault(otherDoc, 0) + 1);
                    }
                }
            }
        }

        System.out.println("→ Extracted " + nGrams.size() + " n-grams");
        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {
            int matches = entry.getValue();
            double similarity = (matches * 100.0) / nGrams.size();
            System.out.println("→ Found " + matches + " matching n-grams with \"" + entry.getKey() + "\"");
            System.out.printf("→ Similarity: %.1f%% %s%n", similarity,
                    similarity > 50 ? "(PLAGIARISM DETECTED)" : (similarity > 10 ? "(suspicious)" : ""));
        }
    }

    // Demo
    public static void main(String[] args) {
        Week__1_2 system = new Week__1_2();

        // Add sample documents
        system.addDocument("essay_089.txt", "This is a sample essay with some unique content.");
        system.addDocument("essay_092.txt", "This essay contains a lot of repeated words and similar phrases.");
        system.addDocument("essay_123.txt", "This essay contains a lot of repeated words and similar phrases. It is suspicious.");

        // Analyze plagiarism
        system.analyzeDocument("essay_123.txt");
    }
}

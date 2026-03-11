import java.util.*;

public class Week__1_2 {
    // Trie Node
    static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isEndOfWord;
        int frequency; // frequency of query
    }

    private TrieNode root = new TrieNode();
    private Map<String, Integer> globalFrequency = new HashMap<>();

    // Insert query into Trie
    public void insert(String query, int freq) {
        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node = node.children.computeIfAbsent(c, k -> new TrieNode());
        }
        node.isEndOfWord = true;
        node.frequency += freq;
        globalFrequency.put(query, globalFrequency.getOrDefault(query, 0) + freq);
    }

    // Update frequency when a query is searched
    public void updateFrequency(String query) {
        insert(query, 1);
        System.out.println("Frequency of \"" + query + "\" → " + globalFrequency.get(query));
    }

    // Get top 10 suggestions for a prefix
    public List<String> search(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);
            if (node == null) return Collections.emptyList();
        }

        List<String> results = new ArrayList<>();
        dfs(node, new StringBuilder(prefix), results);

        // Sort by frequency (descending)
        results.sort((a, b) -> globalFrequency.get(b) - globalFrequency.get(a));

        return results.subList(0, Math.min(10, results.size()));
    }

    // DFS to collect words
    private void dfs(TrieNode node, StringBuilder prefix, List<String> results) {
        if (node.isEndOfWord) {
            results.add(prefix.toString());
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            prefix.append(entry.getKey());
            dfs(entry.getValue(), prefix, results);
            prefix.deleteCharAt(prefix.length() - 1);
        }
    }

    // Demo
    public static void main(String[] args) {
        Week__1_2 system = new Week__1_2();

        // Insert queries with frequencies
        system.insert("java tutorial", 1234567);
        system.insert("javascript", 987654);
        system.insert("java download", 456789);
        system.insert("java 21 features", 100);

        // Autocomplete search
        System.out.println("search(\"jav\") →");
        for (String suggestion : system.search("jav")) {
            System.out.println(suggestion + " (" + system.globalFrequency.get(suggestion) + " searches)");
        }

        // Update frequency
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
    }
}

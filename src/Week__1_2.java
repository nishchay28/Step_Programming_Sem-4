import java.util.*;

public class Week__1_2 {
    // username -> userId mapping
    private Map<String, Integer> userMap = new HashMap<>();
    // username -> attempt frequency
    private Map<String, Integer> attemptFrequency = new HashMap<>();

    // Check if username is available
    public boolean checkAvailability(String username) {
        attemptFrequency.put(username, attemptFrequency.getOrDefault(username, 0) + 1);
        return !userMap.containsKey(username);
    }

    // Register a new user
    public void register(String username, int userId) {
        if (!userMap.containsKey(username)) {
            userMap.put(username, userId);
        }
    }

    // Suggest alternatives if username is taken
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        if (userMap.containsKey(username)) {
            suggestions.add(username + "1");
            suggestions.add(username + "2");
            suggestions.add(username.replace("_", "."));
        }
        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {
        String mostAttempted = null;
        int maxAttempts = 0;
        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }
        return mostAttempted;
    }

    // Demo
    public static void main(String[] args) {
        Week__1_2 system = new Week__1_2();

        // Register some users
        system.register("john_doe", 1);
        system.register("admin", 2);

        // Check availability
        System.out.println(system.checkAvailability("john_doe"));   // false
        System.out.println(system.checkAvailability("jane_smith")); // true

        // Suggest alternatives
        System.out.println(system.suggestAlternatives("john_doe")); // [john_doe1, john_doe2, john.doe]

        // Track attempts
        for (int i = 0; i < 10543; i++) {
            system.checkAvailability("admin");
        }
        System.out.println(system.getMostAttempted()); // admin
    }
}
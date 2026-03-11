import java.util.*;

public class Week__1_2 {
    // Video data class
    static class VideoData {
        String videoId;
        String content; // simplified representation
        VideoData(String videoId, String content) {
            this.videoId = videoId;
            this.content = content;
        }
    }

    // LRU cache using LinkedHashMap
    static class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private final int capacity;
        LRUCache(int capacity) {
            super(capacity, 0.75f, true); // access-order
            this.capacity = capacity;
        }
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }
    }

    // Cache levels
    private LRUCache<String, VideoData> L1 = new LRUCache<>(10_000); // memory
    private LRUCache<String, VideoData> L2 = new LRUCache<>(100_000); // SSD
    private Map<String, VideoData> L3 = new HashMap<>(); // database

    // Access counters
    private Map<String, Integer> accessCount = new HashMap<>();

    // Stats
    private int L1Hits = 0, L2Hits = 0, L3Hits = 0, totalRequests = 0;

    // Add video to database
    public void addToDatabase(String videoId, String content) {
        L3.put(videoId, new VideoData(videoId, content));
    }

    // Get video
    public String getVideo(String videoId) {
        totalRequests++;
        // L1 check
        if (L1.containsKey(videoId)) {
            L1Hits++;
            return "L1 Cache HIT (0.5ms) → " + L1.get(videoId).content;
        }
        // L2 check
        if (L2.containsKey(videoId)) {
            L2Hits++;
            VideoData data = L2.get(videoId);
            promoteToL1(videoId, data);
            return "L1 Cache MISS (0.5ms)\nL2 Cache HIT (5ms)\nPromoted to L1 → " + data.content;
        }
        // L3 check
        if (L3.containsKey(videoId)) {
            L3Hits++;
            VideoData data = L3.get(videoId);
            addToL2(videoId, data);
            return "L1 Cache MISS\nL2 Cache MISS\nL3 Database HIT (150ms)\nAdded to L2 → " + data.content;
        }
        return "Video not found!";
    }

    // Promote from L2 to L1
    private void promoteToL1(String videoId, VideoData data) {
        accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);
        if (accessCount.get(videoId) > 5) { // threshold
            L1.put(videoId, data);
        }
    }

    // Add to L2
    private void addToL2(String videoId, VideoData data) {
        L2.put(videoId, data);
        accessCount.put(videoId, 1);
    }

    // Invalidate cache when content updates
    public void invalidate(String videoId) {
        L1.remove(videoId);
        L2.remove(videoId);
        L3.remove(videoId);
        accessCount.remove(videoId);
    }

    // Statistics
    public String getStatistics() {
        double L1Rate = (L1Hits * 100.0) / totalRequests;
        double L2Rate = (L2Hits * 100.0) / totalRequests;
        double L3Rate = (L3Hits * 100.0) / totalRequests;
        double overallRate = L1Rate + L2Rate + L3Rate;

        return "L1: Hit Rate " + String.format("%.1f", L1Rate) + "%, Avg Time: 0.5ms\n" +
                "L2: Hit Rate " + String.format("%.1f", L2Rate) + "%, Avg Time: 5ms\n" +
                "L3: Hit Rate " + String.format("%.1f", L3Rate) + "%, Avg Time: 150ms\n" +
                "Overall: Hit Rate " + String.format("%.1f", overallRate) + "%";
    }

    // Demo
    public static void main(String[] args) {
        Week__1_2 system = new Week__1_2();

        // Add videos to database
        system.addToDatabase("video_123", "Breaking News Clip");
        system.addToDatabase("video_999", "Movie Trailer");

        // First request
        System.out.println(system.getVideo("video_123"));
        // Second request (now in L1)
        System.out.println(system.getVideo("video_123"));
        // Request another video
        System.out.println(system.getVideo("video_999"));

        // Stats
        System.out.println(system.getStatistics());
    }
}

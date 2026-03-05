import java.util.*;

public class Week__1_2 {
    // Entry class for DNS cache
    static class DNSEntry {
        String domain;
        String ipAddress;
        long expiryTime; // in ms

        DNSEntry(String domain, String ipAddress, int ttlSeconds) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.expiryTime = System.currentTimeMillis() + ttlSeconds * 1000;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    // LRU cache using LinkedHashMap
    private final int MAX_CACHE_SIZE = 5; // demo size
    private Map<String, DNSEntry> cache = new LinkedHashMap<>(16, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
            return size() > MAX_CACHE_SIZE;
        }
    };

    private int hits = 0;
    private int misses = 0;

    // Resolve domain
    public String resolve(String domain) {
        DNSEntry entry = cache.get(domain);

        if (entry != null && !entry.isExpired()) {
            hits++;
            return "Cache HIT → " + entry.ipAddress;
        } else {
            misses++;
            // Simulate upstream DNS query
            String ip = queryUpstream(domain);
            cache.put(domain, new DNSEntry(domain, ip, 5)); // TTL = 5s demo
            return "Cache MISS → Query upstream → " + ip;
        }
    }

    // Simulated upstream DNS query
    private String queryUpstream(String domain) {
        // Just generate a fake IP for demo
        return "172.217." + new Random().nextInt(255) + "." + new Random().nextInt(255);
    }

    // Cache stats
    public String getCacheStats() {
        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);
        return "Hit Rate: " + hitRate + "%, Hits=" + hits + ", Misses=" + misses;
    }

    // Demo
    public static void main(String[] args) throws InterruptedException {
        Week__1_2 dnsCache = new Week__1_2();

        System.out.println(dnsCache.resolve("google.com")); // MISS
        System.out.println(dnsCache.resolve("google.com")); // HIT

        Thread.sleep(6000); // wait > TTL
        System.out.println(dnsCache.resolve("google.com")); // EXPIRED → MISS

        System.out.println(dnsCache.resolve("yahoo.com"));  // MISS
        System.out.println(dnsCache.resolve("bing.com"));   // MISS
        System.out.println(dnsCache.resolve("duckduckgo.com")); // MISS
        System.out.println(dnsCache.resolve("example.com"));    // MISS
        System.out.println(dnsCache.resolve("github.com"));     // MISS → triggers LRU eviction

        System.out.println(dnsCache.getCacheStats());
    }
}

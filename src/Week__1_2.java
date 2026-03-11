import java.util.*;

public class Week__1_2 {
    // Transaction class
    static class Transaction {
        int id;
        int amount;
        String merchant;
        String account;
        long timestamp; // in ms

        Transaction(int id, int amount, String merchant, String account, long timestamp) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.account = account;
            this.timestamp = timestamp;
        }
    }

    private List<Transaction> transactions = new ArrayList<>();

    // Add transaction
    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    // Classic Two-Sum
    public List<String> findTwoSum(int target) {
        Map<Integer, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add("(" + map.get(complement).id + ", " + t.id + ")");
            }
            map.put(t.amount, t);
        }
        return result;
    }

    // Two-Sum with time window (1 hour)
    public List<String> findTwoSumWithTime(int target) {
        List<String> result = new ArrayList<>();
        Map<Integer, List<Transaction>> map = new HashMap<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                for (Transaction other : map.get(complement)) {
                    if (Math.abs(t.timestamp - other.timestamp) <= 3600_000) {
                        result.add("(" + other.id + ", " + t.id + ")");
                    }
                }
            }
            map.computeIfAbsent(t.amount, k -> new ArrayList<>()).add(t);
        }
        return result;
    }

    // K-Sum (recursive)
    public List<List<Integer>> findKSum(int k, int target) {
        List<List<Integer>> result = new ArrayList<>();
        backtrack(transactions, k, target, 0, new ArrayList<>(), result);
        return result;
    }

    private void backtrack(List<Transaction> txs, int k, int target, int start,
                           List<Integer> current, List<List<Integer>> result) {
        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }
        if (k == 0 || target < 0) return;

        for (int i = start; i < txs.size(); i++) {
            current.add(txs.get(i).id);
            backtrack(txs, k - 1, target - txs.get(i).amount, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    // Duplicate detection
    public List<String> detectDuplicates() {
        Map<String, Map<Integer, Set<String>>> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {
            map.computeIfAbsent(t.merchant, k -> new HashMap<>())
                    .computeIfAbsent(t.amount, k -> new HashSet<>())
                    .add(t.account);
        }

        for (Map.Entry<String, Map<Integer, Set<String>>> merchantEntry : map.entrySet()) {
            for (Map.Entry<Integer, Set<String>> amountEntry : merchantEntry.getValue().entrySet()) {
                if (amountEntry.getValue().size() > 1) {
                    result.add("{amount:" + amountEntry.getKey() +
                            ", merchant:" + merchantEntry.getKey() +
                            ", accounts:" + amountEntry.getValue() + "}");
                }
            }
        }
        return result;
    }

    // Demo
    public static void main(String[] args) {
        Week__1_2 system = new Week__1_2();

        system.addTransaction(new Transaction(1, 500, "Store A", "acc1", 10_000));
        system.addTransaction(new Transaction(2, 300, "Store B", "acc2", 15_000));
        system.addTransaction(new Transaction(3, 200, "Store C", "acc3", 30_000));
        system.addTransaction(new Transaction(4, 500, "Store A", "acc2", 40_000));

        System.out.println("findTwoSum(500) → " + system.findTwoSum(500));
        System.out.println("findTwoSumWithTime(500) → " + system.findTwoSumWithTime(500));
        System.out.println("findKSum(3, 1000) → " + system.findKSum(3, 1000));
        System.out.println("detectDuplicates() → " + system.detectDuplicates());
    }
}

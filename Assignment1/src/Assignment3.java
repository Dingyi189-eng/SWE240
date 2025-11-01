import java.io.*;
import java.util.*;

class HashTable {
    private List<List<String>> table;
    private int capacity;
    private int count;

    public HashTable(int capacity) {
        this.capacity = capacity;
        table = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            table.add(new LinkedList<>());
        }
        count = 0;
    }

    private int hash(String key) {
        int hash = 0;
        for (char c : key.toCharArray()) {
            hash = (31 * hash + c) % capacity;
        }
        return Math.abs(hash);
    }

    public void insert(String key) {
        int index = hash(key);
        List<String> bucket = table.get(index);
        if (!bucket.contains(key)) {
            bucket.add(key);
            count++;
        }
    }

    public boolean remove(String key) {
        int index = hash(key);
        List<String> bucket = table.get(index);
        if (bucket.remove(key)) {
            count--;
            return true;
        }
        return false;
    }

    public boolean contains(String key) {
        int index = hash(key);
        return table.get(index).contains(key);
    }

    public int size() {
        return count;
    }
}

public class Assignment3 {
    public static void main(String[] args) {
        // task 1
        HashTable table = new HashTable(10);

        table.insert("apple");
        table.insert("banana");
        table.insert("orange");
        table.insert("orange"); // duplicate insert

        System.out.println("Size after insertion: " + table.size());
        System.out.println("Contains 'apple'? " + table.contains("apple"));
        System.out.println("Contains 'pplae'? " + table.contains("pplae"));

        table.remove("banana");
        System.out.println("Size after removing 'banana': " + table.size());
        System.out.println("Contains 'banana'? " + table.contains("banana"));

        // task 2
        HashTable anagramTable = new HashTable(20000);
        String filePath = "pride-and-prejudice.txt";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] words = line.split("[^a-zA-Z0-9]+");
                for (String word : words) {
                    if (word.isEmpty()) continue;
                    char[] chars = word.toLowerCase().toCharArray();
                    Arrays.sort(chars);
                    String sortedWord = new String(chars);
                    anagramTable.insert(sortedWord);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }

        System.out.println("Number of unique anagram roots: " + anagramTable.size());
    }
}

import java.util.*;

class Bank {
    // Node class for linked list
    static class Node {
        int id;
        String name;
        String address;
        double balance;
        Node next;
        String ssn;

        Node(int id, String name, String address, double balance, String ssn) {
            this.id = id;
            this.name = name;
            this.address = address;
            this.balance = balance;
            this.ssn = ssn;
            this.next = null;
        }
    }

    private Node head;
    private int nextId;
    private TreeSet<Integer> freeIds; // To keep track of freed IDs
    private String bankName;

    public Node getHead() {
        return head;
    }

    // Constructor
    public Bank(String bankName) {
        this.head = null;
        this.nextId = 1;
        this.freeIds = new TreeSet<>();
        this.bankName = bankName;
    }

    public Bank() {
        this("Bank of Orange County");
    }

    // Allocate the lowest available ID
    private int allocatedId() {
        if (!freeIds.isEmpty()) {
            return freeIds.pollFirst();
        } else {
            int id = nextId;
            nextId++;
            return id;
        }
    }

    // Find node by ID
    private Node findNodeById(int id) {
        Node current = head;
        while (current != null) {
            if (current.id == id) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    // Returns an array with previous node and current node
    private Node[] findPrevandNode(int id) {
        Node prev = null;
        Node current = head;
        while (current != null) {
            if (current.id == id) {
                return new Node[]{prev, current};
            }
            prev = current;
            current = current.next;
        }
        return new Node[]{null, null};
    }

    // Insert node in sorted order by ID
    private void insertNodeSorted(Node node) {
        if (head == null || node.id < head.id) {
            node.next = head;
            head = node;
            return;
        }
        Node prev = null;
        Node current = head;
        while (current != null && current.id < node.id) {
            prev = current;
            current = current.next;
        }
        prev.next = node;
        node.next = current;
    }

    // Check if a user ID exists
    private boolean containsId(int id) {
        return findNodeById(id) != null;
    }

    // Add a new user
    public int addUser(String name, String address, double initialBalance, String ssn) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        int id = allocatedId();
        Node newNode = new Node(id, name, address, initialBalance, ssn);
        insertNodeSorted(newNode);
        return id;
    }

    // Delete a user by ID
    public boolean deleteUser(int id) {
        Node[] nodes = findPrevandNode(id);
        Node prev = nodes[0];
        Node current = nodes[1];
        if (current == null) {
            System.out.println("User ID " + id + " does not exist.");
            return false;
        }
        if (prev == null) {
            head = current.next;
        } else {
            prev.next = current.next;
        }
        freeIds.add(id);
        return true;
    }

    // Transfer from one user to another
    public boolean payUsertoUser(int fromId, int toId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        Node fromNode = findNodeById(fromId);
        Node toNode = findNodeById(toId);
        if (fromNode == null || toNode == null) {
            return false;
        }
        if (fromNode.balance < amount) {
            return false;
        }
        fromNode.balance -= amount;
        toNode.balance += amount;
        return true;
    }

    // Get median ID
    public Float getMedianID() {
        if (head == null) {
            return null;
        }
        Node slow = head;
        Node fast = head;
        Node prevSlow = null;
        while (fast != null && fast.next != null) {
            prevSlow = slow;
            slow = slow.next;
            fast = fast.next.next;
        }
        if (fast == null) {
            return (slow.id + prevSlow.id) / 2.0f; //return average of two middle IDs
        } else {
            return (float) slow.id; //return middle ID
        }
    }

    // Merge two accounts if they belong to the same person
    public boolean mergeAccounts(int id1, int id2) {
        if (id1 == id2) {
            return false;
        }
        Node node1 = findNodeById(id1);
        Node node2 = findNodeById(id2);
        if (node1 == null || node2 == null) {
            System.out.println("One or both IDs do not exist.");
            return false;
        }
        if (!node1.name.equals(node2.name) || !node1.ssn.equals(node2.ssn) || !node1.address.equals(node2.address)) {
            System.out.println("Accounts do not belong to the same person.");
            return false;
        }
        Node keepNode, deleteNode;
        if (node1.id > node2.id) {
            keepNode = node2;
            deleteNode = node1;
        } else {
            keepNode = node1;
            deleteNode = node2;
        }
        keepNode.balance += deleteNode.balance;
        deleteUser(deleteNode.id);
        System.out.println("Accounts merged successfully.");
        return true;
    }

    // Merge two banks
    public static Bank mergeBank(Bank bank1, Bank bank2) {
        Bank mergedBank = new Bank("Merged Bank of Orange County");
        Node current1 = bank1.head;
        Node current2 = bank2.head;
        // Merge the two linked lists
        while (current1 != null || current2 != null) {
            if (current1 != null && (current2 == null || current1.id < current2.id)) {
                Node newNode = new Node(current1.id, current1.name, current1.address, current1.balance, current1.ssn);
                if (mergedBank.containsId(newNode.id)) {
                    newNode.id = mergedBank.allocatedId();
                } else {
                    if (newNode.id >= mergedBank.nextId) {
                        mergedBank.nextId = newNode.id + 1;
                    }
                }
                mergedBank.insertNodeSorted(newNode);
                current1 = current1.next;
            } else if (current2 != null && (current1 == null || current2.id < current1.id)) {
                Node newNode = new Node(current2.id, current2.name, current2.address, current2.balance, current2.ssn);
                if (mergedBank.containsId(newNode.id)) {
                    newNode.id = mergedBank.allocatedId();
                } else {
                    if (newNode.id >= mergedBank.nextId) {
                        mergedBank.nextId = newNode.id + 1;
                    }
                }
                mergedBank.insertNodeSorted(newNode);
                current2 = current2.next;
            } else {
                Node newNode1 = new Node(current1.id, current1.name, current1.address, current1.balance, current1.ssn);
                if (mergedBank.containsId(newNode1.id)) {
                    newNode1.id = mergedBank.allocatedId();
                } else {
                    if (newNode1.id >= mergedBank.nextId) {
                        mergedBank.nextId = newNode1.id + 1;
                    }
                }
                mergedBank.insertNodeSorted(newNode1);
                current1 = current1.next;
                Node newNode2 = new Node(current2.id, current2.name, current2.address, current2.balance, current2.ssn);
                if (mergedBank.containsId(newNode2.id)) {
                    newNode2.id = mergedBank.allocatedId();
                } else {
                    if (newNode2.id >= mergedBank.nextId) {
                        mergedBank.nextId = newNode2.id + 1;
                    }
                }
                mergedBank.insertNodeSorted(newNode2);
                current2 = current2.next;
            }
        }
        return mergedBank;
    }
}

// test class
public class Assignment1 {
    public static void main(String[] args) {
        Bank bankOC = new Bank("Bank of Orange County");
        Bank bankLA = new Bank("Bank of Los Angeles");

        int id1 = bankOC.addUser("Alice", "123 Main St", 1000, "111-11-1111");
        int id2 = bankOC.addUser("Bob", "456 Elm St", 500, "222-22-2222");
        bankOC.payUsertoUser(id1, id2, 100); // Example transfer
        bankOC.deleteUser(id2);

        int id3 = bankOC.addUser("Alice", "123 Main St", 200, "111-11-1111");
        int id4 = bankOC.addUser("Alice1", "123 Main St", 200, "111-11-1111");
        System.out.println("Median ID in Bank of Orange County: " + bankOC.getMedianID());
        bankOC.mergeAccounts(id1, id4); // Should not merge
        bankOC.mergeAccounts(id1, id3);
        
        bankLA.addUser("David", "321 Pine St", 700, "444-44-4444");
        Bank mergedBank = Bank.mergeBank(bankOC, bankLA);

        Bank.Node current = mergedBank.getHead();
        while (current != null) {
            System.out.println(current.id + " " + current.name + " " + current.balance);
            current = current.next;
        }
    }
}


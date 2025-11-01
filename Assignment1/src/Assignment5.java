import java.util.*;

// Node class for the binary tree
class Node {
    int data;
    Node left;
    Node right;

    Node(int data) {
        this.data = data;
        this.left = null;
        this.right = null;
    }
}

// HeapBuilder class
class HeapBuilder {

    // Create Min-Heap from a list of integers
    public Node createMinHeap(List<Integer> values) {
        if (values == null || values.isEmpty()) return null;

        // Use PriorityQueue as min-heap
        PriorityQueue<Integer> minHeap = new PriorityQueue<>(values);

        return buildHeapFromQueue(minHeap);
    }

    // Create Max-Heap from a list of integers
    public Node createMaxHeap(List<Integer> values) {
        if (values == null || values.isEmpty()) return null;

        // Use PriorityQueue with reverse order as max-heap
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
        maxHeap.addAll(values);

        return buildHeapFromQueue(maxHeap);
    }
 
    // Helper to build a binary tree from a priority queue (level order)
    private Node buildHeapFromQueue(PriorityQueue<Integer> heap) {
        if (heap.isEmpty()) return null;

        Queue<Node> queue = new LinkedList<>();
        Node root = new Node(heap.poll());
        queue.offer(root); // record the order

        while (!heap.isEmpty()) {
            Node parent = queue.poll();

            // Left child
            if (!heap.isEmpty()) {
                Node leftChild = new Node(heap.poll());
                parent.left = leftChild;
                queue.offer(leftChild);
            }

            // Right child
            if (!heap.isEmpty()) {
                Node rightChild = new Node(heap.poll());
                parent.right = rightChild;
                queue.offer(rightChild);
            }
        }
        return root;
    }

    // Helper to print tree in level order
    public void printLevelOrder(Node root) {
        if (root == null) return;

        Queue<Node> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            Node node = queue.poll();
            System.out.print(node.data + " ");
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        System.out.println();
    }
}

// BST class
class BST {
    Node root;

    BST() {
        root = null;
    }

    public void insert(int data) {
        root = insertRec(root, data);
    }

    // insert node into BST
    private Node insertRec(Node root, int data) {
        if (root == null) return new Node(data);
        if (data < root.data) root.left = insertRec(root.left, data);
        else root.right = insertRec(root.right, data);
        return root;
    }
}

// BSTToHeapTransformer class
class BSTToHeapTransformer {

    // Convert BST to Min-Heap (inorder -> level order)
    public Node bstToMinHeap(BST bst) {
        List<Integer> sorted = new ArrayList<>();
        inorder(bst.root, sorted);

        HeapBuilder builder = new HeapBuilder();
        return builder.createMinHeap(sorted);
    }

    // Convert BST to Max-Heap (inorder -> reverse level order)
    public Node bstToMaxHeap(BST bst) {
        List<Integer> sorted = new ArrayList<>();
        inorder(bst.root, sorted);
        Collections.reverse(sorted);

        HeapBuilder builder = new HeapBuilder();
        return builder.createMaxHeap(sorted);
    }

    private void inorder(Node root, List<Integer> list) {
        if (root == null) return;
        inorder(root.left, list);
        list.add(root.data);
        inorder(root.right, list);
    }
}

// Test class
public class Assignment5 {
    public static void main(String[] args) {
        // Test HeapBuilder
        HeapBuilder hb = new HeapBuilder();
        List<Integer> values = Arrays.asList(5, 3, 8, 1, 6, 9);
        Node minRoot = hb.createMinHeap(values);
        Node maxRoot = hb.createMaxHeap(values);

        System.out.println("Min-Heap (level order):");
        hb.printLevelOrder(minRoot);

        System.out.println("Max-Heap (level order):");
        hb.printLevelOrder(maxRoot);

        // Test BSTToHeapTransformer
        BST bst = new BST();
        bst.insert(5);
        bst.insert(3);
        bst.insert(8);
        bst.insert(1);
        bst.insert(6);
        bst.insert(9);

        BSTToHeapTransformer transformer = new BSTToHeapTransformer();
        Node minHeapFromBST = transformer.bstToMinHeap(bst);
        Node maxHeapFromBST = transformer.bstToMaxHeap(bst);

        System.out.println("Min-Heap from BST (level order):");
        hb.printLevelOrder(minHeapFromBST);

        System.out.println("Max-Heap from BST (level order):");
        hb.printLevelOrder(maxHeapFromBST);
    }
}

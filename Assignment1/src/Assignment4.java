import java.io.*;
import java.util.*;

// Student class to hold student data
class Student {
    String number;
    String lastName;
    String department; 
    String program;
    char year;
 
    Student(String number, String lastName, String department, String program, char year) {
        this.number = number.trim();
        this.lastName = lastName.trim();
        this.department = department.trim();
        this.program = program.trim();
        this.year = year;
    }

    @Override
    public String toString() {
        return number + " " + lastName + " " + department + " " + program + " " + year;
    }
}

// BST Node
class Node {
    Student data;
    Node left;
    Node right;

    Node(Student data) {
        this.data = data;
        this.left = null;
        this.right = null;
    }
}

// Binary Search Tree
class BST {
    Node root;

    // Insert a student
    public void insert(Student student) {
        root = insertRec(root, student);
    }

    private Node insertRec(Node root, Student student) {
        if (root == null) return new Node(student);

        int cmp = student.lastName.compareToIgnoreCase(root.data.lastName);
        if (cmp < 0)
            root.left = insertRec(root.left, student);
        else if (cmp > 0)
            root.right = insertRec(root.right, student); // if equal, ignore (unique last names)
        return root;
    }

    // Delete a student by last name
    public Node delete(Node root, String lastName) {
        if (root == null) return null;

        int cmp = lastName.compareToIgnoreCase(root.data.lastName);
        if (cmp < 0) root.left = delete(root.left, lastName);
        else if (cmp > 0) root.right = delete(root.right, lastName);
        else {
            // Node to delete found
            if (root.left == null) return root.right;
            else if (root.right == null) return root.left;

            // Node has two children: replace with inorder successor
            root.data = minValue(root.right);
            root.right = delete(root.right, root.data.lastName);
        }
        return root;
    }

    private Student minValue(Node root) {
        Student minv = root.data;
        while (root.left != null) {
            root = root.left;
            minv = root.data;
        }
        return minv;
    }
 
    // In-order traversal (recursive)
    public void inorderTraversal(Node root, List<Student> result) {
        if (root == null) return; 
        inorderTraversal(root.left, result);
        result.add(root.data);
        inorderTraversal(root.right, result);
    }

    // Level-order traversal (breadth-first)
    public void levelOrderTraversal(Node root, List<Student> result) {
        if (root == null) return;
        Queue<Node> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            result.add(current.data);
            if (current.left != null) queue.offer(current.left);
            if (current.right != null) queue.offer(current.right);
        }
    }
}

// Main class
public class Assignment4 {
    public static void main(String[] args) {
        BST tree = new BST();

        try (BufferedReader br = new BufferedReader(new FileReader("tree-input.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.length() < 42) continue; // skip invalid lines
 
                char op = line.charAt(0);
                String number = line.substring(1, 8);
                String lastName = line.substring(8, 33);
                String department = line.substring(33, 37);
                String program = line.substring(37, 41);
                char year = line.charAt(41);

                Student student = new Student(number, lastName, department, program, year);

                if (op == 'I') {
                    tree.insert(student);
                } else if (op == 'D') {
                    tree.root = tree.delete(tree.root, lastName);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading input file: " + e.getMessage());
            return;
        }

        // In-order traversal
        List<Student> inorderList = new ArrayList<>();
        tree.inorderTraversal(tree.root, inorderList);
        writeToFile(inorderList, "inorder_output.txt");

        // Level-order traversal
        List<Student> levelList = new ArrayList<>();
        tree.levelOrderTraversal(tree.root, levelList);
        writeToFile(levelList, "level_output.txt");

        System.out.println("Traversal outputs saved to inorder_output.txt and level_output.txt");
    }

    // Helper: write list to file
    private static void writeToFile(List<Student> list, String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (Student s : list) {
                bw.write(s.toString());
                bw.newLine(); // new line between records
            }
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }
}

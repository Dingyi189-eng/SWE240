import java.util.ArrayList;

public class Assignment2 {
    // stack class
    class Stack<T> {
        private ArrayList<T> list;

        public Stack() {
            list = new ArrayList<>();
        }

        public void push(T item) {
            list.add(item);
        }

        public T pop() {
            if (list.isEmpty()) {
                throw new IllegalStateException("Stack is empty"); // if stack is empty throw exception
            }
            return list.remove(list.size() - 1);
        }

        public T peek(){
            if (list.isEmpty()) {
                throw new IllegalStateException("Stack is empty");
            }
            return list.get(list.size() - 1);
        }

        public int size() {
            return list.size();
        }

        // Check if stack is empty
        public boolean isEmpty() {
            return list.isEmpty();
        }
    }

    // Expression Evaluator class
    class ExpressionEvaluator{
        public double evaluate(String str){
            if(str == null || str.trim().isEmpty()){
                throw new IllegalArgumentException("Input expression is null or empty"); // if input is null or empty throw exception
            }
            
            Stack<Double> values = new Stack<>();
            Stack<Character> operators = new Stack<>();
            str = str.replaceAll("\\s+", ""); // remove all whitespace
            int i = 0;
            while(i < str.length()){
                char ch = str.charAt(i);
                // If character is a number or negative sign for negative number store the full number in the values stack
                if (Character.isDigit(ch) || (ch == '-' && (i == 0 || !Character.isDigit(str.charAt(i - 1))))) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(ch);
                    i++;
                    while (i < str.length() && Character.isDigit(str.charAt(i))) {
                        sb.append(str.charAt(i));
                        i++;
                    }
                    try {
                        double val = Double.parseDouble(sb.toString());
                        values.push(val);
                    } catch (NumberFormatException e) {
                        return Double.NaN;
                    }
                    continue;
                }

                // If character is an operator process according to precedence store in operators stack
                if (isOperator(ch)) {
                    // Process all operators with higher or equal precedence
                    while (!operators.isEmpty() && precedence(operators.peek()) >= precedence(ch)) {
                        if (!computeTop(values, operators)) {
                            return Double.NaN;
                        }
                    }
                    operators.push(ch);
                } else {
                    return Double.NaN;
                }
                i++;
            }

            // Process remaining operators
            while (!operators.isEmpty()) {
                if (!computeTop(values, operators)) {
                    return Double.NaN;
                }
            }

            // The final result should be the only value left in the values stack
            if (values.size() != 1) return Double.NaN;
            return values.pop();
        }

        // Helper method to compute the top operation
        private boolean computeTop(Stack<Double> values, Stack<Character> ops) {
            if (values.size() < 2) return false;
            double b = values.pop();
            double a = values.pop();
            char op = ops.pop();

            switch (op) {
                case '+':
                    values.push(a + b);
                    break;
                case '-':
                    values.push(a - b);
                    break;
                case '*':
                    values.push(a * b);
                    break;
                case '/':
                    if (b == 0) {
                        System.out.println("Division by zero error");
                        return false; // handle division by zero
                    }
                    values.push(a / b);
                    break;
                default:
                    return false;
            }
            return true;
        }

        private boolean isOperator(char ch) {
            return ch == '+' || ch == '-' || ch == '*' || ch == '/';
        }

        // Define operator precedence
        private int precedence(char op) {
            if (op == '+' || op == '-') return 1;
            if (op == '*' || op == '/') return 2;
            return 0;
        }   
    }

    class Queue<T> {
        private ArrayList<T> list;

        public Queue() {
            list = new ArrayList<>();
        }

        public void enqueue(T item) {
            list.add(item);
        }

        public T dequeue() {
            if (list.isEmpty()) {
                throw new IllegalStateException("Queue is empty");
            }
            return list.remove(0);
        }

        // Peek at the front item without removing it
        public T poll(){
            if (list.isEmpty()) {
                throw new IllegalStateException("Queue is empty");
            }
            return list.get(0);
        }

        public int size() {
            return list.size();
        }

        public boolean isEmpty() {
            return list.isEmpty();
        }
    }

    class StackWithTwoQs<T> {
        
        private Queue<T> q1;
        private Queue<T> q2;

        public StackWithTwoQs() {
            q1 = new Queue<>();
            q2 = new Queue<>();
        }

        // use two queues to implement stack push operation
        public void push(T x) {
            q2.enqueue(x);
            while (!q1.isEmpty()) {
                q2.enqueue(q1.dequeue());
            }
            Queue<T> temp = q1; 
            q1 = q2;
            q2 = temp;
        }

        public T pop() {
            if (q1.isEmpty()) {
                throw new IllegalStateException("Stack is empty");
            }
            return q1.dequeue();
        }

        public T peek() {
            if (q1.isEmpty()) {
                throw new IllegalStateException("Stack is empty");
            }
            return q1.poll();
        }

        public int size() {
            return q1.size();
        }

        public boolean isEmpty() {
            return q1.isEmpty();
        }
    }
    // Test class
    public static void main(String[] args) {
        Assignment2 a2 = new Assignment2();

        // Test 1: Stack
        Stack<Integer> stack = a2.new Stack<>();
        stack.push(10);
        stack.push(20);
        stack.push(30);
        System.out.println("Stack peek: " + stack.peek()); // 30
        System.out.println("Stack pop: " + stack.pop());  // 30
        System.out.println("Stack size: " + stack.size());   // 2

        // Test 2: ExpressionEvaluator
        ExpressionEvaluator eval = a2.new ExpressionEvaluator();
        String expr = "10 + 20 * 2";
        System.out.println("Expression: " + expr);
        System.out.println("Result: " + eval.evaluate(expr)); // Expected output: 50.0
        System.out.println("Expression: " + "foo / 30 + 7");
        System.out.println("Result: " + eval.evaluate("foo / 30 + 7")); // Expected output: NaN
        System.out.println("Expression: " + "20 / 0 + 7");
        System.out.println("Result: " + eval.evaluate("20 / 0 + 7")); // Expected output: NaN

        // Test 3: Queue
        Queue<String> queue = a2.new Queue<>();
        queue.enqueue("A");
        queue.enqueue("B");
        queue.enqueue("C");
        System.out.println("Queue poll: " + queue.poll()); // A
        System.out.println("Queue dequeue: " + queue.dequeue()); // dequeue A
        System.out.println("Queue size: " + queue.size()); // 2

        // Test 4: StackWithTwoQs
        StackWithTwoQs<String> sq = a2.new StackWithTwoQs<>();
        sq.push("one");
        sq.push("two");
        sq.push("three");
        System.out.println("StackWithTwoQs peek: " + sq.peek()); // three
        System.out.println("StackWithTwoQs pop: " + sq.pop());  // three
        System.out.println("StackWithTwoQs size: " + sq.size());   // 2
    }
}

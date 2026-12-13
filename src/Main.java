import java.util.*;

public class Main {
    static DoubleDegree[] allPrograms;
    static DoubleDegree[] candidates = new DoubleDegree[100];
    static int candCount = 0;

    public static Node find(Node parent, String name) {
        Node cur = parent.left;
        while (cur != null) {
            if ((cur.name).equals(name)) {
                return cur;
            }
            cur = cur.right;
        }
        return null;
    }

    public static Node add(Node parent, String name, int level) {
        Node child = find(parent, name);
        if (child != null) {
            return child;
        }
        Node newNode = new Node(name, level);
        if (parent.left == null) {
            parent.left = newNode;
        } else {
            Node cur = parent.left;
            while (cur.right != null) {
                cur = cur.right;
            }
            cur.right = newNode;
        }
        return newNode;
    }

    public static void insert(Node root, DoubleDegree d) {
        Node country = add(root, d.country, 1);
        Node uni = add(country, d.university, 2);
        Node scheme = add(uni, d.scheme, 3);
        scheme.data = d;
    }

    public static void printTree(Node node) {
        if (node != null) {
            System.out.println(node.name);
            printTree(node.left);
            printTree(node.right);
        }
    }

    public static void collect(Node node, String country) {
        if (node == null) {
            return;
        }
        if (node.data != null) {
            candidates[candCount] = node.data;
            candCount++;
        }

        String want = country.toLowerCase();
        String have = node.name.toLowerCase();

        boolean skip = false;
        if (node.level == 1 && !want.equals("all") && !have.equals(want)) {
            skip = true;
        }
        if (!skip) {
            collect(node.left, country);
        }
        collect(node.right, country);
    }

    public static void linearSearch(String keyword) {
        String key = keyword.toLowerCase();
        boolean found = false;
        for (int i = 0; i < allPrograms.length; i++) {
            DoubleDegree d = allPrograms[i];
            String uni = (d.university).toLowerCase();
            String country = (d.country).toLowerCase();
            if (uni.contains(key) || country.contains(key)) {
                printProgram(d);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No program found.");
        }
    }

    public static int binarySearchBudget(DoubleDegree[] a, int n, long budget) {
        int low = 0;
        int high = n - 1;
        int count = 0;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (a[mid].cost <= budget) {
                count = mid + 1;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return count;
    }

    public static boolean goesFirst(DoubleDegree x, DoubleDegree y, boolean byScore) {
        if (byScore) {
            return x.score >= y.score;
        } else {
            return x.cost <= y.cost;
        }
    }

    public static void mergeSort(DoubleDegree[] a, int left, int right, boolean byScore) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(a, left, mid, byScore);
            mergeSort(a, mid + 1, right, byScore);
            merge(a, left, mid, right, byScore);
        }
    }

    public static void merge(DoubleDegree[] a, int left, int mid, int right, boolean byScore) {
        int n1 = mid - left + 1;
        int n2 = right - mid;
        DoubleDegree[] L = new DoubleDegree[n1];
        DoubleDegree[] R = new DoubleDegree[n2];
        for (int i = 0; i < n1; i++) {
            L[i] = a[left + i];
        }
        for (int j = 0; j < n2; j++) {
            R[j] = a[mid + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;
        while (i < n1 && j < n2) {
            if (goesFirst(L[i], R[j], byScore)) {
                a[k] = L[i];
                i++;
            } else {
                a[k] = R[j];
                j++;
            }
            k++;
        }
        while (i < n1) {
            a[k] = L[i];
            i++;
            k++;
        }
        while (j < n2) {
            a[k] = R[j];
            j++;
            k++;
        }
    }

    public static void printProgram(DoubleDegree d) {
        System.out.println(d.country + " - " + d.university + " " + d.scheme
        + " | min GPA " + d.minGpa + " | min English " + d.minEnglish
        + " | cost Rp" + (d.cost / 1000000) + " million"
        + " | depart semester " + d.departSem);
    }

    public static void recommend(Node root, Scanner in) {
        System.out.print("GPA: ");
        double gpa = Double.parseDouble(in.next());
        System.out.print("English (IELTS): ");
        double english = Double.parseDouble(in.next());
        System.out.print("Budget (in million Rp): ");
        long budget = in.nextLong() * 1000000;
        System.out.print("Current semester: ");
        int semester = in.nextInt();
        System.out.print("Preferred country (or all): ");
        String country = in.next();

        candCount = 0;
        collect(root, country);
        System.out.println("Candidates from tree: " + candCount);
        mergeSort(candidates, 0, candCount - 1, false);

        int affordable = binarySearchBudget(candidates, candCount, budget);
        System.out.println("Within budget (binary search): " + affordable);

        int eligibleCount = 0;
        System.out.println();
        System.out.println("=== Eligible programs (sorted by cost) ===");
        for (int i = 0; i < affordable; i++) {
            DoubleDegree d = candidates[i];
            if (gpa >= d.minGpa && english >= d.minEnglish && semester <= d.departSem) {
                eligibleCount++;
                System.out.print(eligibleCount + ". ");
                printProgram(d);
            }
        }
        if (eligibleCount == 0) {
            System.out.println("No eligible program.");
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(Main.class.getResourceAsStream("programs.txt"));
        int n = sc.nextInt();
        allPrograms = new DoubleDegree[n];

        Node root = new Node("ITS IS Double Degree Programs", 0);

        for (int i = 0; i < n; i++) {
            String country = sc.next();
            String university = sc.next();
            String scheme = sc.next();
            int minGPA = sc.nextInt();
            int minEnglish = sc.nextInt();
            int costMillion = sc.nextInt();
            int curr = sc.nextInt();

            DoubleDegree d = new DoubleDegree(i + 1, university, country, scheme, minGPA / 100.0, minEnglish / 10.0, costMillion * 1000000, curr);
            allPrograms[i] = d;
            insert(root, d);
        }
        sc.close();

        Graph graph = new Graph();
        graph.load(allPrograms);

        Scanner in = new Scanner(System.in);
        int menu = -1;
        while (menu != 0) {
            System.out.println();
            System.out.println("=== GlobalStudy ITS ===");
            System.out.println("1. Browse programs (tree)");
            System.out.println("2. Search by country / university");
            System.out.println("3. Recommendation and pathway planner");
            System.out.println("4. Study pathway graph");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            menu = in.nextInt();

            if (menu == 1) {
                printTree(root);
            } else if (menu == 2) {
                System.out.print("Keyword: ");
                String keyword = in.next();
                linearSearch(keyword);
            } else if (menu == 3) {
                recommend(root, in);
            } else if (menu == 4) {
                graph.show(in);
            }
        }
        in.close();
    }
}
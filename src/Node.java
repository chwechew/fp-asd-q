class Node {
    Node right, left;
    String name;
    int level;
    DoubleDegree data;

    public Node(String name, int level) {
        this.name = name;
        this.level = level;
        this.left = null;
        this.right = null;
        this.data = null;
    }
}
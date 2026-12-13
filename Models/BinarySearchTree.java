package Models;

public class BinarySearchTree {
    public class Node {
        private Node left;
        private Node right;
        private Package packageData;
        private int height;

        public Node(Package packageData) {
            this.packageData = packageData;
            this.left = null;
            this.right = null;
            this.height = 1;
        }

        public Package getPackageData() {
            return this.packageData;
        }

        public Node getLeft() {
            return this.left;
        }

        public Node getRight() {
            return this.right;
        }

        public int getHeight() {
            return this.height;
        }

        public void setPackageData(Package packageData) {
            this.packageData = packageData;
        }

        public void setLeft(Node left) {
            this.left = left;
        }

        public void setRight(Node right) {
            this.right = right;
        }

        public void setHeight(int height) {
            this.height = height;
        }
    }

    private Node root;

    public BinarySearchTree() {
        this.root = null;
    }

    public Node getRoot() {
        return this.root;
    }

    public void setRoot(Node root) {
        this.root = root;
    }

    // --- AVL Helper Methods ---

    private int height(Node node) {
        return (node == null) ? 0 : node.getHeight();
    }

    private void updateHeight(Node node) {
        node.setHeight(1 + Math.max(height(node.getLeft()), height(node.getRight())));
    }

    public int getBalance(Node node) {
        return (node == null) ? 0 : height(node.getLeft()) - height(node.getRight());
    }

    // Right Rotation (used in LL and LR cases)
    private Node rightRotate(Node y) {
        Node x = y.getLeft();
        Node t2 = x.getRight();

        x.setRight(y);
        y.setLeft(t2);

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    // Left Rotation (used in RR and RL cases)
    private Node leftRotate(Node x) {
        Node y = x.getRight();
        Node t2 = y.getLeft();

        y.setLeft(x);
        x.setRight(t2);

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    // Rebalance node after insertion or deletion
    private Node rebalance(Node node) {
        updateHeight(node);
        int balance = getBalance(node);

        // Left-heavy cases
        if (balance > 1) {
            // Left-Right (LR) Case -> Left rotate child, then right rotate node
            if (getBalance(node.getLeft()) < 0) {
                System.out.println("AVL Rotation: Left-Right (LR) at " + node.getPackageData().getId());
                node.setLeft(leftRotate(node.getLeft()));
            } else {
                System.out.println("AVL Rotation: Right (LL) at " + node.getPackageData().getId());
            }
            return rightRotate(node);
        }

        // Right-heavy cases
        if (balance < -1) {
            // Right-Left (RL) Case -> Right rotate child, then left rotate node
            if (getBalance(node.getRight()) > 0) {
                System.out.println("AVL Rotation: Right-Left (RL) at " + node.getPackageData().getId());
                node.setRight(rightRotate(node.getRight()));
            } else {
                System.out.println("AVL Rotation: Left (RR) at " + node.getPackageData().getId());
            }
            return leftRotate(node);
        }

        return node;
    }

    // --- Insertion in AVL Tree ---

    public void insert(Package packageData) {
        this.root = insertRec(this.root, packageData);
    }

    private Node insertRec(Node root, Package packageData) {
        if (root == null) {
            return new Node(packageData);
        }

        int comparison = packageData.getId().compareTo(root.getPackageData().getId());

        if (comparison < 0) {
            root.setLeft(insertRec(root.getLeft(), packageData));
        } else if (comparison > 0) {
            root.setRight(insertRec(root.getRight(), packageData));
        } else {
            System.out.println("Duplicates are not allowed");
            return root;
        }

        return rebalance(root);
    }

    public void insertBalancedFromSortedList(Package[] sortedPackages) {
        insertBalancedFromSortedList(sortedPackages, 0, sortedPackages.length - 1);
    }

    private void insertBalancedFromSortedList(Package[] sortedPackages, int low, int high) {
        if (low > high) {
            return;
        }

        int mid = low + (high - low) / 2;
        insert(sortedPackages[mid]);

        insertBalancedFromSortedList(sortedPackages, low, mid - 1);
        insertBalancedFromSortedList(sortedPackages, mid + 1, high);
    }

    // --- Deletion in AVL Tree ---

    public void delete(String id) {
        this.root = deleteRec(this.root, id);
    }

    private Node deleteRec(Node root, String id) {
        if (root == null) {
            return null;
        }

        int comparison = id.compareTo(root.getPackageData().getId());

        if (comparison < 0) {
            root.setLeft(deleteRec(root.getLeft(), id));
        } else if (comparison > 0) {
            root.setRight(deleteRec(root.getRight(), id));
        } else {
            if (root.getLeft() == null) {
                return root.getRight();
            }

            if (root.getRight() == null) {
                return root.getLeft();
            }

            Node successor = findMin(root.getRight());
            root.setPackageData(successor.getPackageData());
            root.setRight(deleteRec(root.getRight(), successor.getPackageData().getId()));
        }

        return rebalance(root);
    }

    private Node findMin(Node node) {
        while (node.getLeft() != null) {
            node = node.getLeft();
        }
        
        return node;
    }

    // --- Search in AVL Tree ---

    public Package search(String id) {
        return searchRec(root, id);
    }

    private Package searchRec(Node root, String id) {
        if (root == null) {
            return null;
        }

        int comparison = id.compareTo(root.getPackageData().getId());

        if (comparison == 0) {
            return root.getPackageData();
        } else if (comparison < 0) {
            return searchRec(root.getLeft(), id);
        } else {
            return searchRec(root.getRight(), id);
        }
    }

    // --- Verification Helper (for demonstrating AVL balance) ---

    public boolean isBalanced() {
        return isBalancedRec(this.root);
    }

    private boolean isBalancedRec(Node node) {
        if (node == null) {
            return true;
        }

        int bf = getBalance(node);

        return Math.abs(bf) <= 1 && isBalancedRec(node.getLeft()) && isBalancedRec(node.getRight());
    }

    public void printTree() {
        java.io.PrintStream out = new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8);

        if (root == null) {
            out.println("╔═[ PACKAGE TREE ]═╗");
            out.println("║  (tree is empty) ║");
            out.println("╚══════════════════╝");
            return;
        }

        int inner = Math.max(8, longestId(root) + 4); // space inside a box
        int boxWidth = inner + 2;
        int slot = boxWidth / 2 + 1; // columns per node, left to right

        // Each level uses 5 rows: 3 for the box and 2 for the branches
        char[][] canvas = new char[height(root) * 5 - 2][countNodes(root) * slot + boxWidth];

        for (char[] row : canvas) {
            java.util.Arrays.fill(row, ' ');
        }

        drawNode(root, 0, new int[]{0}, canvas, inner, slot);

        out.println("═[ PACKAGE TREE ]═\n");

        for (char[] row : canvas) {
            out.println("  " + new String(row).stripTrailing());
        }
    }

    // Draws a subtree (in-order, so IDs stay sorted left to right)
    // and returns the column of this node's center
    private int drawNode(Node node, int level, int[] position, char[][] canvas, int inner, int slot) {
        int top = level * 5;
        int left = -1;
        int right = -1;

        if (node.getLeft() != null) {
            left = drawNode(node.getLeft(), level + 1, position, canvas, inner, slot);
        }

        int start = position[0]++ * slot;
        int center = start + (inner + 2) / 2;

        if (node.getRight() != null) {
            right = drawNode(node.getRight(), level + 1, position, canvas, inner, slot);
        }

        // The box
        String id = node.getPackageData().getId();
        int before = (inner - id.length()) / 2;
        String text = " ".repeat(before) + id + " ".repeat(inner - id.length() - before);
        write(canvas, top, start, "╔" + "═".repeat(inner) + "╗");
        write(canvas, top + 1, start, "║" + text + "║");
        write(canvas, top + 2, start, "╚" + "═".repeat(inner) + "╝");

        if (level > 0) {
            canvas[top][center] = '╩';
        }

        // The branches down to the children
        if (left >= 0 || right >= 0) {
            canvas[top + 2][center] = '╦';
            canvas[top + 3][center] = '║';

            int from = left >= 0 ? left : center;
            int to = right >= 0 ? right : center;

            for (int col = from; col <= to; col++) {
                canvas[top + 4][col] = '═';
            }

            if (left >= 0) {
                canvas[top + 4][left] = '╔';
            }

            if (right >= 0) {
                canvas[top + 4][right] = '╗';
            }

            canvas[top + 4][center] = left < 0 ? '╚' : right < 0 ? '╝' : '╩';
        }

        return center;
    }

    private void write(char[][] canvas, int row, int col, String text) {
        for (int i = 0; i < text.length(); i++) {
            canvas[row][col + i] = text.charAt(i);
        }
    }

    private int countNodes(Node node) {
        return (node == null) ? 0 : 1 + countNodes(node.getLeft()) + countNodes(node.getRight());
    }

    private int longestId(Node node) {
        if (node == null) {
            return 0;
        }

        int children = Math.max(longestId(node.getLeft()), longestId(node.getRight()));
        return Math.max(children, node.getPackageData().getId().length());
    }
}
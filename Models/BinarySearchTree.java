package Models;


public class BinarySearchTree {
    public class Node {
        private Node left;
        private Node right;
        private Package packageData;

        public Node(Package packageData) {
            this.packageData = packageData;
            this.left = null;
            this.right = null;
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

        public void setPackageData(Package packageData) {
            this.packageData = packageData;
        }

        public void setLeft(Node left) {
            this.left = left;
        }

        public void setRight(Node right) {
            this.right = right;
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

    //Insertion in BST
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
        }

        return root;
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

    //Deletion in BST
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

        return root;
    }

    private Node findMin(Node node) {
        while (node.getLeft() != null) {
            node = node.getLeft();
        }

        return node;
    }

    // Search in BST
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
}
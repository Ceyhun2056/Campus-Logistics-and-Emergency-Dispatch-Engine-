package Models;
/*Created Class Node added constructor and getter and setter methods for data, left and right nodes*/

class Node {
    private Node left,right;
    private Package packageData;


public Node(Package packageData){
    this.packageData=packageData;
    left=right=null;
}

public Package getPackageData(){
    return packageData;
}

public Node getLeft(){
    return left;
}

public Node getRight(){
    return right;
}

public void setPackageData(Package packageData){
    this.packageData=packageData;
}
public void setLeft(Node left){
    this.left=left;
}

public void setRight(Node right){
    this.right=right;
}

}

public class BinarySearchTree{
    private Node root;

    public BinarySearchTree(){
        root=null;
    }

    public Node getRoot(){
        return root;
    }
    public void setRoot(Node root){
        this.root=root;
    }

//Insertion in BST
   public void insert(Package packageData) {
    root = insertRec(root, packageData);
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
    //Deletion in BST
public void delete(String id) {
    root = deleteRec(root, id);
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
    //Search in BST
    public boolean search(String id) {
    return searchRec(root, id);
}

private boolean searchRec(Node root, String id) {
    if (root == null) {
        return false;
    }

    int comparison = id.compareTo(root.getPackageData().getId());

    if (comparison == 0) {
        return true;
    } else if (comparison < 0) {
        return searchRec(root.getLeft(), id);
    } else {
        return searchRec(root.getRight(), id);
    }
}}



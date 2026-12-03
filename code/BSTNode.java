public class BSTNode<K extends Comparable<K>, T>{ // A class node of the generic BST: K key, T data, and left/right children.

  public K key;               // The key used to order the nodes.
  public T data;              // The data stored with this key.
  public BSTNode<K, T> right; // Right child: all keys in it are larger.
  public BSTNode<K, T> left;  // Left child: all keys in it are smaller.

  // Creates a node with no children.
  public BSTNode(K key, T data){
    this.key = key;
    this.data = data;
    right = left = null;
  }

  // Creates a node with children.
  public BSTNode(K key, T data, BSTNode<K, T> left, BSTNode<K, T> right){
    this.key = key;
    this.data = data;
    this.left = left;
    this.right = right;
  }
}

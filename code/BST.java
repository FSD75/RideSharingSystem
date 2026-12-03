public class BST<K extends Comparable<K>, T> implements IBST<K,T> {
  
  private BSTNode<K, T> root;    // The root of the tree
  private BSTNode<K, T> current;  
  private int size;    // The number of keys

  // Creates an empty binary search tree
  public BST(){
    root = current = null;
    size = 0;
  }

  // Returns true if the tree has no keys
  public boolean empty(){
    return root == null;
  }

  // Returns the number of keys
  public int size(){
    return size;
  }

  // Searches for the key starting from the root.
  public boolean findKey(K key){
    BSTNode<K, T> p = root;

    while (p != null){
      if(key.compareTo(p.key) > 0)
        p = p.right;

      else if(key.compareTo(p.key) < 0)
        p = p.left;

      else{
        current = p;
        return true;
      }
    }

    return false;
  }

  // Returns the data of the current node
  public T retrieve(){
    return current.data;
  }

  // Inserts the key with its data; returns false (no change) if the key already exists O(h).
  public boolean insert(K key, T data){
    if(empty()){
      root = current = new BSTNode<K, T>(key, data);
      size++;
      return true;
    }

    BSTNode<K, T> p = root;
    BSTNode<K, T> q = null;

    while(p != null){
      q = p;

      if(key.compareTo(p.key) == 0)
        return false;
      else if(key.compareTo(p.key) > 0)
        p = p.right;
      else
        p = p.left;
    }

    if(key.compareTo(q.key) > 0)
      current = q.right = new BSTNode<K, T>(key, data);
    else
      current = q.left = new BSTNode<K, T>(key, data);

    size++;
    return true;

  }

  // Removes the key and its data; returns false if the key does not exist. O(h).
  public boolean removeKey(K key){

    BSTNode<K, T> p = root;
    BSTNode<K, T> q = null;

    while(p != null){
      if(key.compareTo(p.key) == 0)
        break;
      
      q = p;
      
      if(key.compareTo(p.key) > 0)
        p = p.right;
      else
        p = p.left;
    }
    if(p == null)
      return false;

    if (p.left != null && p.right != null) {
            BSTNode<K, T> minParent = p;
            BSTNode<K, T> min = p.right;

            while (min.left != null) {
                minParent = min;
                min = min.left;
            }

            p.key = min.key;
            p.data = min.data;

            q = minParent;
            p = min;
        }

        BSTNode<K, T> child;
        if (p.left != null)
            child = p.left;
        else
            child = p.right;

        if (q == null)
            root = child;
        else if (q.left == p)
            q.left = child;
        else
            q.right = child;

        size--;
        current = root;
        return true;
    }
  
  // Returns the data of all nodes in increasing order of key. O(n).
  public LinkedList<T> inOrder(){
    LinkedList<T> result = new LinkedList<T>();
    inOrderRec(root, result);
    return result;
  }
  // Private recursive method.
  private void inOrderRec(BSTNode<K, T> p, LinkedList<T> result){
    if(p == null)
      return;

    inOrderRec(p.left, result);
    result.insert(p.data);    // LinkedList.insert adds after the last inserted element.
    inOrderRec(p.right, result);
  }

  public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        rangeSearchRec(root, low, high, result);
        return result;
    }

  private void rangeSearchRec(BSTNode<K, T> p, K low, K high, LinkedList<T> result){
    if(p == null)
      return;

    if(low.compareTo(p.key) < 0)
      rangeSearchRec(p.left, low, high, result);

    if(low.compareTo(p.key) <= 0 && high.compareTo(p.key) >= 0)
      result.insert(p.data);

    if(high.compareTo(p.key) > 0)
      rangeSearchRec(p.right, low, high, result);
  }

  // Returns the number of nodes on the longest root-to-leaf path
  public int height(){
    return heightRec(root);
  }

  private int heightRec(BSTNode<K, T> p){
    if(p == null)
      return 0;

    int lh = heightRec(p.left);
    int rh = heightRec(p.right);

    if(lh > rh)
      return 1 + lh;
    else
      return 1 + rh;
  }

  public int nbKeyComp(K key){
    int count = 0;
    BSTNode<K, T> p = root;

    while(p != null){
      count++;

      if(key.compareTo(p.key) == 0)
        break;

      else if(key.compareTo(p.key) > 0)
        p = p.right;

      else
        p = p.left;
    }
    
    return count;
  }

  // Bonus (optional) inserts keys[low..high] so the tree comes out balanced.
  public static <K extends Comparable<K>, T> void insertBalanced(IBST<K, T> tree, K[] keys, T[] data, int low, int high){
    if(low > high)
      return;

    int mid = (low + high) / 2;
    tree.insert(keys[mid], data[mid]);                 // The middle becomes the root of this part.
    insertBalanced(tree, keys, data, low, mid - 1);    // Left half.
    insertBalanced(tree, keys, data, mid + 1, high);   // Right half.
  }
  
}

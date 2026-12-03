package comprehensive;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * This class represents a Binary Search Tree that self-balances after each insertion or deletion so 
 * that the worst-case time complexity of traversal methods is O(logN).
 * 
 * @author Ben Clark and Dylan Walker
 * @version 2026-11-29
 * @param <Type>
 */
public class BalancedBST <Type extends Comparable<? super Type>> {
	private Node<Type> root;
	private int vertexCount;
	
	/**
	 * This class represents a single vertex of the Binary Search Tree.
	 * Each instance will store its data/key, its left and right child nodes, and its height.
	 * 
	 * @param <T>
	 */
	private class Node<T> {
		private T data;
		private Node<T> leftChild;
		private Node<T> rightChild;
		private int height;
		
		/**
		 * Creates a node with the given values.
		 * 
		 * @param data - Data to be stored in the vertex, and compared for sorting.
		 * @param leftChild - This node's left child.
		 * @param rightChild - This node's right child.
		 */
		private Node(T data, Node<T> leftChild, Node<T> rightChild) {
			this.data = data;
			this.leftChild = leftChild;
			this.rightChild = rightChild;
			
			this.updateHeight();
		}
		
		/**
		 * Creates a node with the given values and no children.
		 * 
		 * @param data - Data to be stored in the vertex, and compared for sorting.
		 */
		private Node(T data) {
			this.data = data;
			this.leftChild = null;
			this.rightChild = null;
			this.height = 0;
		}
		
		/**
		 * Returns the leftmost node in this node's subtree.
		 * 
		 * This is accomplished by visiting the left child of each node recursively.
		 */
		private Node<T> getLeftmostNode() {
			if (this.leftChild == null) {
				return this;
			}
			
			return this.leftChild.getLeftmostNode();
		}
		
		/**
		 * Returns the rightmost node in this node's subtree.
		 * 
		 * This is accomplished by visiting the right child of each node recursively.
		 */
		private Node<T> getRightmostNode() {
			if (this.rightChild == null) {
				return this;
			}
			
			return this.rightChild.getRightmostNode();
		}

		/**
		 * Updates the stored height of the current node.
		 * 
		 * Nodes with no children (leaf nodes) have a height of zero.
		 * Every layer of children after that adds one to the height.
		 */
		private void updateHeight() {
			if (this.leftChild == null && this.rightChild == null) {
				this.height = 0;
			} else if (this.leftChild == null) {
				this.height = 1 + this.rightChild.height;
			} else if (this.rightChild == null) {
				this.height = 1 + this.leftChild.height;
			} else {
				this.height = 1 + Math.max(this.rightChild.height, this.leftChild.height);
			}	
		}
	}
	
	/**
	 * Creates a new Balanced Binary Search Tree with no elements.
	 */
	public BalancedBST() {
		this.root = null;
		this.vertexCount = 0;
	}
	
	/**
	 * Adds a new vertex with the given key (data) to its appropriate place in the tree.
	 * @param key - The data stored in the vertex.
	 */
	public void add(Type key) {
	    root = insertNode(root, key);   // throws if the key is a duplicate, so the count below is skipped
	    vertexCount++;
	}
	
	/**
	 * Recursive logic to add a node to the tree, driven by the add() method.
	 * 
	 * Traverses through the tree, with balancing propagated up after the correct location is found.
	 * @param root
	 * @param key
	 * @return
	 */
	private Node<Type> insertNode(Node<Type> root, Type key) {
		if (root == null) {
			return new Node<Type>(key);
		}
		
		if (root.data.compareTo(key) > 0) {
			root.leftChild = insertNode(root.leftChild, key);
		} else if (root.data.compareTo(key) < 0) {
			root.rightChild = insertNode(root.rightChild, key);
		} else {
			throw new RuntimeException("Key already exists in tree");
		}
		return rebalance(root);
	}

	/**
     * Determines if there is an item in this tree that is equal to the specified
     * item.
     *
     * @param item - the item sought in this tree
     * @return true if there is an item in this tree that is equal to the input item;
     *         otherwise, returns false
     */
	public boolean contains(Type key) {
		Node<Type> result = findNode(key);
		
		return !(result == null);
	}
	
	/**
     * Returns true if this tree contains no items.
     */
	public boolean isEmpty() {
		return vertexCount == 0;
	}
	
	/**
     * Returns the smallest item in this tree.
     *
     * @throws NoSuchElementException if the tree is empty
     */
	public Type min() throws NoSuchElementException {
		if (vertexCount == 0) {
			throw new NoSuchElementException("There is no minimum of an empty BST");
		}
		return root.getLeftmostNode().data;
	}
	
	/**
     * Returns the largest item in this tree.
     *
     * @throws NoSuchElementException if the tree is empty
     */
	public Type max() throws NoSuchElementException {
		if (vertexCount == 0) {
			throw new NoSuchElementException("There is no maximum of an empty BST");
		}
		return root.getRightmostNode().data;
	}
	
	/**
     * Ensures that this tree does not contain the specified item.
     *
     * @param item - the item whose absence is ensured in this tree
     */
	public void remove(Type key) {
	    if (!contains(key)) {
	        return;
	    }
	    root = remove(root, key);
	    vertexCount--;
	}
	
	private Node<Type> remove(Node<Type> current, Type key) {
		if (current == null) {
			return new Node<Type>(key);
		}
		
		if (current.data.compareTo(key) > 0) { // travel left
			current.leftChild = remove(current.leftChild, key);
		} else if (current.data.compareTo(key) < 0) { // travel right
			current.rightChild = remove(current.rightChild, key);
		} else { // vertex found
			if (current.leftChild == null || current.rightChild == null) { // case 0 and 1 deletions
				if (current.leftChild == null) {
					current = current.rightChild;
				} else {
					current = current.leftChild;
				}
			} else { // case 3 deletion
				Node<Type> successor = current.rightChild.getLeftmostNode();
				current.data = successor.data;
				current.rightChild = remove(current.rightChild, current.data);
			}
		}
		
		if (current != null) {
			current = rebalance(current);
		}
		
		return current;
	}
	
	/**
	 * Returns the item with the given key that is in this tree.
	 * 
	 * @param key - the key for the item you want to get
	 * @return - the item with the given key
	 * @throws NoSuchElementException - if an item with the given key does not exist
	 */
	public Type get(Type key) throws NoSuchElementException {
		Node<Type> result = findNode(key);
		if (result == null) {
			throw new NoSuchElementException("Vertex with given key not found.");
		}
		
		return result.data;
	}
	
	/**
     * Returns the number of items in this tree.
     */
	public int size() {
		return vertexCount;
	}
	
	private Node<Type> findNode(Type key) {
		
		Node<Type> current = root;
        
        while (current != null) {
            if (key.compareTo(current.data) > 0) {
                current = current.rightChild;
            } else if (key.compareTo(current.data) < 0) {
                current = current.leftChild;
            } else {
                return current;
            }
        }
        
        return null;
        
	}

	/**
	 * A helper method that returns -1 for the height of null nodes, and the node's height otherwise.
	 */
	private int getNodeHeight(Node<Type> node) {
		if (node == null) {
			return -1;
		}
		
		return node.height;
	}
	
	/**
	 * A helper method that will update the height for a given node, and then balance its subtree using rotations.
	 * 
	 * @param node - root node of the subtree that will be checked for balance issues.
	 * @return - the new root node after rotations (or lack thereof)
	 */
	private Node<Type> rebalance(Node<Type> node) {
		node.updateHeight();
		
		int leftHeight = getNodeHeight(node.leftChild);
		int rightHeight = getNodeHeight(node.rightChild);
		
		int balanceFactor = leftHeight - rightHeight;
		
		if (balanceFactor > 1) { // Left Heavy
			if (getNodeHeight(node.leftChild.leftChild) >= getNodeHeight(node.leftChild.rightChild)) { // if left subtree is left heavy
				node = rotateRight(node);
			} else {
				node.leftChild = rotateLeft(node.leftChild);
				node = rotateRight(node);
			}
		} else if (balanceFactor < -1) { // Right Heavy
			if (getNodeHeight(node.rightChild.rightChild) >= getNodeHeight(node.rightChild.leftChild)) { // if right subtree is right heavy
				node = rotateLeft(node);
			} else {
				node.rightChild = rotateRight(node.rightChild);
				node = rotateLeft(node);
			}
		} 
		
		return node;
	}

	/**
	 * Rotates the subtree rooted at the given node left. 
	 * 
	 * This means the current root's right child becomes the new root, 
	 * the old root becomes the new root's left child, and the references 
	 * below are updated with their new subtrees.
	 * 
	 * @param baseNode - the root node of the rotated subtree 
	 * @return - the root node after the given rotation
	 */
	private Node<Type> rotateLeft(Node<Type> baseNode) {
		Node<Type> newRoot = baseNode.rightChild;
		Node<Type> savedChild = newRoot.leftChild;
		
		newRoot.leftChild = baseNode;
		baseNode.rightChild = savedChild;
		
		baseNode.updateHeight();
		newRoot.updateHeight();
		
		return newRoot;
	}
	
	/**
	 * Rotates the subtree rooted at the given node right. 
	 * 
	 * This means the current root's left child becomes the new root, 
	 * the old root becomes the new root's right child, and the references 
	 * below are updated with their new subtrees.
	 * 
	 * @param baseNode - the root node of the rotated subtree 
	 * @return - the root node after the given rotation
	 */
	private Node<Type> rotateRight(Node<Type> baseNode) {
		Node<Type> newRoot = baseNode.leftChild;
		Node<Type> savedChild = newRoot.rightChild;
		
		newRoot.rightChild = baseNode;
		baseNode.leftChild = savedChild;
		
		baseNode.updateHeight();
		newRoot.updateHeight();

		
		return newRoot;
	}

	/**
     * Returns an ArrayList containing all the items in this set, in sorted
     * order.
     */
	public ArrayList<Type> toArrayList() {
		ArrayList<Type> finalList = new ArrayList<Type>();
		if (root == null) {
			return finalList;
		}
		
		inOrderTraversal(finalList, root);
		return finalList;
	}
	
	/**
	 * Traverses all vertexes IN ORDER (left child -> parent -> right child) and adds their data to a list.
	 * 
	 * @param list - list where data is added
	 * @param node - root node of the subtree to traverse
	 */
	private void inOrderTraversal(ArrayList<Type> list, Node<Type> node) {
		
		if(node.leftChild != null) {
			inOrderTraversal(list, node.leftChild);
		}
		
		list.add(node.data);
		
		if(node.rightChild != null) {
			inOrderTraversal(list, node.rightChild);
		}
	}
	
	/**
	 * Traverses all vertexes IN ORDER (left child -> parent -> right child) and adds the objects to a list.
	 * 
	 * @param list - list where data is added
	 * @param lowBound - any item >= this bound will be added to the list
	 * @param highBound - any item <= this bound will be added to the list
	 */
	public void getWordsInRange(ArrayList<Type> list, Type lowBound, Type highBound) {
		inOrderTraversalRange(list, root, lowBound, highBound);
	}
	
	/**
	 * Traverses all vertexes IN ORDER (left child -> parent -> right child) and adds their data to a list.
	 * 
	 * @param list - list where data is added
	 * @param node - root node of the subtree to traverse
	 */
	private void inOrderTraversalRange(ArrayList<Type> list, Node<Type> node, Type lowBound, Type highBound) {
		
		if(node.leftChild != null) {
			inOrderTraversalRange(list, node.leftChild, lowBound, highBound);
		}
		
		if (node.data.compareTo(lowBound) >= 0 && node.data.compareTo(highBound) <= 0) {
			list.add(node.data);
		}
		
		if(node.rightChild != null) {
			inOrderTraversalRange(list, node.rightChild, lowBound, highBound);
		}
	}
}

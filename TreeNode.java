package fundemental;

// Represents a single node in the tree structure.
public class TreeNode {
    
    public String value;   // Stores the data (operator, variable, or number)
    public TreeNode left;  // The left child node
    public TreeNode right; // The right child node
    public String type;    // Stores the data type (e.g., "int", "float")

    // Constructor: sets the value and defaults type to "int"
    public TreeNode(String value) {
        this.value = value;
        this.type = "int"; 
    }

    // Returns the node's value and type as a string for display
    public String toString() {
        return value + (type != null ? " [" + type + "]" : "");
    }
}

package fundemental;

import java.awt.*;
import javax.swing.*;

public class ParseTreePanel extends JPanel {
    private TreeNode root;
    private static final int LEVEL_HEIGHT = 70;
    private static final int NODE_SIZE = 35;

    public void setRoot(TreeNode root) {
        this.root = root;
        revalidate(); 
        repaint();
    }
    
    public TreeNode getRoot() {
        return this.root;
    }

    @Override
    public Dimension getPreferredSize() {
        if (root == null) return new Dimension(800, 600);

        int depth = getDepth(root);
        int width = (int) (Math.pow(2, depth - 1) * NODE_SIZE * 2);

        return new Dimension(Math.max(width, 800), Math.max(depth * LEVEL_HEIGHT + 100, 600));
    }

    private int getDepth(TreeNode node) {
        if (node == null) return 0;
        return 1 + Math.max(getDepth(node.left), getDepth(node.right));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        setBackground(Color.WHITE);

        if (root != null) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setStroke(new BasicStroke(2));
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font("Consolas", Font.BOLD, 16));

            drawNode(g2, root, getWidth() / 2, 50, getWidth() / 4);
        }
    }

    private void drawNode(Graphics2D g2, TreeNode node, int x, int y, int offset) {
        Color nodeColor;
        String displayValue = node.value;
        String typeLabel = "";
        
        if (node.type != null) {
            typeLabel = " [" + node.type + "]";
        }
        
        if (node.value.equals("int2float")) {
            nodeColor = new Color(186, 85, 211);
        } else if (node.value.equals(":=") || node.value.equals("=")) {
            nodeColor = new Color(128, 0, 128); 
        } else if (node.value.matches("[+\\-*/]")) {
            nodeColor = new Color(153, 102, 255); 
        } else {
            nodeColor = new Color(221, 160, 221); 
        }
        
        g2.setColor(nodeColor);
        g2.fillOval(x - NODE_SIZE / 2, y - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE);
        
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Consolas", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(displayValue);
        g2.drawString(displayValue, x - textWidth / 2, y + fm.getAscent() / 3);
        
        if (!typeLabel.isEmpty()) {
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Consolas", Font.PLAIN, 11));
            fm = g2.getFontMetrics();
            textWidth = fm.stringWidth(typeLabel);
            g2.drawString(typeLabel, x - textWidth / 2, y + NODE_SIZE / 2 + 15);
        }

        g2.setColor(Color.GRAY);

        if (node.left != null) {
            int childX = x - offset;
            int childY = y + LEVEL_HEIGHT;
            g2.drawLine(x, y + NODE_SIZE / 2, childX, childY - NODE_SIZE / 2);
            drawNode(g2, node.left, childX, childY, offset / 2);
        }

        if (node.right != null) {
            int childX = x + offset;
            int childY = y + LEVEL_HEIGHT;
            g2.drawLine(x, y + NODE_SIZE / 2, childX, childY - NODE_SIZE / 2);
            drawNode(g2, node.right, childX, childY, offset / 2);
        }
    }
}
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BSTVisualizer extends JFrame {

    private BST bst = new BST();
    private TreePanel treePanel = new TreePanel();
    private JTextField input;
    private JLabel info;

    public BSTVisualizer() {
        setTitle("BST Visualizer (Modern)");
        setSize(1000, 600);
        setLayout(new BorderLayout());

        // Top panel
        JPanel top = new JPanel();
        input = new JTextField(10);
        JButton insertBtn = new JButton("Insert");
        JButton clearBtn = new JButton("Clear");

        top.add(new JLabel("Enter value:"));
        top.add(input);
        top.add(insertBtn);
        top.add(clearBtn);

        add(top, BorderLayout.NORTH);
        add(treePanel, BorderLayout.CENTER);

        info = new JLabel(" ");
        add(info, BorderLayout.SOUTH);

        // Actions
        insertBtn.addActionListener(e -> insert());
        clearBtn.addActionListener(e -> clear());

        input.addActionListener(e -> insert());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void insert() {
        try {
            int val = Integer.parseInt(input.getText());
            animateInsert(val);
            input.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter valid integer");
        }
    }

    private void clear() {
        bst.root = null;
        treePanel.repaint();
        info.setText("Tree cleared");
    }

    // 🔥 Animation logic
    private void animateInsert(int val) {
        new Thread(() -> {
            bst.root = animateInsertRec(bst.root, val, getWidth() / 2, 50, getWidth() / 4);
            updateInfo();
        }).start();
    }

    private Node animateInsertRec(Node node, int val, int x, int y, int offset) {
        if (node == null) {
            Node newNode = new Node(val);
            newNode.x = x;
            newNode.y = y;

            treePanel.highlightNode(newNode);
            sleep(400);

            return newNode;
        }

        treePanel.highlightNode(node);
        sleep(400);

        if (val < node.value) {
            node.left = animateInsertRec(node.left, val, x - offset, y + 70, offset / 2);
        } else if (val > node.value) {
            node.right = animateInsertRec(node.right, val, x + offset, y + 70, offset / 2);
        }

        return node;
    }

    private void updateInfo() {
        SwingUtilities.invokeLater(() -> {
            info.setText("Inorder: " + bst.inorder(bst.root)
                    + " | Height: " + bst.height(bst.root));
            treePanel.repaint();
        });
    }

    private void sleep(int ms) {
        try { Thread.sleep(ms); } catch (Exception ignored) {}
    }

    // 🎨 Drawing Panel
    class TreePanel extends JPanel {
        private Node highlighted;

        void highlightNode(Node n) {
            highlighted = n;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawTree(g, bst.root);
        }

        private void drawTree(Graphics g, Node node) {
            if (node == null) return;

            g.setColor(Color.BLACK);

            if (node.left != null) {
                g.drawLine(node.x, node.y, node.left.x, node.left.y);
                drawTree(g, node.left);
            }

            if (node.right != null) {
                g.drawLine(node.x, node.y, node.right.x, node.right.y);
                drawTree(g, node.right);
            }

            // Highlight animation
            if (node == highlighted)
                g.setColor(Color.ORANGE);
            else
                g.setColor(Color.GREEN);

            g.fillOval(node.x - 15, node.y - 15, 30, 30);

            g.setColor(Color.BLACK);
            g.drawString(node.value + "", node.x - 7, node.y + 5);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BSTVisualizer::new);
    }
}
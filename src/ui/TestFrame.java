package ui;

import javax.swing.JFrame;
import javax.swing.JLabel;

public class TestFrame extends JFrame {

    public TestFrame() {
        setTitle("Swing Test");
        setSize(300, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(new JLabel("Swing is working!", JLabel.CENTER));
    }

    public static void main(String[] args) {
        TestFrame frame = new TestFrame();
        frame.setVisible(true);
    }
}
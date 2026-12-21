package ui;

import javax.swing.*;

public class NurseFrame extends JFrame {

    public NurseFrame() {
        setTitle("Nurse Dashboard");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel label = new JLabel("Welcome, Nurse", SwingConstants.CENTER);
        add(label);

        setVisible(true);
    }
}
package ui;

import model.Referral;
import service.ReferralService;

import javax.swing.*;
import java.awt.*;

public class GPFrame extends JFrame {

    private final ReferralService referralService;

    public GPFrame() {
        this.referralService = ReferralService.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("GP Dashboard");
        setSize(450, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel label = new JLabel("Welcome, GP", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(label, BorderLayout.NORTH);

        JButton referralButton = new JButton("Create Referral");
        referralButton.addActionListener(e -> createReferral());
        panel.add(referralButton, BorderLayout.CENTER);

        add(panel);
        setVisible(true);
    }

    private void createReferral() {
        JTextField patientIdField = new JTextField();
        JTextField fromClinicianField = new JTextField("C001"); // use a real clinician id, not "GP"
        JTextField toClinicianField = new JTextField();
        JTextField reasonField = new JTextField();
        JTextArea notesArea = new JTextArea(4, 20);

        Object[] fields = {
                "Patient ID:", patientIdField,
                "From Clinician ID:", fromClinicianField,
                "To Clinician ID:", toClinicianField,
                "Referral Reason:", reasonField,
                "Notes:", new JScrollPane(notesArea)
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Create Referral", JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String patientId = patientIdField.getText().trim();
        String fromClinician = fromClinicianField.getText().trim();
        String toClinician = toClinicianField.getText().trim();
        String reason = reasonField.getText().trim();
        String notes = notesArea.getText().trim();

        if (patientId.isEmpty() || fromClinician.isEmpty() || toClinician.isEmpty() || reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Patient ID, From, To, and Reason are required.");
            return;
        }

        Referral referral = new Referral(patientId, fromClinician, toClinician, reason, notes);
        referralService.saveReferral(referral);

        JOptionPane.showMessageDialog(this, "Referral created and saved to data/referrals.csv");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GPFrame::new);
    }
}
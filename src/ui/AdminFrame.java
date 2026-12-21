package ui;

import model.*;
import service.*;
import ui.table.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdminFrame extends JFrame {

    private final PatientService patientService = new PatientService();
    private final ClinicianService clinicianService = new ClinicianService();
    private final FacilityService facilityService = new FacilityService();
    private final AppointmentService appointmentService = new AppointmentService();

    private final PrescriptionService prescriptionService = new PrescriptionService();

    public AdminFrame() {
        setTitle("Admin Dashboard");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        initComponents();

        setVisible(true);
    }

    private void initComponents() {
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Appointments", createAppointmentsPanel());
        tabbedPane.addTab("Facilities", createFacilitiesPanel());
        tabbedPane.addTab("Clinicians", createCliniciansPanel());
        tabbedPane.addTab("Patients", createPatientsPanel());
        tabbedPane.addTab("Referrals", createReferralsPanel());
        tabbedPane.addTab("Prescriptions", createPrescriptionsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // =====================================================
    // Shared helper: Search + Table + Refresh (+ optional extra buttons)
    // =====================================================
    private JPanel buildSearchTableRefreshPanel(
            JTable table,
            TableRowSorter<? extends TableModel> sorter,
            Runnable refreshAction,
            List<JButton> extraButtons
    ) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Search bar
        JTextField searchField = new JTextField();
        JLabel searchLabel = new JLabel("Search:");

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        topPanel.add(searchLabel, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = searchField.getText();
                sorter.setRowFilter(text.trim().isEmpty()
                        ? null
                        : RowFilter.regexFilter("(?i)" + text));
            }
        });

        // Table scroll
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Bottom buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        if (extraButtons != null) {
            for (JButton b : extraButtons) {
                bottomPanel.add(b);
            }
        }

        JButton refreshBtn = new JButton("Refresh");
        bottomPanel.add(refreshBtn);

        // ✅ one-line refresh consistency
        refreshBtn.addActionListener(e -> refreshAction.run());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Convenience overload (keeps your old calls working)
    private JPanel buildSearchTableRefreshPanel(
            JTable table,
            TableRowSorter<? extends TableModel> sorter,
            Runnable refreshAction,
            JButton extraButtonOrNull
    ) {
        List<JButton> buttons = new ArrayList<>();
        if (extraButtonOrNull != null) buttons.add(extraButtonOrNull);
        return buildSearchTableRefreshPanel(table, sorter, refreshAction, buttons);
    }

    // =====================================================
    // APPOINTMENTS TAB
    // =====================================================
    private JPanel createAppointmentsPanel() {

        List<Appointment> appointments = appointmentService.loadAppointments();

        AppointmentTableModel model = new AppointmentTableModel(appointments);
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableRowSorter<AppointmentTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // widths (13 cols: 0–12)
        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(170);
        table.getColumnModel().getColumn(8).setPreferredWidth(110);
        table.getColumnModel().getColumn(9).setPreferredWidth(220);
        table.getColumnModel().getColumn(10).setPreferredWidth(260);
        table.getColumnModel().getColumn(11).setPreferredWidth(110);
        table.getColumnModel().getColumn(12).setPreferredWidth(130);

        return buildSearchTableRefreshPanel(
                table,
                sorter,
                () -> model.setAppointments(appointmentService.loadAppointments()),
                (JButton) null
        );
    }

    // =====================================================
    // FACILITIES TAB
    // =====================================================
    private JPanel createFacilitiesPanel() {

        List<Facility> facilities = facilityService.loadFacilities();

        FacilityTableModel model = new FacilityTableModel(facilities);
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableRowSorter<FacilityTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // widths (7 cols)
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(220);

        return buildSearchTableRefreshPanel(
                table,
                sorter,
                () -> model.setFacilities(facilityService.loadFacilities()),
                (JButton) null
        );
    }

    // =====================================================
    // CLINICIANS TAB
    // =====================================================
    private JPanel createCliniciansPanel() {

        List<Clinician> clinicians = clinicianService.loadClinicians();

        ClinicianTableModel model = new ClinicianTableModel(clinicians);
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableRowSorter<ClinicianTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // widths (12 cols)
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(160);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(240);
        table.getColumnModel().getColumn(8).setPreferredWidth(100);
        table.getColumnModel().getColumn(9).setPreferredWidth(120);
        table.getColumnModel().getColumn(10).setPreferredWidth(130);
        table.getColumnModel().getColumn(11).setPreferredWidth(110);

        return buildSearchTableRefreshPanel(
                table,
                sorter,
                () -> model.setClinicians(clinicianService.loadClinicians()),
                (JButton) null
        );
    }

    // =====================================================
    // PATIENTS TAB (Add/Edit/Delete)
    // =====================================================
    private JPanel createPatientsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        List<Patient> patients = patientService.loadPatients();

        PatientTableModel model = new PatientTableModel(patients);
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableRowSorter<PatientTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // widths (15 cols)
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(50);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(120);
        table.getColumnModel().getColumn(8).setPreferredWidth(200);
        table.getColumnModel().getColumn(9).setPreferredWidth(260);
        table.getColumnModel().getColumn(10).setPreferredWidth(90);
        table.getColumnModel().getColumn(11).setPreferredWidth(180);
        table.getColumnModel().getColumn(12).setPreferredWidth(150);
        table.getColumnModel().getColumn(13).setPreferredWidth(130);
        table.getColumnModel().getColumn(14).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JTextField searchField = new JTextField();
        JLabel searchLabel = new JLabel("Search:");

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        topPanel.add(searchLabel, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = searchField.getText();
                sorter.setRowFilter(text.trim().isEmpty()
                        ? null
                        : RowFilter.regexFilter("(?i)" + text));
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit Selected");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton refreshBtn = new JButton("Refresh");

        bottomPanel.add(addBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(refreshBtn);

        addBtn.addActionListener(e -> {
            Patient created = showPatientDialog(null);
            if (created != null) {
                patientService.addPatient(created);
                model.setPatients(patientService.loadPatients());
            }
        });

        editBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow == -1) {
                JOptionPane.showMessageDialog(this, "Select a patient first.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            Patient selected = model.getPatientAt(modelRow);

            Patient updated = showPatientDialog(selected);
            if (updated != null) {
                patientService.updatePatient(updated);
                model.setPatients(patientService.loadPatients());
            }
        });

        deleteBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow == -1) {
                JOptionPane.showMessageDialog(this, "Select a patient first.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            Patient selected = model.getPatientAt(modelRow);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete patient " + selected.getId() + " ?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                patientService.deletePatientById(selected.getId());
                model.setPatients(patientService.loadPatients());
            }
        });

        refreshBtn.addActionListener(e -> model.setPatients(patientService.loadPatients()));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private Patient showPatientDialog(Patient existing) {
        JTextField id = new JTextField(existing == null ? "" : existing.getId());
        JTextField fn = new JTextField(existing == null ? "" : existing.getFirstName());
        JTextField ln = new JTextField(existing == null ? "" : existing.getLastName());
        JTextField dob = new JTextField(existing == null ? "" : String.valueOf(existing.getDateOfBirth()));
        JTextField nhs = new JTextField(existing == null ? "" : existing.getNhsNumber());
        JTextField gender = new JTextField(existing == null ? "" : existing.getGender());
        JTextField phone = new JTextField(existing == null ? "" : existing.getPhoneNumber());
        JTextField email = new JTextField(existing == null ? "" : existing.getEmail());
        JTextField address = new JTextField(existing == null ? "" : existing.getAddress());
        JTextField postcode = new JTextField(existing == null ? "" : existing.getPostcode());
        JTextField emName = new JTextField(existing == null ? "" : existing.getEmergencyContactName());
        JTextField emPhone = new JTextField(existing == null ? "" : existing.getEmergencyContactPhone());
        JTextField regDate = new JTextField(existing == null ? "" : String.valueOf(existing.getRegistrationDate()));
        JTextField gpId = new JTextField(existing == null ? "" : existing.getGpSurgeryId());

        if (existing != null) id.setEditable(false);

        Object[] fields = {
                "Patient ID:", id,
                "First Name:", fn,
                "Last Name:", ln,
                "Date of Birth (YYYY-MM-DD):", dob,
                "NHS Number:", nhs,
                "Gender:", gender,
                "Phone Number:", phone,
                "Email:", email,
                "Address:", address,
                "Postcode:", postcode,
                "Emergency Contact Name:", emName,
                "Emergency Contact Phone:", emPhone,
                "Registration Date (YYYY-MM-DD):", regDate,
                "GP Surgery ID:", gpId
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                existing == null ? "Add Patient" : "Edit Patient",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return null;

        try {
            return new Patient(
                    id.getText().trim(),
                    fn.getText().trim(),
                    ln.getText().trim(),
                    LocalDate.parse(dob.getText().trim()),
                    nhs.getText().trim(),
                    gender.getText().trim(),
                    phone.getText().trim(),
                    email.getText().trim(),
                    address.getText().trim(),
                    postcode.getText().trim(),
                    emName.getText().trim(),
                    emPhone.getText().trim(),
                    LocalDate.parse(regDate.getText().trim()),
                    gpId.getText().trim()
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid input.\nDates must be YYYY-MM-DD.\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    // =====================================================
    // ✅ REFERRALS TAB (Add + Search + Refresh + Delete)
    // =====================================================
    private JPanel createReferralsPanel() {

        List<Referral> referrals = ReferralService.getInstance().loadReferrals();

        ReferralTableModel model = new ReferralTableModel(referrals);
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // widths (9 cols)
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(220);
        table.getColumnModel().getColumn(8).setPreferredWidth(260);

        TableRowSorter<ReferralTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JButton addBtn = new JButton("Add Referral");
        addBtn.addActionListener(e -> {
            Referral created = showReferralDialog();
            if (created != null) {
                ReferralService.getInstance().saveReferral(created);
                model.setReferrals(ReferralService.getInstance().loadReferrals());

                JOptionPane.showMessageDialog(
                        this,
                        "Referral saved to:\n" + System.getProperty("user.dir") + "/data/referrals.csv"
                );
            }
        });

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow == -1) {
                JOptionPane.showMessageDialog(this, "Select a referral first.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(viewRow);
            Referral selected = model.getReferralAt(modelRow);
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Could not read selected referral. Try Refresh.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete referral " + selected.getReferralId() + " ?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                ReferralService.getInstance().deleteReferralById(selected.getReferralId());
                model.setReferrals(ReferralService.getInstance().loadReferrals());
            }
        });

        List<JButton> buttons = new ArrayList<>();
        buttons.add(addBtn);
        buttons.add(deleteBtn);

        return buildSearchTableRefreshPanel(
                table,
                sorter,
                () -> model.setReferrals(ReferralService.getInstance().loadReferrals()),
                buttons
        );
    }

    private Referral showReferralDialog() {
        JTextField patientId = new JTextField();
        JTextField referringClinicianId = new JTextField();
        JTextField referredToClinicianId = new JTextField();
        JTextField reason = new JTextField();
        JTextField notes = new JTextField();

        Object[] fields = {
                "Patient ID:", patientId,
                "Referring Clinician ID:", referringClinicianId,
                "Referred To Clinician ID:", referredToClinicianId,
                "Referral Reason:", reason,
                "Notes:", notes
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add Referral",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return null;

        if (patientId.getText().trim().isEmpty() ||
                referringClinicianId.getText().trim().isEmpty() ||
                referredToClinicianId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Patient ID + both Clinician IDs are required.");
            return null;
        }

        return new Referral(
                patientId.getText().trim(),
                referringClinicianId.getText().trim(),
                referredToClinicianId.getText().trim(),
                reason.getText().trim(),
                notes.getText().trim()
        );
    }

    // =====================================================
    // ✅ PRESCRIPTIONS TAB (Add + Search + Refresh + Delete)
    // =====================================================
    private JPanel createPrescriptionsPanel() {

        List<Prescription> prescriptions = prescriptionService.loadPrescriptions();

        PrescriptionTableModel model = new PrescriptionTableModel(prescriptions);
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableRowSorter<PrescriptionTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // widths (15 cols: 0–14)
        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(160);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);
        table.getColumnModel().getColumn(7).setPreferredWidth(120);
        table.getColumnModel().getColumn(8).setPreferredWidth(120);
        table.getColumnModel().getColumn(9).setPreferredWidth(120);
        table.getColumnModel().getColumn(10).setPreferredWidth(220);
        table.getColumnModel().getColumn(11).setPreferredWidth(200);
        table.getColumnModel().getColumn(12).setPreferredWidth(100);
        table.getColumnModel().getColumn(13).setPreferredWidth(120);
        table.getColumnModel().getColumn(14).setPreferredWidth(130);

        JButton addBtn = new JButton("Add Prescription");
        addBtn.addActionListener(e -> {
            Prescription created = showPrescriptionDialog();
            if (created != null) {
                prescriptionService.addPrescription(created);
                model.setPrescriptions(prescriptionService.loadPrescriptions());

                JOptionPane.showMessageDialog(
                        this,
                        "Prescription saved to:\n" + System.getProperty("user.dir") + "/data/prescriptions.csv"
                );
            }
        });

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow == -1) {
                JOptionPane.showMessageDialog(this, "Select a prescription first.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(viewRow);
            Prescription selected = model.getPrescriptionAt(modelRow);
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Could not read selected prescription. Try Refresh.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete prescription " + selected.getPrescriptionId() + " ?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                prescriptionService.deletePrescriptionById(selected.getPrescriptionId());
                model.setPrescriptions(prescriptionService.loadPrescriptions());
            }
        });

        List<JButton> buttons = new ArrayList<>();
        buttons.add(addBtn);
        buttons.add(deleteBtn);

        return buildSearchTableRefreshPanel(
                table,
                sorter,
                () -> model.setPrescriptions(prescriptionService.loadPrescriptions()),
                buttons
        );
    }

    /**
     * NOTE:
     * This assumes your Prescription model has the same 15-field constructor
     * you already use in PrescriptionService.loadPrescriptions().
     */
    private Prescription showPrescriptionDialog() {

        JTextField rxId = new JTextField();
        JTextField patientId = new JTextField();
        JTextField clinicianId = new JTextField();
        JTextField appointmentId = new JTextField(); // optional
        JTextField prescriptionDate = new JTextField(LocalDate.now().toString());
        JTextField medication = new JTextField();
        JTextField dosage = new JTextField();
        JTextField frequency = new JTextField();
        JTextField durationDays = new JTextField("28");
        JTextField quantity = new JTextField();
        JTextField instructions = new JTextField();
        JTextField pharmacy = new JTextField();
        JTextField status = new JTextField("Issued");
        JTextField issueDate = new JTextField(LocalDate.now().toString());
        JTextField collectionDate = new JTextField(); // optional

        Object[] fields = {
                "Prescription ID:", rxId,
                "Patient ID:", patientId,
                "Clinician ID:", clinicianId,
                "Appointment ID (optional):", appointmentId,
                "Prescription Date (YYYY-MM-DD):", prescriptionDate,
                "Medication:", medication,
                "Dosage:", dosage,
                "Frequency:", frequency,
                "Duration Days:", durationDays,
                "Quantity:", quantity,
                "Instructions:", instructions,
                "Pharmacy:", pharmacy,
                "Status:", status,
                "Issue Date (YYYY-MM-DD):", issueDate,
                "Collection Date (optional YYYY-MM-DD):", collectionDate
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add Prescription",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return null;

        try {
            if (rxId.getText().trim().isEmpty() ||
                    patientId.getText().trim().isEmpty() ||
                    clinicianId.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Prescription ID, Patient ID, Clinician ID are required.");
                return null;
            }

            LocalDate col = collectionDate.getText().trim().isEmpty()
                    ? null : LocalDate.parse(collectionDate.getText().trim());

            return new Prescription(
                    rxId.getText().trim(),
                    patientId.getText().trim(),
                    clinicianId.getText().trim(),
                    appointmentId.getText().trim(),
                    LocalDate.parse(prescriptionDate.getText().trim()),
                    medication.getText().trim(),
                    dosage.getText().trim(),
                    frequency.getText().trim(),
                    Integer.parseInt(durationDays.getText().trim()),
                    quantity.getText().trim(),
                    instructions.getText().trim(),
                    pharmacy.getText().trim(),
                    status.getText().trim(),
                    LocalDate.parse(issueDate.getText().trim()),
                    col
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid input.\nDates must be YYYY-MM-DD.\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return null;
        }
    }
}
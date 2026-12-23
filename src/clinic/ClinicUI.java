package clinic;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClinicUI extends JFrame {
    private final ClinicSystem system;

    // Color Palette (Modern Medical Theme)
    private static final Color BG_MAIN = new Color(241, 246, 250);
    private static final Color CARD_BG = new Color(255, 255, 255, 238);
    private static final Color PRIMARY = new Color(13, 110, 138);
    private static final Color PRIMARY_DARK = new Color(10, 82, 104);
    private static final Color SECONDARY = new Color(71, 85, 105);
    private static final Color ACCENT_GREEN = new Color(21, 128, 61);
    private static final Color ACCENT_RED = new Color(185, 28, 28);
    private static final Color BORDER_COLOR = new Color(208, 220, 232);
    private static final Color TEXT_DARK = new Color(15, 23, 42);

    // Fonts
    private final String uiFontFamily;
    private final Font fontTitle;
    private final Font fontSection;
    private final Font fontLabel;
    private final Font fontButton;
    private final Font fontTab;
    private final Font fontMono;

    // Session components
    private JTextField emailField;
    private JPasswordField passwordField;
    private JLabel sessionStatusLabel;

    // Patient components
    private JTextField patientNameField;
    private JTextField patientPhoneField;
    private JTextField patientAgeField;
    private JTextField patientSearchField;
    private JComboBox<Patient> patientComboBox;
    private JTextArea patientOutputArea;

    // Doctor components
    private JTextField doctorNameField;
    private JTextField doctorSpecialtyField;
    private JTextField doctorFeeField;
    private JTextField workStartField;
    private JTextField workEndField;
    private JComboBox<Doctor> doctorComboBox;
    private JTextArea doctorOutputArea;

    // Appointment components
    private JComboBox<Patient> apptPatientCombo;
    private JComboBox<Doctor> apptDoctorCombo;
    private JTextField apptDateField;
    private JTextField apptTimeField;
    private JTextField discountField;
    private JTextField notesField;
    private JComboBox<Appointment> appointmentComboBox;
    private JTextArea appointmentOutputArea;

    public ClinicUI() {
        applyLookAndFeel();
        this.system = new ClinicSystem();

        this.uiFontFamily = resolveBestFont(
                Arrays.asList("Bahnschrift", "Segoe UI", "Calibri", "Tahoma", "Dialog"),
                "Dialog"
        );
        String monoFamily = resolveBestFont(
                Arrays.asList("Cascadia Mono", "Consolas", "Monospaced"),
                "Monospaced"
        );

        this.fontTitle = new Font(uiFontFamily, Font.BOLD, 22);
        this.fontSection = new Font(uiFontFamily, Font.BOLD, 15);
        this.fontLabel = new Font(uiFontFamily, Font.PLAIN, 14);
        this.fontButton = new Font(uiFontFamily, Font.BOLD, 13);
        this.fontTab = new Font(uiFontFamily, Font.BOLD, 14);
        this.fontMono = new Font(monoFamily, Font.PLAIN, 13);

        setTitle("Clinic System — SE430");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(880, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        StethoscopeBackgroundPanel mainCanvas = new StethoscopeBackgroundPanel(new BorderLayout());
        mainCanvas.setBorder(new EmptyBorder(0, 0, 12, 0));

        mainCanvas.add(createHeaderBanner(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(fontTab);
        tabbedPane.setOpaque(false);
        tabbedPane.setBorder(new EmptyBorder(10, 14, 4, 14));

        tabbedPane.addTab("  Session  ", createSessionPanel());
        tabbedPane.addTab("  Patients  ", createPatientsPanel());
        tabbedPane.addTab("  Doctors  ", createDoctorsPanel());
        tabbedPane.addTab("  Appointments  ", createAppointmentsPanel());

        mainCanvas.add(tabbedPane, BorderLayout.CENTER);
        add(mainCanvas, BorderLayout.CENTER);

        configureRenderers();
        refreshComboBoxes();
    }

    private void configureRenderers() {
        ListCellRenderer<Object> renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Patient p) {
                    setText(p.getFullName() + " (" + p.getPhoneNumber() + ")");
                } else if (value instanceof Doctor d) {
                    setText("Dr. " + d.getName() + " — " + d.getSpecialty() + " ($" + d.getConsultationFee() + ")");
                } else if (value instanceof Appointment a) {
                    String pName = a.getPatient() != null ? a.getPatient().getFullName() : "Patient";
                    String dName = a.getDoctor() != null ? a.getDoctor().getName() : "Doctor";
                    setText(a.getAppointmentId() + " | " + pName + " -> Dr. " + dName + " (" + a.getTime() + ") [" + a.getStatus() + "]");
                } else if (value == null) {
                    setText("");
                }
                return this;
            }
        };

        patientComboBox.setRenderer(renderer);
        apptPatientCombo.setRenderer(renderer);
        doctorComboBox.setRenderer(renderer);
        apptDoctorCombo.setRenderer(renderer);
        appointmentComboBox.setRenderer(renderer);
    }

    private String resolveBestFont(List<String> candidates, String fallback) {
        Set<String> installed = new HashSet<>(
                Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
        );
        for (String name : candidates) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return fallback;
    }

    private void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fallback to default LookAndFeel
        }
    }

    // Custom panel with stretched stethoscope, bandage, medical cross, and heartbeat line
    private static class StethoscopeBackgroundPanel extends JPanel {
        StethoscopeBackgroundPanel(LayoutManager layout) {
            super(layout);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int w = getWidth();
            int h = getHeight();

            GradientPaint bgGrad = new GradientPaint(
                    0, 0, BG_MAIN,
                    w, h, new Color(220, 236, 246)
            );
            g2.setPaint(bgGrad);
            g2.fillRect(0, 0, w, h);

            drawStretchedStethoscope(g2, w, h);
            drawBandage(g2, w * 0.84, h * 0.24, Math.min(w, h) * 0.14, -28);
            drawMedicalCross(g2, w * 0.08, h * 0.78, Math.min(w, h) * 0.09);
            drawHeartbeatLine(g2, w * 0.52, h * 0.88, w * 0.40, Math.min(w, h) * 0.05);

            g2.dispose();
        }

        private void drawStretchedStethoscope(Graphics2D g2, int w, int h) {
            Color strokeColor = new Color(13, 110, 138, 44);
            Color fillAccent = new Color(13, 110, 138, 28);

            float thickness = Math.max(6.0f, Math.min(w, h) * 0.014f);
            g2.setStroke(new BasicStroke(
                    thickness,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));
            g2.setColor(strokeColor);

            double leftEarX = w * 0.10;
            double leftEarY = h * 0.24;
            double rightEarX = w * 0.19;
            double rightEarY = h * 0.20;

            double joinX = w * 0.17;
            double joinY = h * 0.44;

            Path2D leftArm = new Path2D.Double();
            leftArm.moveTo(leftEarX, leftEarY);
            leftArm.curveTo(
                    w * 0.09, h * 0.36,
                    w * 0.13, h * 0.41,
                    joinX, joinY
            );
            g2.draw(leftArm);

            Path2D rightArm = new Path2D.Double();
            rightArm.moveTo(rightEarX, rightEarY);
            rightArm.curveTo(
                    w * 0.21, h * 0.34,
                    w * 0.19, h * 0.40,
                    joinX, joinY
            );
            g2.draw(rightArm);

            double earR = Math.max(7.0, Math.min(w, h) * 0.015);
            g2.setColor(fillAccent);
            g2.fill(new Ellipse2D.Double(leftEarX - earR, leftEarY - earR, earR * 2, earR * 2));
            g2.fill(new Ellipse2D.Double(rightEarX - earR, rightEarY - earR, earR * 2, earR * 2));
            g2.setColor(strokeColor);
            g2.draw(new Ellipse2D.Double(leftEarX - earR, leftEarY - earR, earR * 2, earR * 2));
            g2.draw(new Ellipse2D.Double(rightEarX - earR, rightEarY - earR, earR * 2, earR * 2));

            double chestX = w * 0.88;
            double chestY = h * 0.56;

            Path2D stretchedTube = new Path2D.Double();
            stretchedTube.moveTo(joinX, joinY);
            stretchedTube.curveTo(
                    w * 0.15, h * 0.94,
                    w * 0.68, h * 0.96,
                    chestX, chestY + Math.min(w, h) * 0.055
            );
            g2.draw(stretchedTube);

            double rOuter = Math.max(26.0, Math.min(w, h) * 0.055);
            double rInner = rOuter * 0.65;

            g2.setColor(fillAccent);
            g2.fill(new Ellipse2D.Double(chestX - rOuter, chestY - rOuter, rOuter * 2, rOuter * 2));

            g2.setColor(strokeColor);
            g2.draw(new Ellipse2D.Double(chestX - rOuter, chestY - rOuter, rOuter * 2, rOuter * 2));
            g2.draw(new Ellipse2D.Double(chestX - rInner, chestY - rInner, rInner * 2, rInner * 2));
        }

        private void drawBandage(Graphics2D g2, double cx, double cy, double len, double angleDeg) {
            Graphics2D gCopy = (Graphics2D) g2.create();
            gCopy.translate(cx, cy);
            gCopy.rotate(Math.toRadians(angleDeg));

            double height = len * 0.36;
            double padSize = height * 0.52;

            Color fill = new Color(13, 110, 138, 28);
            Color border = new Color(13, 110, 138, 48);
            Color dotColor = new Color(13, 110, 138, 42);

            RoundRectangle2D body = new RoundRectangle2D.Double(
                    -len / 2.0, -height / 2.0, len, height, height, height
            );
            gCopy.setColor(fill);
            gCopy.fill(body);

            gCopy.setStroke(new BasicStroke(2.2f));
            gCopy.setColor(border);
            gCopy.draw(body);

            // Center gauze pad
            RoundRectangle2D pad = new RoundRectangle2D.Double(
                    -padSize / 2.0, -padSize / 2.0, padSize, padSize, 6, 6
            );
            gCopy.draw(pad);

            // Perforation dots on left and right sides
            gCopy.setColor(dotColor);
            double[] offsetsX = {-len * 0.31, -len * 0.23, len * 0.23, len * 0.31};
            double[] offsetsY = {-height * 0.16, 0, height * 0.16};
            for (double dx : offsetsX) {
                for (double dy : offsetsY) {
                    gCopy.fill(new Ellipse2D.Double(dx - 1.6, dy - 1.6, 3.2, 3.2));
                }
            }

            gCopy.dispose();
        }

        private void drawMedicalCross(Graphics2D g2, double cx, double cy, double size) {
            double arm = size * 0.34;
            double half = size / 2.0;

            Path2D cross = new Path2D.Double();
            cross.moveTo(cx - arm / 2.0, cy - half);
            cross.lineTo(cx + arm / 2.0, cy - half);
            cross.lineTo(cx + arm / 2.0, cy - arm / 2.0);
            cross.lineTo(cx + half, cy - arm / 2.0);
            cross.lineTo(cx + half, cy + arm / 2.0);
            cross.lineTo(cx + arm / 2.0, cy + arm / 2.0);
            cross.lineTo(cx + arm / 2.0, cy + half);
            cross.lineTo(cx - arm / 2.0, cy + half);
            cross.lineTo(cx - arm / 2.0, cy + arm / 2.0);
            cross.lineTo(cx - half, cy + arm / 2.0);
            cross.lineTo(cx - half, cy - arm / 2.0);
            cross.lineTo(cx - arm / 2.0, cy - arm / 2.0);
            cross.closePath();

            g2.setColor(new Color(21, 128, 61, 28));
            g2.fill(cross);
            g2.setStroke(new BasicStroke(2.2f));
            g2.setColor(new Color(21, 128, 61, 46));
            g2.draw(cross);
        }

        private void drawHeartbeatLine(Graphics2D g2, double startX, double baseY, double width, double amp) {
            Path2D ecg = new Path2D.Double();
            ecg.moveTo(startX, baseY);
            ecg.lineTo(startX + width * 0.25, baseY);
            ecg.lineTo(startX + width * 0.32, baseY - amp * 0.35);
            ecg.lineTo(startX + width * 0.38, baseY + amp * 0.95);
            ecg.lineTo(startX + width * 0.44, baseY - amp * 1.15);
            ecg.lineTo(startX + width * 0.50, baseY + amp * 0.45);
            ecg.lineTo(startX + width * 0.56, baseY);
            ecg.lineTo(startX + width, baseY);

            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(13, 110, 138, 42));
            g2.draw(ecg);
        }
    }

    private JPanel createHeaderBanner() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel title = new JLabel("Clinic Management System");
        title.setForeground(Color.WHITE);
        title.setFont(fontTitle);

        JLabel subtitle = new JLabel("SE430 Software Testing Project • SQLite & JUnit Ready");
        subtitle.setForeground(new Color(207, 250, 254));
        subtitle.setFont(new Font(uiFontFamily, Font.PLAIN, 13));

        JPanel textBox = new JPanel(new GridLayout(2, 1, 0, 2));
        textBox.setOpaque(false);
        textBox.add(title);
        textBox.add(subtitle);

        header.add(textBox, BorderLayout.WEST);
        return header;
    }

    private JPanel createCard(String titleText, LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(CARD_BG);
        card.setOpaque(true);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        if (titleText != null && !titleText.isEmpty() && layout instanceof BorderLayout) {
            JLabel lbl = new JLabel(titleText);
            lbl.setFont(fontSection);
            lbl.setForeground(PRIMARY_DARK);
            lbl.setBorder(new EmptyBorder(0, 0, 8, 0));
            card.add(lbl, BorderLayout.NORTH);
        }
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(fontLabel);
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JTextField makeTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(fontLabel);
        tf.setBackground(new Color(248, 250, 252));
        return tf;
    }

    private JButton makeButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(fontButton);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    private JScrollPane makeOutputArea(JTextArea area) {
        area.setEditable(false);
        area.setFont(fontMono);
        area.setBackground(new Color(15, 23, 42));
        area.setForeground(new Color(226, 232, 240));
        area.setCaretColor(Color.WHITE);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 4, 4, 4)
        ));
        return scroll;
    }

    private JPanel createSessionPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        JPanel card = createCard(null, new GridBagLayout());
        card.setPreferredSize(new Dimension(470, 280));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Staff Session & Authentication");
        heading.setFont(fontSection);
        heading.setForeground(PRIMARY_DARK);

        emailField = makeTextField(22);
        passwordField = new JPasswordField(22);
        passwordField.setFont(fontLabel);
        passwordField.setBackground(new Color(248, 250, 252));

        JButton loginBtn = makeButton("Login", PRIMARY);
        JButton logoutBtn = makeButton("Logout", SECONDARY);

        sessionStatusLabel = new JLabel("Status: Logged Out");
        sessionStatusLabel.setFont(fontButton);
        sessionStatusLabel.setForeground(ACCENT_RED);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(heading, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        card.add(makeLabel("Email:"), gbc);
        gbc.gridx = 1;
        card.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        card.add(makeLabel("Password (min 8):"), gbc);
        gbc.gridx = 1;
        card.add(passwordField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(loginBtn);
        btnPanel.add(logoutBtn);

        gbc.gridx = 1; gbc.gridy = 3;
        card.add(btnPanel, gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        card.add(sessionStatusLabel, gbc);

        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passwordField.getPassword());
            boolean ok = system.login(email, pass);
            if (ok) {
                sessionStatusLabel.setText("Status: Logged In (" + email.trim() + ")");
                sessionStatusLabel.setForeground(ACCENT_GREEN);
            } else {
                sessionStatusLabel.setText("Status: Login Failed (check email & length >= 8)");
                sessionStatusLabel.setForeground(ACCENT_RED);
            }
        });

        logoutBtn.addActionListener(e -> {
            system.logout();
            passwordField.setText("");
            sessionStatusLabel.setText("Status: Logged Out");
            sessionStatusLabel.setForeground(ACCENT_RED);
        });

        wrapper.add(card);
        return wrapper;
    }

    private JPanel createPatientsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        JPanel formCard = createCard("Register New Patient", new BorderLayout());
        JPanel formGrid = new JPanel(new GridLayout(4, 2, 10, 8));
        formGrid.setOpaque(false);

        patientNameField = makeTextField(15);
        patientPhoneField = makeTextField(15);
        patientAgeField = makeTextField(15);
        JButton registerBtn = makeButton("Register Patient", PRIMARY);

        formGrid.add(makeLabel("Full Name:"));
        formGrid.add(patientNameField);
        formGrid.add(makeLabel("Phone (10 digits):"));
        formGrid.add(patientPhoneField);
        formGrid.add(makeLabel("Age (1–120):"));
        formGrid.add(patientAgeField);
        formGrid.add(new JLabel(""));
        formGrid.add(registerBtn);
        formCard.add(formGrid, BorderLayout.CENTER);

        JPanel actionsCard = createCard("Search & Visit History", new BorderLayout());
        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actionsRow.setOpaque(false);

        patientSearchField = makeTextField(14);
        JButton searchBtn = makeButton("Search", SECONDARY);
        patientComboBox = new JComboBox<>();
        patientComboBox.setFont(fontLabel);
        patientComboBox.setPreferredSize(new Dimension(210, 32));
        JButton historyBtn = makeButton("View History", ACCENT_GREEN);

        actionsRow.add(makeLabel("Keyword:"));
        actionsRow.add(patientSearchField);
        actionsRow.add(searchBtn);
        actionsRow.add(makeLabel("Patient:"));
        actionsRow.add(patientComboBox);
        actionsRow.add(historyBtn);
        actionsCard.add(actionsRow, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout(10, 10));
        topContainer.setOpaque(false);
        topContainer.add(formCard, BorderLayout.NORTH);
        topContainer.add(actionsCard, BorderLayout.SOUTH);

        patientOutputArea = new JTextArea(9, 50);

        registerBtn.addActionListener(e -> {
            try {
                int age = Integer.parseInt(patientAgeField.getText().trim());
                String result = system.registerPatient(
                        patientNameField.getText(),
                        patientPhoneField.getText().trim(),
                        age
                );
                appendLine(patientOutputArea, result);
                if ("Patient registered successfully".equals(result)) {
                    patientNameField.setText("");
                    patientPhoneField.setText("");
                    patientAgeField.setText("");
                    refreshComboBoxes();
                }
            } catch (NumberFormatException ex) {
                appendLine(patientOutputArea, "Error: Age must be a valid integer.");
            }
        });

        searchBtn.addActionListener(e -> {
            List<Patient> found = system.searchPatient(patientSearchField.getText());
            if (found.isEmpty()) {
                appendLine(patientOutputArea, "No matching patients found.");
            } else {
                appendLine(patientOutputArea, "--- Search Results ---");
                for (Patient p : found) {
                    appendLine(patientOutputArea, p.getFullName() + " | Phone: " + p.getPhoneNumber() + " | Age: " + p.getAge());
                }
            }
        });

        historyBtn.addActionListener(e -> {
            Patient selected = (Patient) patientComboBox.getSelectedItem();
            if (selected == null) {
                appendLine(patientOutputArea, "Select a patient first.");
                return;
            }
            List<Appointment> history = system.viewPatientHistory(selected);
            appendLine(patientOutputArea, "--- Past Visits for " + selected.getFullName() + " ---");
            if (history.isEmpty()) {
                appendLine(patientOutputArea, "No completed or cancelled visits.");
            } else {
                for (Appointment a : history) {
                    appendLine(patientOutputArea, a.getAppointmentId() + " | " + a.getDate() + " | Status: " + a.getStatus() + " | Notes: " + a.getNotes());
                }
            }
        });

        panel.add(topContainer, BorderLayout.NORTH);
        panel.add(makeOutputArea(patientOutputArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDoctorsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        JPanel addCard = createCard("Add Doctor", new BorderLayout());
        JPanel addGrid = new JPanel(new GridLayout(4, 2, 10, 8));
        addGrid.setOpaque(false);

        doctorNameField = makeTextField(15);
        doctorSpecialtyField = makeTextField(15);
        doctorFeeField = makeTextField(15);
        JButton addDoctorBtn = makeButton("Add Doctor", PRIMARY);

        addGrid.add(makeLabel("Doctor Name:"));
        addGrid.add(doctorNameField);
        addGrid.add(makeLabel("Specialty:"));
        addGrid.add(doctorSpecialtyField);
        addGrid.add(makeLabel("Consultation Fee (> 0):"));
        addGrid.add(doctorFeeField);
        addGrid.add(new JLabel(""));
        addGrid.add(addDoctorBtn);
        addCard.add(addGrid, BorderLayout.CENTER);

        JPanel hoursCard = createCard("Working Hours", new BorderLayout());
        JPanel hoursRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        hoursRow.setOpaque(false);

        doctorComboBox = new JComboBox<>();
        doctorComboBox.setFont(fontLabel);
        doctorComboBox.setPreferredSize(new Dimension(240, 32));
        workStartField = makeTextField(6);
        workStartField.setText("09:00");
        workEndField = makeTextField(6);
        workEndField.setText("17:00");
        JButton setHoursBtn = makeButton("Set Hours (HH:mm)", SECONDARY);

        hoursRow.add(makeLabel("Doctor:"));
        hoursRow.add(doctorComboBox);
        hoursRow.add(makeLabel("Start:"));
        hoursRow.add(workStartField);
        hoursRow.add(makeLabel("End:"));
        hoursRow.add(workEndField);
        hoursRow.add(setHoursBtn);
        hoursCard.add(hoursRow, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout(10, 10));
        topContainer.setOpaque(false);
        topContainer.add(addCard, BorderLayout.NORTH);
        topContainer.add(hoursCard, BorderLayout.SOUTH);

        doctorOutputArea = new JTextArea(9, 50);

        addDoctorBtn.addActionListener(e -> {
            try {
                double fee = Double.parseDouble(doctorFeeField.getText().trim());
                String res = system.addDoctor(
                        doctorNameField.getText(),
                        doctorSpecialtyField.getText(),
                        fee
                );
                appendLine(doctorOutputArea, res);
                if ("Doctor added successfully".equals(res)) {
                    doctorNameField.setText("");
                    doctorSpecialtyField.setText("");
                    doctorFeeField.setText("");
                    refreshComboBoxes();
                }
            } catch (NumberFormatException ex) {
                appendLine(doctorOutputArea, "Error: Fee must be a valid number.");
            }
        });

        setHoursBtn.addActionListener(e -> {
            Doctor doc = (Doctor) doctorComboBox.getSelectedItem();
            if (doc == null) {
                appendLine(doctorOutputArea, "Select a doctor first.");
                return;
            }
            try {
                LocalTime start = LocalTime.parse(workStartField.getText().trim());
                LocalTime end = LocalTime.parse(workEndField.getText().trim());
                boolean ok = system.setDoctorWorkingHours(doc, start, end);
                appendLine(doctorOutputArea, ok
                        ? "Working hours updated for " + doc.getName() + " (" + start + " - " + end + ")"
                        : "Invalid working hours (start must be before end).");
            } catch (DateTimeParseException ex) {
                appendLine(doctorOutputArea, "Error: Use HH:mm format (e.g., 09:00).");
            }
        });

        panel.add(topContainer, BorderLayout.NORTH);
        panel.add(makeOutputArea(doctorOutputArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        JPanel bookCard = createCard("Book Appointment", new BorderLayout());
        JPanel bookGrid = new JPanel(new GridLayout(5, 2, 10, 6));
        bookGrid.setOpaque(false);

        apptPatientCombo = new JComboBox<>();
        apptPatientCombo.setFont(fontLabel);
        apptDoctorCombo = new JComboBox<>();
        apptDoctorCombo.setFont(fontLabel);
        apptDateField = makeTextField(12);
        apptDateField.setText(LocalDate.now().toString());
        apptTimeField = makeTextField(12);
        apptTimeField.setText("10:00");
        JButton bookBtn = makeButton("Book Appointment", PRIMARY);

        bookGrid.add(makeLabel("Patient:"));
        bookGrid.add(apptPatientCombo);
        bookGrid.add(makeLabel("Doctor:"));
        bookGrid.add(apptDoctorCombo);
        bookGrid.add(makeLabel("Date (YYYY-MM-DD):"));
        bookGrid.add(apptDateField);
        bookGrid.add(makeLabel("Time (HH:mm):"));
        bookGrid.add(apptTimeField);
        bookGrid.add(new JLabel(""));
        bookGrid.add(bookBtn);
        bookCard.add(bookGrid, BorderLayout.CENTER);

        JPanel manageCard = createCard("Manage Appointment & Billing", new BorderLayout());
        JPanel manageStack = new JPanel(new GridLayout(3, 1, 6, 6));
        manageStack.setOpaque(false);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row1.setOpaque(false);
        appointmentComboBox = new JComboBox<>();
        appointmentComboBox.setFont(fontLabel);
        appointmentComboBox.setPreferredSize(new Dimension(320, 32));
        JButton checkInBtn = makeButton("Check In", ACCENT_GREEN);
        JButton cancelBtn = makeButton("Cancel", ACCENT_RED);
        JButton scheduleBtn = makeButton("Daily Schedule", SECONDARY);
        row1.add(makeLabel("Appointment:"));
        row1.add(appointmentComboBox);
        row1.add(checkInBtn);
        row1.add(cancelBtn);
        row1.add(scheduleBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        notesField = makeTextField(26);
        JButton completeBtn = makeButton("Complete & Save Notes", PRIMARY);
        row2.add(makeLabel("Notes:"));
        row2.add(notesField);
        row2.add(completeBtn);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row3.setOpaque(false);
        discountField = makeTextField(6);
        discountField.setText("0");
        JButton feeBtn = makeButton("Calculate Fee", SECONDARY);
        row3.add(makeLabel("Discount % (0–50):"));
        row3.add(discountField);
        row3.add(feeBtn);

        manageStack.add(row1);
        manageStack.add(row2);
        manageStack.add(row3);
        manageCard.add(manageStack, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout(10, 10));
        topContainer.setOpaque(false);
        topContainer.add(bookCard, BorderLayout.NORTH);
        topContainer.add(manageCard, BorderLayout.SOUTH);

        appointmentOutputArea = new JTextArea(7, 50);

        bookBtn.addActionListener(e -> {
            Patient p = (Patient) apptPatientCombo.getSelectedItem();
            Doctor d = (Doctor) apptDoctorCombo.getSelectedItem();
            try {
                LocalDate date = LocalDate.parse(apptDateField.getText().trim());
                LocalTime time = LocalTime.parse(apptTimeField.getText().trim());
                String res = system.bookAppointment(p, d, date, time);
                appendLine(appointmentOutputArea, "Booking: " + res);
                if ("Confirmed".equals(res)) {
                    refreshComboBoxes();
                }
            } catch (DateTimeParseException ex) {
                appendLine(appointmentOutputArea, "Error: Invalid date (YYYY-MM-DD) or time (HH:mm).");
            }
        });

        checkInBtn.addActionListener(e -> {
            Appointment a = (Appointment) appointmentComboBox.getSelectedItem();
            appendLine(appointmentOutputArea, "Check-in: " + system.checkInPatient(a));
            appointmentComboBox.repaint();
        });

        cancelBtn.addActionListener(e -> {
            Appointment a = (Appointment) appointmentComboBox.getSelectedItem();
            appendLine(appointmentOutputArea, "Cancel: " + system.cancelAppointment(a));
            appointmentComboBox.repaint();
        });

        scheduleBtn.addActionListener(e -> {
            Doctor d = (Doctor) apptDoctorCombo.getSelectedItem();
            try {
                LocalDate date = LocalDate.parse(apptDateField.getText().trim());
                List<Appointment> list = system.getDailySchedule(d, date);
                appendLine(appointmentOutputArea, "--- Daily Schedule (" + date + ") ---");
                if (list.isEmpty()) {
                    appendLine(appointmentOutputArea, "No appointments.");
                } else {
                    for (Appointment a : list) {
                        appendLine(appointmentOutputArea, a.getTime() + " | " + a.getAppointmentId() + " | " + a.getPatient().getFullName() + " | " + a.getStatus());
                    }
                }
            } catch (DateTimeParseException ex) {
                appendLine(appointmentOutputArea, "Error: Invalid date format.");
            }
        });

        completeBtn.addActionListener(e -> {
            Appointment a = (Appointment) appointmentComboBox.getSelectedItem();
            String res = system.completeAppointmentAndAddNotes(a, notesField.getText());
            appendLine(appointmentOutputArea, "Complete: " + res);
            appointmentComboBox.repaint();
        });

        feeBtn.addActionListener(e -> {
            Appointment a = (Appointment) appointmentComboBox.getSelectedItem();
            try {
                double discount = Double.parseDouble(discountField.getText().trim());
                double finalFee = system.calculateConsultationFee(a, discount);
                appendLine(appointmentOutputArea, "Final Fee: " + finalFee);
            } catch (NumberFormatException ex) {
                appendLine(appointmentOutputArea, "Error: Discount must be a number.");
            } catch (Exception ex) {
                appendLine(appointmentOutputArea, "Error: " + ex.getMessage());
            }
        });

        panel.add(topContainer, BorderLayout.NORTH);
        panel.add(makeOutputArea(appointmentOutputArea), BorderLayout.CENTER);
        return panel;
    }

    private void refreshComboBoxes() {
        Patient selectedPatient = (Patient) patientComboBox.getSelectedItem();
        Doctor selectedDoctor = (Doctor) doctorComboBox.getSelectedItem();
        Appointment selectedAppt = (Appointment) appointmentComboBox.getSelectedItem();

        patientComboBox.removeAllItems();
        apptPatientCombo.removeAllItems();
        for (Patient p : system.getPatients()) {
            patientComboBox.addItem(p);
            apptPatientCombo.addItem(p);
        }

        doctorComboBox.removeAllItems();
        apptDoctorCombo.removeAllItems();
        for (Doctor d : system.getDoctors()) {
            doctorComboBox.addItem(d);
            apptDoctorCombo.addItem(d);
        }

        appointmentComboBox.removeAllItems();
        for (Appointment a : system.getAppointments()) {
            appointmentComboBox.addItem(a);
        }

        if (selectedPatient != null) {
            patientComboBox.setSelectedItem(selectedPatient);
            apptPatientCombo.setSelectedItem(selectedPatient);
        }
        if (selectedDoctor != null) {
            doctorComboBox.setSelectedItem(selectedDoctor);
            apptDoctorCombo.setSelectedItem(selectedDoctor);
        }
        if (selectedAppt != null) {
            appointmentComboBox.setSelectedItem(selectedAppt);
        }
    }

    private void appendLine(JTextArea area, String text) {
        area.append(text + "\n");
        area.setCaretPosition(area.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ClinicUI ui = new ClinicUI();
            ui.setVisible(true);
        });
    }
}

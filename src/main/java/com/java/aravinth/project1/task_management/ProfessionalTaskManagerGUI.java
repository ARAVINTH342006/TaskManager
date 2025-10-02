package com.java.aravinth.project1.task_management;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class ProfessionalTaskManagerGUI {
    private static final String URL = "jdbc:mysql://localhost:3306/task_manager";
    private static final String USER = "root";
    private static final String PASSWORD = "aravinth2006";

    private static int currentUserId = -1;
    private static String currentUserName = "";

    // Color scheme
    private static final Color PRIMARY_COLOR = new Color(184, 32, 148);
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private static final Color ACCENT_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private static final Color CARD_COLOR = Color.WHITE;

    // Main frames
    private static JFrame loginFrame;
    private static JFrame mainFrame;

    // Components
    private static JTable taskTable;
    private static DefaultTableModel tableModel;
    private static JLabel welcomeLabel;
    private static JProgressBar overallProgressBar;
    private static JLabel progressLabel;

    public static void main(String[] args) {
        // Set system look and feel for native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            createLoginFrame();
        });

        SwingUtilities.invokeLater(() -> {
            createLoginFrame();
        });
    }

    private static void createLoginFrame() {
        loginFrame = new JFrame("TaskFlow Pro - Login");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(500, 600);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setLayout(new BorderLayout());

        // Background panel with gradient
        JPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));

        JLabel titleLabel = new JLabel("TaskFlow Pro", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JLabel subtitleLabel = new JLabel("AI-Powered Task Management", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.WHITE);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Login form card
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(CARD_COLOR);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(20, PRIMARY_COLOR),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        // Title at top
        JLabel loginTitle = new JLabel("Welcome Back", JLabel.CENTER);
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        loginTitle.setForeground(PRIMARY_COLOR);
        cardPanel.add(loginTitle, BorderLayout.NORTH);

        // Form fields in center
        JPanel formPanel = new JPanel(new GridLayout(2, 1, 10, 15));
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JTextField emailField = createStyledTextField();
        JPasswordField passwordField = createStyledPasswordField();

        formPanel.add(createInputPanel("Email", emailField));
        formPanel.add(createInputPanel("Password", passwordField));

        cardPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons at bottom
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        buttonPanel.setBackground(CARD_COLOR);

        JButton loginButton = createModernButton("Sign In", ACCENT_COLOR);
        JButton registerButton = createModernButton("Create Account", SECONDARY_COLOR);

        loginButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            performLogin(email, password);
        });

        registerButton.addActionListener(e -> showRegistrationDialog());

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        cardPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Center the card
        JPanel cardContainer = new JPanel(new GridBagLayout());
        cardContainer.setOpaque(false);
        cardContainer.add(cardPanel);

        mainPanel.add(cardContainer, BorderLayout.CENTER);

        loginFrame.add(mainPanel);

        // FOCUS FIX - Add this part
        loginFrame.setFocusable(true);

        // Force focus to email field with blinking cursor
        SwingUtilities.invokeLater(() -> {
            emailField.requestFocusInWindow();
            emailField.setCaretPosition(emailField.getText().length());
        });

        loginFrame.setVisible(true);
    }




    private static void createMainFrame() {
        mainFrame = new JFrame("🚀 TaskFlow Pro - " + currentUserName);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1400, 900);
        mainFrame.setLocationRelativeTo(null);

        // Create modern tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();


        // Dashboard Tab
        tabbedPane.addTab(" Dashboard", createDashboardPanel());

        // Task Management Tab
        tabbedPane.addTab("Tasks", createTaskManagementPanel());

        // Analytics Tab
        tabbedPane.addTab("Analytics", createAdvancedAnalyticsPanel());

        // AI Insights Tab
        tabbedPane.addTab("AI Insights", createAIAnalyticsPanel());

        mainFrame.add(tabbedPane);
        mainFrame.setVisible(true);
    }

    private static JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);

        welcomeLabel = new JLabel("Welcome back, " + currentUserName + "!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(PRIMARY_COLOR);

        JLabel dateLabel = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(Color.GRAY);

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setBackground(BACKGROUND_COLOR);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        Map<String, Object> stats = getDashboardStats();
        statsPanel.add(createStatCard("Total Tasks", stats.get("total").toString(), "📋", PRIMARY_COLOR));
        statsPanel.add(createStatCard("Completed", stats.get("completed").toString(), "✅", ACCENT_COLOR));
        statsPanel.add(createStatCard("Pending", stats.get("pending").toString(), "⏳", new Color(127, 16, 202)));
        statsPanel.add(createStatCard("Overdue", stats.get("overdue").toString(), "🚨", WARNING_COLOR));

        panel.add(statsPanel, BorderLayout.CENTER);

        // Progress and urgent tasks
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        bottomPanel.setBackground(BACKGROUND_COLOR);

        // Progress card
        JPanel progressCard = createModernCard("Overall Progress");
        progressCard.setLayout(new BorderLayout());

        overallProgressBar = new JProgressBar(0, 100);
        overallProgressBar.setValue((Integer) stats.get("completionRate"));
        overallProgressBar.setStringPainted(true);
        overallProgressBar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        overallProgressBar.setForeground(ACCENT_COLOR);
        overallProgressBar.setBackground(new Color(238, 119, 248));

        progressLabel = new JLabel(stats.get("completionRate") + "% Complete", JLabel.CENTER);
        progressLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        progressCard.add(overallProgressBar, BorderLayout.CENTER);
        progressCard.add(progressLabel, BorderLayout.SOUTH);

        // Urgent tasks card
        JPanel urgentCard = createModernCard("🚨 Urgent Tasks");
        urgentCard.setLayout(new BorderLayout());

        JTextArea urgentTasks = new JTextArea();
        urgentTasks.setEditable(false);
        urgentTasks.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        urgentTasks.setBackground(CARD_COLOR);

        List<String> urgentTasksList = getUrgentTasks();
        StringBuilder urgentText = new StringBuilder();
        for (String task : urgentTasksList) {
            urgentText.append("• ").append(task).append("\n");
        }
        if (urgentTasksList.isEmpty()) {
            urgentText.append("No urgent tasks! 🎉");
        }
        urgentTasks.setText(urgentText.toString());

        urgentCard.add(new JScrollPane(urgentTasks), BorderLayout.CENTER);

        bottomPanel.add(progressCard);
        bottomPanel.add(urgentCard);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createTaskManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header with action buttons
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);

        JLabel titleLabel = new JLabel("Task Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setForeground(PRIMARY_COLOR);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton addButton = createModernButton("Add Task", ACCENT_COLOR);
        JButton refreshButton = createModernButton("Refresh", SECONDARY_COLOR);

        addButton.addActionListener(e -> showAddTaskDialog());
        refreshButton.addActionListener(e -> loadTasks());

        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Task table
        String[] columnNames = {"ID", "Title", "Category", "Deadline", "Status", "Priority", "Days Left"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(35);
        taskTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        taskTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        taskTable.setShowGrid(true);
        taskTable.setGridColor(new Color(134, 202, 33));

        // Add custom renderer for priority and status
        taskTable.getColumnModel().getColumn(5).setCellRenderer(new PriorityRenderer());
        taskTable.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());

        JScrollPane tableScrollPane = new JScrollPane(taskTable);
        tableScrollPane.setBorder(new RoundBorder(10, new Color(128, 52, 52)));

        panel.add(tableScrollPane, BorderLayout.CENTER);

        // Action buttons panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBackground(BACKGROUND_COLOR);

        JButton updateButton = createModernButton("Update", SECONDARY_COLOR);
        JButton deleteButton = createModernButton("Delete", WARNING_COLOR);
        JButton completeButton = createModernButton("Complete", ACCENT_COLOR);
        JButton priorityButton = createModernButton("Priority", new Color(155, 89, 182));

        updateButton.addActionListener(e -> updateSelectedTask());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        completeButton.addActionListener(e -> markTaskComplete());
        priorityButton.addActionListener(e -> setTaskPriority());

        actionPanel.add(updateButton);
        actionPanel.add(deleteButton);
        actionPanel.add(completeButton);
        actionPanel.add(priorityButton);

        panel.add(actionPanel, BorderLayout.SOUTH);

        // Load initial tasks
        loadTasks();

        return panel;
    }

    private static JPanel createAdvancedAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Advanced Analytics & Performance Insights");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JTabbedPane analyticsTabs = new JTabbedPane();

        // Performance Charts
        analyticsTabs.addTab("Performance", createPerformanceChartsPanel());

        // Category Analysis
        analyticsTabs.addTab("Categories", createCategoryAnalysisPanel());

        // Timeline Analysis
        analyticsTabs.addTab("Timeline", createTimelineAnalysisPanel());

        panel.add(analyticsTabs, BorderLayout.CENTER);

        return panel;
    }

    private static JPanel createPerformanceChartsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
        panel.setBackground(BACKGROUND_COLOR);

        // Completion Rate Chart
        JPanel completionPanel = createModernCard("Completion Rate Trend");
        completionPanel.add(new SimpleChartPanel("Completion", createCompletionRateChart()));

        // Priority Distribution
        JPanel priorityPanel = createModernCard("Priority Distribution");
        priorityPanel.add(new SimpleChartPanel("Priority", createPriorityChart()));

        // Status Distribution
        JPanel statusPanel = createModernCard("Task Status");
        statusPanel.add(new SimpleChartPanel("Status", createStatusChart()));

        // Performance Metrics
        JPanel metricsPanel = createModernCard("Performance Score");
        metricsPanel.add(new SimpleChartPanel("Performance", createPerformanceChart()));

        panel.add(completionPanel);
        panel.add(priorityPanel);
        panel.add(statusPanel);
        panel.add(metricsPanel);

        return panel;
    }

    private static JPanel createAIAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("AI-Powered Insights & Recommendations");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel insightsPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        insightsPanel.setBackground(BACKGROUND_COLOR);

        // AI Recommendations
        JPanel recommendationsCard = createModernCard("💡 Smart Recommendations");
        recommendationsCard.setLayout(new BorderLayout());

        JTextArea recommendationsArea = new JTextArea();
        recommendationsArea.setEditable(false);
        recommendationsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        recommendationsArea.setLineWrap(true);
        recommendationsArea.setWrapStyleWord(true);
        recommendationsArea.setBackground(CARD_COLOR);

        String recommendations = generateAIRecommendations();
        recommendationsArea.setText(recommendations);

        recommendationsCard.add(new JScrollPane(recommendationsArea), BorderLayout.CENTER);

        // Performance Analysis
        JPanel analysisCard = createModernCard("Performance Analysis");
        analysisCard.setLayout(new BorderLayout());

        JTextArea analysisArea = new JTextArea();
        analysisArea.setEditable(false);
        analysisArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        analysisArea.setLineWrap(true);
        analysisArea.setWrapStyleWord(true);
        analysisArea.setBackground(CARD_COLOR);

        String analysis = generateAIPerformanceAnalysis();
        analysisArea.setText(analysis);

        analysisCard.add(new JScrollPane(analysisArea), BorderLayout.CENTER);

        insightsPanel.add(recommendationsCard);
        insightsPanel.add(analysisCard);

        panel.add(insightsPanel, BorderLayout.CENTER);

        // Refresh button
        JButton refreshButton = createModernButton("Generate New Insights", ACCENT_COLOR);
        refreshButton.addActionListener(e -> {
            recommendationsArea.setText(generateAIRecommendations());
            analysisArea.setText(generateAIPerformanceAnalysis());
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Custom UI Components
    static class GradientPanel extends JPanel {
        public GradientPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, 0, h, SECONDARY_COLOR);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    static class RoundBorder implements javax.swing.border.Border {
        private int radius;
        private Color color;

        public RoundBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(this.radius+1, this.radius+1, this.radius+2, this.radius);
        }

        public boolean isBorderOpaque() {
            return true;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(color);
            g.drawRoundRect(x, y, width-1, height-1, radius, radius);
        }
    }

    static class PriorityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) {
                String priority = value.toString();
                switch (priority) {
                    case "High":
                        c.setBackground(new Color(184, 32, 148));
                        c.setForeground(WARNING_COLOR);
                        break;
                    case "Medium":
                        c.setBackground(new Color(68, 130, 221));
                        c.setForeground(new Color(1, 15, 60));
                        break;
                    case "Low":
                        c.setBackground(new Color(168, 205, 14));
                        c.setForeground(ACCENT_COLOR);
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                }
            }
            setFont(getFont().deriveFont(Font.BOLD));
            setHorizontalAlignment(SwingConstants.CENTER);
            return c;
        }
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) {
                String status = value.toString();
                switch (status) {
                    case "completed":
                        c.setBackground(new Color(64, 197, 64));
                        c.setForeground(ACCENT_COLOR);
                        break;
                    case "Overdue":
                        c.setBackground(new Color(44, 138, 84));
                        c.setForeground(WARNING_COLOR);
                        break;
                    case "Pending":
                        c.setBackground(new Color(236, 212, 81, 203));
                        c.setForeground(new Color(243, 156, 18));
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                }
            }
            setFont(getFont().deriveFont(Font.BOLD));
            setHorizontalAlignment(SwingConstants.CENTER);
            return c;
        }
    }

    static class SimpleChartPanel extends JPanel {
        private String title;
        private Map<String, Integer> data;

        public SimpleChartPanel(String title, Map<String, Integer> data) {
            this.title = title;
            this.data = data;
            setPreferredSize(new Dimension(300, 200));
            setBackground(CARD_COLOR);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Draw title
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2d.drawString(title, 10, 20);

            if (data.isEmpty()) return;

            // Simple bar chart implementation
            int barWidth = width / (data.size() * 2);
            int maxValue = Collections.max(data.values());
            if (maxValue == 0) maxValue = 1;

            int x = barWidth / 2;
            int colorIndex = 0;
            Color[] colors = {PRIMARY_COLOR, ACCENT_COLOR, WARNING_COLOR, new Color(155, 89, 182)};

            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int barHeight = (int) ((double) entry.getValue() / maxValue * (height - 60));
                g2d.setColor(colors[colorIndex % colors.length]);
                g2d.fillRect(x, height - barHeight - 40, barWidth, barHeight);

                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));

                // Draw label
                String label = entry.getKey();
                if (label.length() > 8) {
                    label = label.substring(0, 8) + ".";
                }
                g2d.drawString(label, x, height - 20);

                // Draw value
                g2d.drawString(String.valueOf(entry.getValue()), x, height - barHeight - 45);

                x += barWidth * 2;
                colorIndex++;
            }
        }
    }

    // UI Helper Methods
    private static JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(8, new Color(44, 138, 84)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private static JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(8, new Color(15, 250, 133)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private static JButton createModernButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new RoundBorder(8, color));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private static JPanel createInputPanel(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(CARD_COLOR);

        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        jLabel.setForeground(Color.DARK_GRAY);

        panel.add(jLabel, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private static JPanel createModernCard(String title) {
        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(15, new Color(12, 202, 250)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        if (title != null) {
            card.setLayout(new BorderLayout());
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(PRIMARY_COLOR);
            card.add(titleLabel, BorderLayout.NORTH);
        }

        return card;
    }

    private static JPanel createStatCard(String title, String value, String icon, Color color) {
        JPanel card = createModernCard(null);
        card.setLayout(new BorderLayout());

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);

        JPanel content = new JPanel();
        content.setBackground(CARD_COLOR);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(iconLabel);
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(valueLabel);
        content.add(Box.createRigidArea(new Dimension(0, 5)));
        content.add(titleLabel);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // Database and Business Logic Methods
    private static void performLogin(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(loginFrame, "Please enter both email and password!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                currentUserId = rs.getInt("id");
                currentUserName = rs.getString("name");
                JOptionPane.showMessageDialog(loginFrame, "Welcome back, " + currentUserName + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loginFrame.dispose();
                createMainFrame();
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Invalid email or password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(loginFrame, "Login Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void showRegistrationDialog() {
        JDialog registerDialog = new JDialog(loginFrame, "Create Account", true);
        registerDialog.setSize(400, 350);
        registerDialog.setLocationRelativeTo(loginFrame);
        registerDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField nameField = createStyledTextField();
        JTextField emailField = createStyledTextField();
        JPasswordField passwordField = createStyledPasswordField();

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton registerButton = createModernButton("Register", ACCENT_COLOR);
        JButton cancelButton = createModernButton("Cancel", SECONDARY_COLOR);

        registerButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(registerDialog, "Please fill all fields!");
                return;
            }

            if (register(name, email, password)) {
                JOptionPane.showMessageDialog(registerDialog, "Registration successful!");
                registerDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(registerDialog, "Registration failed!");
            }
        });

        cancelButton.addActionListener(e -> registerDialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        registerDialog.add(panel, BorderLayout.CENTER);
        registerDialog.add(buttonPanel, BorderLayout.SOUTH);
        registerDialog.setVisible(true);
    }

    private static boolean register(String name, String email, String password) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO users(name, email, password) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Registration Error: " + e.getMessage());
            return false;
        }
    }

    public static void showAddTaskDialog() {
        JDialog addDialog = new JDialog(mainFrame, "Add New Task", true);
        addDialog.setSize(400, 350);
        addDialog.setLocationRelativeTo(mainFrame);
        addDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField titleField = createStyledTextField();
        JTextField categoryField = createStyledTextField();
        JTextField deadlineField = createStyledTextField();
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});

        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Deadline (YYYY-MM-DD):"));
        panel.add(deadlineField);
        panel.add(new JLabel("Priority:"));
        panel.add(priorityCombo);

        JButton addButton = createModernButton("Add Task", ACCENT_COLOR);
        JButton cancelButton = createModernButton("Cancel", SECONDARY_COLOR);

        addButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String category = categoryField.getText().trim();
            String deadline = deadlineField.getText().trim();
            String priority = (String) priorityCombo.getSelectedItem();

            if (title.isEmpty() || category.isEmpty() || deadline.isEmpty()) {
                JOptionPane.showMessageDialog(addDialog, "Please fill all fields!");
                return;
            }

            if (addTask(title, category, deadline, priority)) {
                JOptionPane.showMessageDialog(addDialog, "Task added successfully!");
                loadTasks();
                addDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(addDialog, "Failed to add task!");
            }
        });

        cancelButton.addActionListener(e -> addDialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        addDialog.add(panel, BorderLayout.CENTER);
        addDialog.add(buttonPanel, BorderLayout.SOUTH);
        addDialog.setVisible(true);
    }

    private static boolean addTask(String title, String category, String deadline, String priority) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO tasks(user_id, title, category, deadline, priority) VALUES(?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ps.setString(2, title);
            ps.setString(3, category);
            ps.setString(4, deadline);
            ps.setString(5, priority);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding task: " + e.getMessage());
            return false;
        }
    }

    public static void loadTasks() {
        updateOverdueTasks();
        if (tableModel != null) {
            tableModel.setRowCount(0);
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT *, DATEDIFF(deadline, CURDATE()) as days_left FROM tasks WHERE user_id=? ORDER BY " +
                    "CASE priority WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 WHEN 'Low' THEN 3 ELSE 4 END, deadline";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("category"),
                        rs.getDate("deadline"),
                        rs.getString("status"),
                        rs.getString("priority"),
                        rs.getInt("days_left")
                };
                if (tableModel != null) {
                    tableModel.addRow(row);
                }
            }

            updateProgressMetrics();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading tasks: " + e.getMessage());
        }
    }

    public static void updateSelectedTask() {
        if (taskTable == null || tableModel == null) {
            JOptionPane.showMessageDialog(mainFrame, "Please wait for tasks to load!");
            return;
        }

        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a task to update!");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentTitle = (String) tableModel.getValueAt(selectedRow, 1);
        String currentCategory = (String) tableModel.getValueAt(selectedRow, 2);
        Object deadlineObj = tableModel.getValueAt(selectedRow, 3);
        String currentDeadline = deadlineObj != null ? deadlineObj.toString() : "";
        String currentPriority = (String) tableModel.getValueAt(selectedRow, 5);

        JDialog updateDialog = new JDialog(mainFrame, "Update Task", true);
        updateDialog.setSize(400, 350);
        updateDialog.setLocationRelativeTo(mainFrame);
        updateDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField titleField = new JTextField(currentTitle);
        JTextField categoryField = new JTextField(currentCategory);
        JTextField deadlineField = new JTextField(currentDeadline);
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        priorityCombo.setSelectedItem(currentPriority);

        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Deadline (YYYY-MM-DD):"));
        panel.add(deadlineField);
        panel.add(new JLabel("Priority:"));
        panel.add(priorityCombo);

        JButton updateButton = createModernButton("Update Task", ACCENT_COLOR);
        JButton cancelButton = createModernButton("Cancel", SECONDARY_COLOR);

        updateButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String category = categoryField.getText().trim();
            String deadline = deadlineField.getText().trim();
            String priority = (String) priorityCombo.getSelectedItem();

            if (title.isEmpty() || category.isEmpty() || deadline.isEmpty()) {
                JOptionPane.showMessageDialog(updateDialog, "Please fill all fields!");
                return;
            }

            if (updateTask(taskId, title, category, deadline, priority)) {
                JOptionPane.showMessageDialog(updateDialog, "Task updated successfully!");
                loadTasks();
                updateDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(updateDialog, "Failed to update task!");
            }
        });

        cancelButton.addActionListener(e -> updateDialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        updateDialog.add(panel, BorderLayout.CENTER);
        updateDialog.add(buttonPanel, BorderLayout.SOUTH);
        updateDialog.setVisible(true);
    }

    private static boolean updateTask(int taskId, String title, String category, String deadline, String priority) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE tasks SET title=?, category=?, deadline=?, priority=? WHERE id=? AND user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, category);
            ps.setString(3, deadline);
            ps.setString(4, priority);
            ps.setInt(5, taskId);
            ps.setInt(6, currentUserId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    public static void deleteSelectedTask() {
        if (taskTable == null || tableModel == null) {
            JOptionPane.showMessageDialog(mainFrame, "Please wait for tasks to load!");
            return;
        }

        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a task to delete!");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String taskTitle = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Are you sure you want to delete task: " + taskTitle + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (deleteTask(taskId)) {
                JOptionPane.showMessageDialog(mainFrame, "Task deleted successfully!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Failed to delete task!");
            }
        }
    }

    private static boolean deleteTask(int taskId) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "DELETE FROM tasks WHERE id=? AND user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, taskId);
            ps.setInt(2, currentUserId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    public static void markTaskComplete() {
        if (taskTable == null || tableModel == null) {
            JOptionPane.showMessageDialog(mainFrame, "Please wait for tasks to load!");
            return;
        }

        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a task to mark as complete!");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String taskTitle = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Mark task '" + taskTitle + "' as completed?",
                "Confirm Completion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (markStatusCompleted(taskId)) {
                JOptionPane.showMessageDialog(mainFrame, "Task marked as completed!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Failed to update task status!");
            }
        }
    }

    private static boolean markStatusCompleted(int taskId) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE tasks SET status='completed', completed_date=CURDATE() WHERE id=? AND user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, taskId);
            ps.setInt(2, currentUserId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    public static void setTaskPriority() {
        if (taskTable == null || tableModel == null) {
            JOptionPane.showMessageDialog(mainFrame, "Please wait for tasks to load!");
            return;
        }

        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a task to set priority!");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentPriority = (String) tableModel.getValueAt(selectedRow, 5);
        String taskTitle = (String) tableModel.getValueAt(selectedRow, 1);

        String[] priorities = {"High", "Medium", "Low"};
        String newPriority = (String) JOptionPane.showInputDialog(mainFrame,
                "Set priority for task: " + taskTitle,
                "Set Task Priority",
                JOptionPane.QUESTION_MESSAGE,
                null,
                priorities,
                currentPriority);

        if (newPriority != null && !newPriority.equals(currentPriority)) {
            if (updateTaskPriority(taskId, newPriority)) {
                JOptionPane.showMessageDialog(mainFrame, "Priority updated successfully!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Failed to update priority!");
            }
        }
    }

    private static boolean updateTaskPriority(int taskId, String priority) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE tasks SET priority=? WHERE id=? AND user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, priority);
            ps.setInt(2, taskId);
            ps.setInt(3, currentUserId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    public static void updateOverdueTasks() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE tasks SET status='Overdue' " +
                    "WHERE deadline < CURDATE() AND status='Pending' AND user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating overdue tasks: " + e.getMessage());
        }
    }

    private static void updateProgressMetrics() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed " +
                    "FROM tasks WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int total = rs.getInt("total");
                int completed = rs.getInt("completed");
                int percentage = total > 0 ? (completed * 100) / total : 0;

                if (overallProgressBar != null) {
                    overallProgressBar.setValue(percentage);
                }
                if (progressLabel != null) {
                    progressLabel.setText(percentage + "% Complete (" + completed + "/" + total + " tasks)");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating progress: " + e.getMessage());
        }
    }


    private static Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed, " +
                    "SUM(CASE WHEN status = 'Pending' THEN 1 ELSE 0 END) as pending, " +
                    "SUM(CASE WHEN status = 'Overdue' THEN 1 ELSE 0 END) as overdue " +
                    "FROM tasks WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                int completed = rs.getInt("completed");
                stats.put("total", total);
                stats.put("completed", completed);
                stats.put("pending", rs.getInt("pending"));
                stats.put("overdue", rs.getInt("overdue"));
                stats.put("completionRate", total > 0 ? (completed * 100) / total : 0);
            } else {
                // Default values if no tasks
                stats.put("total", 0);
                stats.put("completed", 0);
                stats.put("pending", 0);
                stats.put("overdue", 0);
                stats.put("completionRate", 0);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Default values on error
            stats.put("total", 0);
            stats.put("completed", 0);
            stats.put("pending", 0);
            stats.put("overdue", 0);
            stats.put("completionRate", 0);
        }
        return stats;
    }

    private static List<String> getUrgentTasks() {
        List<String> tasks = new ArrayList<>();
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT title, deadline FROM tasks WHERE user_id=? AND status='Pending' " +
                    "AND DATEDIFF(deadline, CURDATE()) <= 2 ORDER BY deadline LIMIT 5";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                tasks.add(rs.getString("title") + " (Due: " + rs.getDate("deadline") + ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }


    private static Map<String, Integer> createCompletionRateChart() {
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("Week 1", 65);
        data.put("Week 2", 78);
        data.put("Week 3", 82);
        data.put("Week 4", 75);
        return data;
    }

    private static Map<String, Integer> createPriorityChart() {
        Map<String, Integer> data = new HashMap<>();
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT priority, COUNT(*) as count FROM tasks WHERE user_id=? GROUP BY priority";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                data.put(rs.getString("priority"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    private static Map<String, Integer> createStatusChart() {
        Map<String, Integer> data = new HashMap<>();
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT status, COUNT(*) as count FROM tasks WHERE user_id=? GROUP BY status";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                data.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    private static Map<String, Integer> createPerformanceChart() {
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("Completion", 85);
        data.put("On Time", 78);
        data.put("Efficiency", 92);
        data.put("Quality", 88);
        return data;
    }

    // AI-Powered Analysis
    private static String generateAIRecommendations() {
        StringBuilder sb = new StringBuilder();
        sb.append(" AI RECOMMENDATIONS\n\n");

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Analyze task patterns
            String sql = "SELECT " +
                    "AVG(DATEDIFF(completed_date, created_date)) as avg_completion_time, " +
                    "COUNT(CASE WHEN DATEDIFF(completed_date, deadline) > 0 THEN 1 END) as missed_deadlines " +
                    "FROM tasks WHERE user_id=? AND status='completed'";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double avgTime = rs.getDouble("avg_completion_time");
                int missed = rs.getInt("missed_deadlines");

                sb.append("Performance Insights:\n");
                sb.append("Average completion time: ").append(String.format("%.1f", avgTime)).append(" days\n");
                sb.append("Missed deadlines: ").append(missed).append("\n\n");

                sb.append("Recommendations:\n");
                if (avgTime > 7) {
                    sb.append("• Break down larger tasks into smaller subtasks\n");
                }
                if (missed > 0) {
                    sb.append("• Set earlier internal deadlines\n");
                    sb.append("• Use the priority system more effectively\n");
                }

                sb.append("• Schedule focused work sessions for high-priority tasks\n");
                sb.append("• Review upcoming deadlines daily\n");
            } else {
                sb.append("Welcome to TaskFlow Pro!\n\n");
                sb.append("Getting Started:\n");
                sb.append("Add your first task using the 'Add Task' button\n");
                sb.append("Set priorities to organize your work\n");
                sb.append("Use categories to group related tasks\n");
                sb.append("Check the analytics tab for insights\n");
            }
        } catch (SQLException e) {
            sb.append("Error generating recommendations: ").append(e.getMessage());
        }

        return sb.toString();
    }

    private static String generateAIPerformanceAnalysis() {
        StringBuilder sb = new StringBuilder();
        sb.append("PERFORMANCE ANALYSIS\n\n");

        Map<String, Object> stats = getDashboardStats();
        int completionRate = (Integer) stats.get("completionRate");
        int overdue = (Integer) stats.get("overdue");

        sb.append("Current Status:\n");
        sb.append("• Completion Rate: ").append(completionRate).append("%\n");
        sb.append("• Overdue Tasks: ").append(overdue).append("\n");
        sb.append("• Productivity Score: ").append(calculateProductivityScore()).append("/10\n\n");

        sb.append("Trend Analysis:\n");
        if (completionRate >= 80) {
            sb.append("• Excellent performance! Keep up the great work!\n");
        } else if (completionRate >= 60) {
            sb.append("• Good progress! Focus on completing pending tasks.\n");
        } else {
            sb.append("• Need improvement. Prioritize task completion.\n");
        }

        if (overdue > 0) {
            sb.append("• ").append(overdue).append(" tasks are overdue. Address these immediately.\n");
        }

        return sb.toString();
    }

    // Additional UI panels
    private static JPanel createCategoryAnalysisPanel() {
        JPanel panel = createModernCard("Category Analysis");
        panel.setLayout(new BorderLayout());

        JTextArea analysisArea = new JTextArea();
        analysisArea.setEditable(false);
        analysisArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        analysisArea.setText("Category analysis will be displayed here...");

        panel.add(new JScrollPane(analysisArea), BorderLayout.CENTER);
        return panel;
    }

    private static JPanel createTimelineAnalysisPanel() {
        JPanel panel = createModernCard("Timeline Analysis");
        panel.setLayout(new BorderLayout());

        JTextArea timelineArea = new JTextArea();
        timelineArea.setEditable(false);
        timelineArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timelineArea.setText("Timeline analysis will be displayed here...");

        panel.add(new JScrollPane(timelineArea), BorderLayout.CENTER);
        return panel;
    }

    private static int calculateProductivityScore() {
        // Simple productivity score calculation
        Map<String, Object> stats = getDashboardStats();
        int completionRate = (Integer) stats.get("completionRate");
        int overdue = (Integer) stats.get("overdue");

        int score = completionRate / 10; // Base score from completion rate
        score -= overdue * 2; // Penalty for overdue tasks
        return Math.max(1, Math.min(10, score));
    }
}
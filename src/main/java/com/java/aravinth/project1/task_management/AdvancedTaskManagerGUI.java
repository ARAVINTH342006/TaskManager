package com.java.aravinth.project1.task_management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

public class AdvancedTaskManagerGUI {
    private static final String URL = "jdbc:mysql://localhost:3306/task_manager";
    private static final String USER = "root";
    private static final String PASSWORD = "aravinth2006";

    private static int currentUserId = -1;
    private static String currentUserName = "";

    // Main frames
    private static JFrame loginFrame;
    private static JFrame mainFrame;
    private static JFrame analyticsFrame;

    // Components
    private static JTextField emailField;
    private static JPasswordField passwordField;
    private static JTable taskTable;
    private static DefaultTableModel tableModel;
    private static JLabel welcomeLabel;
    private static JProgressBar overallProgressBar;
    private static JLabel progressLabel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            createLoginFrame();
        });
    }

    private static void createLoginFrame() {
        loginFrame = new JFrame("Advanced Task Manager - Login");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(500, 400);
        loginFrame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("Advanced Task Management System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 100, 200));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        formPanel.setBackground(new Color(240, 240, 240));

        formPanel.add(createStyledLabel("Email:"));
        emailField = new JTextField();
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(emailField);

        formPanel.add(createStyledLabel("Password:"));
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(240, 240, 240));

        JButton loginButton = createStyledButton("Login", new Color(70, 130, 180));
        JButton registerButton = createStyledButton("Register", new Color(34, 139, 34));
        JButton exitButton = createStyledButton("Exit", new Color(178, 34, 34));

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> showRegistrationDialog());
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        loginFrame.add(mainPanel);
        loginFrame.setVisible(true);
    }

    private static void createMainFrame() {
        mainFrame = new JFrame("Advanced Task Manager");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 800);
        mainFrame.setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Task Management Tab
        tabbedPane.addTab("Task Management", createTaskManagementPanel());

        // Analytics Tab
        tabbedPane.addTab("Analytics & Insights", createAnalyticsPanel());

        // Recommendations Tab
        tabbedPane.addTab("Smart Recommendations", createRecommendationsPanel());

        mainFrame.add(tabbedPane);
        mainFrame.setVisible(true);
    }

    private static JPanel createTaskManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        welcomeLabel = new JLabel("Welcome, " + currentUserName + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(0, 100, 200));

        // Progress panel
        JPanel progressPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        progressPanel.add(new JLabel("Overall Progress:"));
        overallProgressBar = new JProgressBar(0, 100);
        overallProgressBar.setPreferredSize(new Dimension(200, 20));
        overallProgressBar.setStringPainted(true);
        progressPanel.add(overallProgressBar);

        progressLabel = new JLabel("0% Complete");
        progressPanel.add(progressLabel);

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(progressPanel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Task table
        String[] columnNames = {"ID", "Title", "Category", "Deadline", "Status", "Priority", "Days Left"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(25);
        JScrollPane tableScrollPane = new JScrollPane(taskTable);
        panel.add(tableScrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());

        String[] buttonNames = {"Add Task", "Refresh", "Update", "Delete", "Mark Complete",
                "Set Priority", "Analytics", "Logout"};
        Color[] buttonColors = {
                new Color(70, 130, 180), new Color(100, 149, 237), new Color(65, 105, 225),
                new Color(178, 34, 34), new Color(34, 139, 34), new Color(218, 165, 32),
                new Color(138, 43, 226), new Color(128, 128, 128)
        };

        for (int i = 0; i < buttonNames.length; i++) {
            JButton button = createStyledButton(buttonNames[i], buttonColors[i]);
            buttonPanel.add(button);

            switch (buttonNames[i]) {
                case "Add Task" -> button.addActionListener(e -> showAddTaskDialog());
                case "Refresh" -> button.addActionListener(e -> loadTasks());
                case "Update" -> button.addActionListener(e -> updateSelectedTask());
                case "Delete" -> button.addActionListener(e -> deleteSelectedTask());
                case "Mark Complete" -> button.addActionListener(e -> markTaskComplete());
                case "Set Priority" -> button.addActionListener(e -> setTaskPriority());
                case "Analytics" -> button.addActionListener(e -> showAnalyticsFrame());
                case "Logout" -> button.addActionListener(e -> logout());
            }
        }

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Task Distribution Chart
        JPanel distributionPanel = createChartPanel("Task Distribution by Status", getTaskDistribution());
        panel.add(distributionPanel);

        // Category Distribution
        JPanel categoryPanel = createChartPanel("Tasks by Category", getCategoryDistribution());
        panel.add(categoryPanel);

        // Completion Trends
        JPanel trendsPanel = createChartPanel("Completion Trends", getCompletionTrends());
        panel.add(trendsPanel);

        // Performance Metrics
        JPanel metricsPanel = createMetricsPanel();
        panel.add(metricsPanel);

        return panel;
    }

    private static JPanel createRecommendationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextArea recommendationsArea = new JTextArea();
        recommendationsArea.setEditable(false);
        recommendationsArea.setFont(new Font("Arial", Font.PLAIN, 14));
        recommendationsArea.setLineWrap(true);
        recommendationsArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(recommendationsArea);
        panel.add(new JLabel("Smart Task Recommendations:"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Generate recommendations
        String recommendations = generateSmartRecommendations();
        recommendationsArea.setText(recommendations);

        JButton refreshButton = createStyledButton("Refresh Recommendations", new Color(70, 130, 180));
        refreshButton.addActionListener(e -> {
            recommendationsArea.setText(generateSmartRecommendations());
        });

        panel.add(refreshButton, BorderLayout.SOUTH);

        return panel;
    }

    // PUBLIC METHODS TO FIX ACCESS ISSUES
    public static void showAddTaskDialog() {
        JDialog addDialog = new JDialog(mainFrame, "Add New Task", true);
        addDialog.setSize(400, 300);
        addDialog.setLocationRelativeTo(mainFrame);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField titleField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField deadlineField = new JTextField();
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});

        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Deadline (YYYY-MM-DD):"));
        panel.add(deadlineField);
        panel.add(new JLabel("Priority:"));
        panel.add(priorityCombo);

        JButton addButton = new JButton("Add Task");
        JButton cancelButton = new JButton("Cancel");

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addDialog.dispose();
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        addDialog.setLayout(new BorderLayout());
        addDialog.add(panel, BorderLayout.CENTER);
        addDialog.add(buttonPanel, BorderLayout.SOUTH);
        addDialog.setVisible(true);
    }

    public static void showRegistrationDialog() {
        JDialog registerDialog = new JDialog(loginFrame, "Register", true);
        registerDialog.setSize(350, 250);
        registerDialog.setLocationRelativeTo(loginFrame);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerDialog.dispose();
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        registerDialog.setLayout(new BorderLayout());
        registerDialog.add(panel, BorderLayout.CENTER);
        registerDialog.add(buttonPanel, BorderLayout.SOUTH);
        registerDialog.setVisible(true);
    }

    public static void updateSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a task to update!");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentTitle = (String) tableModel.getValueAt(selectedRow, 1);
        String currentCategory = (String) tableModel.getValueAt(selectedRow, 2);
        Date currentDeadline = (Date) tableModel.getValueAt(selectedRow, 3);
        String currentPriority = (String) tableModel.getValueAt(selectedRow, 5);

        JDialog updateDialog = new JDialog(mainFrame, "Update Task", true);
        updateDialog.setSize(400, 300);
        updateDialog.setLocationRelativeTo(mainFrame);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField titleField = new JTextField(currentTitle);
        JTextField categoryField = new JTextField(currentCategory);
        JTextField deadlineField = new JTextField(currentDeadline.toString());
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

        JButton updateButton = new JButton("Update Task");
        JButton cancelButton = new JButton("Cancel");

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateDialog.dispose();
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        updateDialog.setLayout(new BorderLayout());
        updateDialog.add(panel, BorderLayout.CENTER);
        updateDialog.add(buttonPanel, BorderLayout.SOUTH);
        updateDialog.setVisible(true);
    }

    public static void deleteSelectedTask() {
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

    public static void markTaskComplete() {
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

    public static void setTaskPriority() {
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

    public static void showAnalyticsFrame() {
        analyticsFrame = new JFrame("Advanced Analytics");
        analyticsFrame.setSize(800, 600);
        analyticsFrame.setLocationRelativeTo(mainFrame);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextArea analyticsArea = new JTextArea();
        analyticsArea.setEditable(false);
        analyticsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        String analytics = generateAdvancedAnalytics();
        analyticsArea.setText(analytics);

        JScrollPane scrollPane = new JScrollPane(analyticsArea);
        mainPanel.add(new JLabel("Detailed Analytics Report:"), BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> analyticsFrame.dispose());
        mainPanel.add(closeButton, BorderLayout.SOUTH);

        analyticsFrame.add(mainPanel);
        analyticsFrame.setVisible(true);
    }

    public static void logout() {
        currentUserId = -1;
        currentUserName = "";
        if (mainFrame != null) mainFrame.dispose();
        if (analyticsFrame != null) analyticsFrame.dispose();
        createLoginFrame();
    }

    // DATABASE OPERATIONS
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
            showError("Registration Error: " + e.getMessage());
            return false;
        }
    }

    private static void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password!");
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
                showSuccess("Welcome back, " + currentUserName + "!");
                loginFrame.dispose();
                createMainFrame();
                loadTasks();
            } else {
                showError("Invalid email or password!");
            }
        } catch (SQLException e) {
            showError("Login Error: " + e.getMessage());
        }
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
            showError("Error adding task: " + e.getMessage());
            return false;
        }
    }

    private static void loadTasks() {
        updateOverdueTasks();
        tableModel.setRowCount(0);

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
                tableModel.addRow(row);
            }

            updateProgressMetrics();
        } catch (SQLException e) {
            showError("Error loading tasks: " + e.getMessage());
        }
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
            showError("Error: " + e.getMessage());
            return false;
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
            showError("Error: " + e.getMessage());
            return false;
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
            showError("Error: " + e.getMessage());
            return false;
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
            showError("Error: " + e.getMessage());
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

    // ANALYTICS AND HELPER METHODS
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

                overallProgressBar.setValue(percentage);
                progressLabel.setText(percentage + "% Complete (" + completed + "/" + total + " tasks)");
            }
        } catch (SQLException e) {
            System.out.println("Error updating progress: " + e.getMessage());
        }
    }

    private static JPanel createChartPanel(String title, Map<String, Integer> data) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setBackground(Color.WHITE);

        JTextArea chartArea = new JTextArea();
        chartArea.setEditable(false);
        chartArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        StringBuilder chart = new StringBuilder();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            chart.append(String.format("%-15s: %d tasks\n", entry.getKey(), entry.getValue()));
        }

        chartArea.setText(chart.toString());
        panel.add(new JScrollPane(chartArea), BorderLayout.CENTER);

        return panel;
    }

    private static JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1));
        panel.setBorder(BorderFactory.createTitledBorder("Performance Metrics"));
        panel.setBackground(Color.WHITE);

        Map<String, String> metrics = calculatePerformanceMetrics();

        for (Map.Entry<String, String> entry : metrics.entrySet()) {
            JLabel label = new JLabel(entry.getKey() + ": " + entry.getValue());
            label.setFont(new Font("Arial", Font.BOLD, 12));
            panel.add(label);
        }

        return panel;
    }

    private static Map<String, Integer> getTaskDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT status, COUNT(*) as count FROM tasks WHERE user_id=? GROUP BY status";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                distribution.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return distribution;
    }

    private static Map<String, Integer> getCategoryDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT category, COUNT(*) as count FROM tasks WHERE user_id=? GROUP BY category";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                distribution.put(rs.getString("category"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return distribution;
    }

    private static Map<String, Integer> getCompletionTrends() {
        Map<String, Integer> trends = new HashMap<>();
        trends.put("This Week", getCompletedThisWeek());
        trends.put("This Month", getCompletedThisMonth());
        trends.put("Overdue", getOverdueCount());
        trends.put("Upcoming", getUpcomingCount());
        return trends;
    }

    private static Map<String, String> calculatePerformanceMetrics() {
        Map<String, String> metrics = new HashMap<>();
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Completion rate
            String sql = "SELECT COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed " +
                    "FROM tasks WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                int completed = rs.getInt("completed");
                double completionRate = total > 0 ? (completed * 100.0) / total : 0;
                metrics.put("Completion Rate", String.format("%.1f%%", completionRate));
            }

            // On-time completion
            sql = "SELECT COUNT(*) as on_time FROM tasks WHERE user_id=? AND status='completed' " +
                    "AND completed_date <= deadline";
            ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            rs = ps.executeQuery();
            if (rs.next()) {
                metrics.put("On-time Completion", rs.getInt("on_time") + " tasks");
            }

            // Average tasks per day
            sql = "SELECT COUNT(*)/GREATEST(DATEDIFF(CURDATE(), MIN(created_date)), 1) as avg_tasks " +
                    "FROM tasks WHERE user_id=?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            rs = ps.executeQuery();
            if (rs.next()) {
                metrics.put("Avg Tasks/Day", String.format("%.1f", rs.getDouble("avg_tasks")));
            }

            metrics.put("Productivity Score", calculateProductivityScore() + "/10");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return metrics;
    }

    private static String generateSmartRecommendations() {
        StringBuilder recommendations = new StringBuilder();
        recommendations.append("=== SMART TASK RECOMMENDATIONS ===\n\n");

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Priority-based recommendations
            recommendations.append("🎯 PRIORITY TASKS:\n");
            String sql = "SELECT * FROM tasks WHERE user_id=? AND status='Pending' AND priority='High' " +
                    "ORDER BY deadline LIMIT 3";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                recommendations.append("• ").append(rs.getString("title"))
                        .append(" (Due: ").append(rs.getDate("deadline"))
                        .append(")\n");
            }

            // Deadline-based recommendations
            recommendations.append("\n⏰ URGENT DEADLINES:\n");
            sql = "SELECT * FROM tasks WHERE user_id=? AND status='Pending' AND " +
                    "DATEDIFF(deadline, CURDATE()) <= 3 ORDER BY deadline LIMIT 3";
            ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            rs = ps.executeQuery();

            while (rs.next()) {
                int daysLeft = rs.getInt("days_left");
                recommendations.append("• ").append(rs.getString("title"))
                        .append(" (").append(daysLeft).append(" days left)\n");
            }

            // Progress-based motivation
            recommendations.append("\n📈 PROGRESS INSIGHTS:\n");
            int completionRate = overallProgressBar.getValue();
            if (completionRate < 30) {
                recommendations.append("You're just getting started! Complete 2-3 quick tasks to build momentum.\n");
            } else if (completionRate < 70) {
                recommendations.append("Great progress! Focus on high-priority tasks to maintain momentum.\n");
            } else {
                recommendations.append("Excellent work! You're almost there. Finish strong!\n");
            }

        } catch (SQLException e) {
            recommendations.append("Error generating recommendations: ").append(e.getMessage());
        }

        return recommendations.toString();
    }

    private static String generateAdvancedAnalytics() {
        StringBuilder analytics = new StringBuilder();
        analytics.append("=== ADVANCED ANALYTICS REPORT ===\n\n");

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Overall statistics
            analytics.append("OVERALL STATISTICS:\n");
            analytics.append("===================\n");

            String sql = "SELECT " +
                    "COUNT(*) as total_tasks, " +
                    "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed, " +
                    "SUM(CASE WHEN status = 'Overdue' THEN 1 ELSE 0 END) as overdue, " +
                    "SUM(CASE WHEN status = 'Pending' THEN 1 ELSE 0 END) as pending " +
                    "FROM tasks WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                analytics.append(String.format("Total Tasks: %d\n", rs.getInt("total_tasks")));
                analytics.append(String.format("Completed: %d\n", rs.getInt("completed")));
                analytics.append(String.format("Pending: %d\n", rs.getInt("pending")));
                analytics.append(String.format("Overdue: %d\n", rs.getInt("overdue")));
            }

            // Category analysis
            analytics.append("\nCATEGORY ANALYSIS:\n");
            analytics.append("==================\n");
            sql = "SELECT category, COUNT(*) as count, " +
                    "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed " +
                    "FROM tasks WHERE user_id=? GROUP BY category";
            ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            rs = ps.executeQuery();

            while (rs.next()) {
                String category = rs.getString("category");
                int total = rs.getInt("count");
                int completed = rs.getInt("completed");
                int percentage = total > 0 ? (completed * 100) / total : 0;
                analytics.append(String.format("%-15s: %d/%d (%d%%)\n", category, completed, total, percentage));
            }

        } catch (SQLException e) {
            analytics.append("Error generating analytics: ").append(e.getMessage());
        }

        return analytics.toString();
    }

    // Helper methods
    private static int getCompletedThisWeek() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT COUNT(*) as count FROM tasks WHERE user_id=? AND status='completed' " +
                    "AND YEARWEEK(completed_date) = YEARWEEK(CURDATE())";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("count") : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    private static int getCompletedThisMonth() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT COUNT(*) as count FROM tasks WHERE user_id=? AND status='completed' " +
                    "AND YEAR(completed_date) = YEAR(CURDATE()) AND MONTH(completed_date) = MONTH(CURDATE())";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("count") : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    private static int getOverdueCount() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT COUNT(*) as count FROM tasks WHERE user_id=? AND status='Overdue'";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("count") : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    private static int getUpcomingCount() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT COUNT(*) as count FROM tasks WHERE user_id=? AND status='Pending' " +
                    "AND DATEDIFF(deadline, CURDATE()) <= 7";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("count") : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    private static int calculateProductivityScore() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT " +
                    "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed, " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'Overdue' THEN 1 ELSE 0 END) as overdue " +
                    "FROM tasks WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int completed = rs.getInt("completed");
                int total = rs.getInt("total");
                int overdue = rs.getInt("overdue");

                if (total == 0) return 5;

                double score = (completed * 8.0 / total) - (overdue * 2.0 / total);
                return Math.max(1, Math.min(10, (int) (score * 10)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 5;
    }

    private static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        return label;
    }

    private static JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        return button;
    }

    private static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static void showSuccess(String message) {
        JOptionPane.showMessageDialog(null, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
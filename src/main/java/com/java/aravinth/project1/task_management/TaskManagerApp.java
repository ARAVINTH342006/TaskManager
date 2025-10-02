package com.java.aravinth.project1.task_management;

import com.mysql.cj.MysqlConnection;

//import java.sql.*;
//import java.util.*;
//public class TaskManagerApp {
//    static final String URL = "jdbc:mysql://localhost:3306/task_manager";
//    static final String USER = "root";
//    static final String PASSWORD = "aravinth2006";
//
//    static Scanner scan = new Scanner(System.in);
//    static int currentUserId = -1;
//
//    public static void main(String[] args) {
//        while(true){
//            if(currentUserId==-1){
//                System.out.println("==========Welcome=========");
//                System.out.println("1.Register");
//                System.out.println("2.Login");
//                System.out.println("3.Exit");
//
//                int choice= scan.nextInt();
//                scan.nextLine();
//
//                switch (choice){
//                    case 1-> register();
//                    case 2-> login();
//                    case 3->{
//                        System.out.println("!Bye");
//                        return;
//                    }
//                    default -> {
//                        System.out.println("XXXXXX !Invalid choice XXXXXX");
//                    }
//                }
//            }
//            else{
//                System.out.println("=============Task Manager============");
//                System.out.println("1.Add Task");
//                System.out.println("2.View Task");
//                System.out.println("3.Update Task");
//                System.out.println("4.Delete Task");
//                System.out.println("5.MarkStatusCompleted");
//                System.out.println("6.Logout");
//
//                int choice= scan.nextInt();
//                scan.nextLine();
//
//                switch (choice){
//                    case 1-> addTask();
//                    case 2->viewTask();
//                    case 3->updateTask();
//                    case 4->deleteTask();
//                    case 5->markStatusCompleted();
//                    case 6->{
//                        currentUserId=-1;
//                        System.out.println("Logged Out!");
//                    }
//                    default -> System.out.println("!Invalid Choice");
//                }
//            }
//        }
//    }
//    public static void register(){
//        try(Connection con=DriverManager.getConnection(URL,USER,PASSWORD)){
//            System.out.println("Enter Name:");
//            String name=scan.nextLine();
//            System.out.println("Enter Email:");
//            String email= scan.nextLine();
//            System.out.println("Enter Password:");
//            String password= scan.nextLine();
//
//            String sql = "INSERT INTO users(name, email, password) VALUES (?, ?, ?)";
//            PreparedStatement ps = con.prepareStatement(sql);
//            ps.setString(1, name);
//            ps.setString(2, email);
//            ps.setString(3, password);
//
//            int rows = ps.executeUpdate();
//            if (rows > 0) System.out.println("Registered successfully!");
//        }
//        catch (SQLException e){
//            System.out.println("!Error "+e.getMessage());
//        }
//    }
//
//    public static void login(){
//        try(Connection con=DriverManager.getConnection(URL,USER,PASSWORD)){
//            System.out.println("Enter Email:");
//            String email=scan.nextLine();
//            System.out.println("Enter Password:");
//            String password=scan.nextLine();
//
//            String sql="Select * from users where email=? and password=?";
//
//            PreparedStatement ps=con.prepareStatement(sql);
//
//            ps.setString(1,email);
//            ps.setString(2,password);
//
//            ResultSet rs = ps.executeQuery();
//
//            if(rs.next()){
//                currentUserId = rs.getInt("id");
//                System.out.println("Welcome, " + rs.getString("name") + "!");
//            }
//            else{
//                System.out.println("!Invalid Login");
//            }
//        }
//        catch (SQLException e){
//            System.out.println("!ERROR "+e.getMessage());
//        }
//    }
//
//    public static void addTask(){
//        try(Connection con=DriverManager.getConnection(URL,USER,PASSWORD)){
//            System.out.println("Enter Tittle:");
//            String title=scan.nextLine();
//            System.out.println("Enter Category:");
//            String category=scan.nextLine();
//            System.out.println("Enter Deadline(YYYY-MM-DD):");
//            String deadline=scan.nextLine();
//
//            String sql="insert into tasks(user_id,title,category,deadline) values(?,?,?,?)";
//
//            PreparedStatement ps=con.prepareStatement(sql);
//            ps.setInt(1,currentUserId);
//            ps.setString(2,title);
//            ps.setString(3,category);
//            ps.setString(4,deadline);
//
//            int rows = ps.executeUpdate();
//            if (rows > 0){
//                System.out.println("Task added successfully!");
//            }
//        }
//        catch (SQLException e){
//            System.out.println("!Error "+e.getMessage());
//        }
//    }
//    public static void viewTask(){
//
//        updateOverdueTasks();
//
//        try(Connection con=DriverManager.getConnection(URL,USER,PASSWORD)){
//            String sql = "SELECT * FROM tasks WHERE user_id=?";
//            PreparedStatement ps = con.prepareStatement(sql);
//            ps.setInt(1, currentUserId);
//
//            ResultSet rs = ps.executeQuery();
//            System.out.println("Your Tasks:");
//            while (rs.next()) {
//                System.out.println(rs.getInt("id") + " | " + rs.getString("title") +
//                        " | " + rs.getString("category") +
//                        " | Deadline: " + rs.getDate("deadline") +
//                        " | Status: " + rs.getString("status"));
//            }
//        }
//        catch (SQLException e){
//            System.out.println("!Error "+e.getMessage());
//        }
//    }
//    static void updateTask() {
//        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
//            System.out.print("Enter Task ID to update: ");
//            int task_id = scan.nextInt();
//            scan.nextLine();
//
//            System.out.print("New Title: ");
//            String title = scan.nextLine();
//            System.out.print("New Category: ");
//            String category = scan.nextLine();
//            System.out.print("New Deadline (YYYY-MM-DD): ");
//            String deadline = scan.nextLine();
//
//            String sql = "UPDATE tasks SET title=?, category=?, deadline=? WHERE id=? AND user_id=?";
//            PreparedStatement ps = con.prepareStatement(sql);
//            ps.setString(1, title);
//            ps.setString(2, category);
//            ps.setString(3, deadline);
//            ps.setInt(4, task_id);
//            ps.setInt(5, currentUserId);
//
//            int rows = ps.executeUpdate();
//            if (rows > 0) System.out.println("Task updated successfully!");
//            else System.out.println(" Task not found or not yours.");
//        } catch (SQLException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//    static void deleteTask() {
//        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
//            System.out.print("Enter Task ID to delete: ");
//            int task_id = scan.nextInt();
//            scan.nextLine();
//
//            String sql = "DELETE FROM tasks WHERE id=? AND user_id=?";
//            PreparedStatement ps = con.prepareStatement(sql);
//            ps.setInt(1, task_id);
//            ps.setInt(2, currentUserId);
//
//            int rows = ps.executeUpdate();
//            if (rows > 0) System.out.println("Task deleted successfully!");
//            else System.out.println("Task not found or not yours.");
//        } catch (SQLException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//
//    public static void markStatusCompleted(){
//        try(Connection con=DriverManager.getConnection(URL,USER,PASSWORD)){
//            System.out.println("Enter the task_id:");
//            int task_id= scan.nextInt();
//
//            String sql="update tasks set status='completed' where id=? and user_id=?";
//
//            PreparedStatement ps=con.prepareStatement(sql);
//
//            ps.setInt(1,task_id);
//            ps.setInt(2,currentUserId);
//
//            int rows = ps.executeUpdate();
//            if (rows > 0) System.out.println("Task marked as completed!");
//            else System.out.println("Task not found.");
//
//        }
//        catch (SQLException e){
//            System.out.println("!Error "+e.getMessage());
//        }
//    }
//    static void updateOverdueTasks() {
//        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
//            String sql = "UPDATE tasks SET status='Overdue' " +
//                    "WHERE deadline < CURDATE() AND status='Pending'";
//            PreparedStatement ps = con.prepareStatement(sql);
//            int rows = ps.executeUpdate();
//            if (rows > 0) {
//                System.out.println(" " + rows + " task(s) marked as Overdue.");
//            }
//        } catch (SQLException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//
//}



import com.mysql.cj.MysqlConnection;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;



import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDate;
import java.util.Date;

public class TaskManagerApp{
    private static final String URL = "jdbc:mysql://localhost:3306/task_manager";
    private static final String USER = "root";
    private static final String PASSWORD = "aravinth2006";

    private static int currentUserId = -1;
    private static String currentUserName = "";

    // Main frames
    private static JFrame loginFrame;
    private static JFrame mainFrame;

    // Login components
    private static JTextField emailField;
    private static JPasswordField passwordField;

    // Main app components
    private static JTable taskTable;
    private static DefaultTableModel tableModel;
    private static JLabel welcomeLabel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            createLoginFrame();
        });
    }

    private static void createLoginFrame() {
        loginFrame = new JFrame("Task Manager - Login");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(400, 300);
        loginFrame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("Task Management System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        JButton exitButton = new JButton("Exit");

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRegistrationDialog();
            }
        });

        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        loginFrame.add(mainPanel);
        loginFrame.setVisible(true);
    }

    private static void createMainFrame() {
        mainFrame = new JFrame("Task Manager");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(800, 600);
        mainFrame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Welcome panel
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        welcomeLabel = new JLabel("Welcome, " + currentUserName + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomePanel.add(welcomeLabel);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        welcomePanel.add(logoutButton);

        mainPanel.add(welcomePanel, BorderLayout.NORTH);

        // Task table
        String[] columnNames = {"ID", "Title", "Category", "Deadline", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(taskTable);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add Task");
        JButton viewButton = new JButton("Refresh Tasks");
        JButton updateButton = new JButton("Update Task");
        JButton deleteButton = new JButton("Delete Task");
        JButton completeButton = new JButton("Mark Complete");

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddTaskDialog();
            }
        });

        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTasks();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSelectedTask();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedTask();
            }
        });

        completeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                markTaskComplete();
            }
        });

        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(completeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainFrame.add(mainPanel);
        mainFrame.setVisible(true);

        // Load initial tasks
        loadTasks();
    }

    private static void showRegistrationDialog() {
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

    private static void showAddTaskDialog() {
        JDialog addDialog = new JDialog(mainFrame, "Add New Task", true);
        addDialog.setSize(400, 250);
        addDialog.setLocationRelativeTo(mainFrame);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField titleField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField deadlineField = new JTextField();

        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Deadline (YYYY-MM-DD):"));
        panel.add(deadlineField);

        JButton addButton = new JButton("Add Task");
        JButton cancelButton = new JButton("Cancel");

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String category = categoryField.getText().trim();
                String deadline = deadlineField.getText().trim();

                if (title.isEmpty() || category.isEmpty() || deadline.isEmpty()) {
                    JOptionPane.showMessageDialog(addDialog, "Please fill all fields!");
                    return;
                }

                if (addTask(title, category, deadline)) {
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

    // Database operations (same as your original methods, adapted for GUI)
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
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    private static void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(loginFrame, "Please enter both email and password!");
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
                JOptionPane.showMessageDialog(loginFrame, "Welcome, " + currentUserName + "!");
                loginFrame.dispose();
                createMainFrame();
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Invalid email or password!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(loginFrame, "Error: " + e.getMessage());
        }
    }

    private static boolean addTask(String title, String category, String deadline) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO tasks(user_id, title, category, deadline) VALUES(?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);
            ps.setString(2, title);
            ps.setString(3, category);
            ps.setString(4, deadline);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    private static void loadTasks() {
        updateOverdueTasks();

        tableModel.setRowCount(0); // Clear existing rows

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT * FROM tasks WHERE user_id=? ORDER BY deadline";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, currentUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("category"),
                        rs.getDate("deadline"),
                        rs.getString("status")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading tasks: " + e.getMessage());
        }
    }

    private static void updateSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a task to update!");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentTitle = (String) tableModel.getValueAt(selectedRow, 1);
        String currentCategory = (String) tableModel.getValueAt(selectedRow, 2);
        Date currentDeadline = (Date) tableModel.getValueAt(selectedRow, 3);

        JDialog updateDialog = new JDialog(mainFrame, "Update Task", true);
        updateDialog.setSize(400, 250);
        updateDialog.setLocationRelativeTo(mainFrame);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField titleField = new JTextField(currentTitle);
        JTextField categoryField = new JTextField(currentCategory);
        JTextField deadlineField = new JTextField(currentDeadline.toString());

        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Deadline (YYYY-MM-DD):"));
        panel.add(deadlineField);

        JButton updateButton = new JButton("Update Task");
        JButton cancelButton = new JButton("Cancel");

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String category = categoryField.getText().trim();
                String deadline = deadlineField.getText().trim();

                if (title.isEmpty() || category.isEmpty() || deadline.isEmpty()) {
                    JOptionPane.showMessageDialog(updateDialog, "Please fill all fields!");
                    return;
                }

                if (updateTask(taskId, title, category, deadline)) {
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

    private static boolean updateTask(int taskId, String title, String category, String deadline) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE tasks SET title=?, category=?, deadline=? WHERE id=? AND user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, category);
            ps.setString(3, deadline);
            ps.setInt(4, taskId);
            ps.setInt(5, currentUserId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    private static void deleteSelectedTask() {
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

    private static void markTaskComplete() {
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
            String sql = "UPDATE tasks SET status='completed' WHERE id=? AND user_id=?";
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

    private static void updateOverdueTasks() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE tasks SET status='Overdue' " +
                    "WHERE deadline < CURDATE() AND status='Pending'";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating overdue tasks: " + e.getMessage());
        }
    }

    private static void logout() {
        currentUserId = -1;
        currentUserName = "";
        mainFrame.dispose();
        createLoginFrame();
    }
}
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class StudentManagementApp {

    // Define colors to match the Python app's theme
    private static final Color bgColor = new Color(217, 242, 217); // #d9f2d9
    private static final Color headerColor = new Color(46, 139, 87); // #2e8b57
    private static final Color fontColor = Color.WHITE;

    public static void main(String[] args) {
        try {
            // Sets the look and feel to the system's native style
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Ensure the database and tables are ready before starting the UI
        DatabaseManager.setupDatabase();

        // Run the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(StudentManagementApp::createAndShowMainGUI);
    }

    // Responsive Main Window
    private static void createAndShowMainGUI() {
        JFrame frame = new JFrame("Student and Teacher Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(600, 400));
        frame.setLocationRelativeTo(null);

        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(bgColor);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(headerColor);
        headerPanel.setPreferredSize(new Dimension(600, 50));
        JLabel titleLabel = new JLabel("Student and Teacher Management System");
        titleLabel.setForeground(fontColor);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(titleLabel);
        frame.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(bgColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton adminRegButton = new JButton("Admin Registration");
        adminRegButton.setPreferredSize(new Dimension(200, 35));
        gbc.gridy = 0;
        centerPanel.add(adminRegButton, gbc);

        JButton adminLoginButton = new JButton("Admin Login");
        adminLoginButton.setPreferredSize(new Dimension(200, 35));
        gbc.gridy = 1;
        centerPanel.add(adminLoginButton, gbc);

        JButton studentLoginButton = new JButton("Student Login");
        studentLoginButton.setPreferredSize(new Dimension(200, 35));
        gbc.gridy = 2;
        centerPanel.add(studentLoginButton, gbc);

        JButton teacherLoginButton = new JButton("Teacher Login");
        teacherLoginButton.setPreferredSize(new Dimension(200, 35));
        gbc.gridy = 3;
        centerPanel.add(teacherLoginButton, gbc);

        frame.add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(bgColor);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 10));
        JButton exitButton = new JButton("Exit");
        footerPanel.add(exitButton);
        frame.add(footerPanel, BorderLayout.SOUTH);

        adminRegButton.addActionListener(e -> showAdminRegistrationDialog(frame));
        adminLoginButton.addActionListener(e -> showAdminLoginDialog(frame));
        studentLoginButton.addActionListener(e -> showStudentLoginDialog(frame));
        teacherLoginButton.addActionListener(e -> showTeacherLoginDialog(frame));
        exitButton.addActionListener(e -> confirmExit(frame));

        frame.pack();
        frame.setVisible(true);
    }

    // --- Admin Functionality ---

    private static void showAdminRegistrationDialog(Frame parent) {
        JDialog dialog = new JDialog(parent, "Admin Registration", true);
        dialog.setSize(400, 250);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Admin Registration", 400);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 80, 25);
        dialog.add(userLabel);

        JTextField userText = new JTextField(20);
        userText.setBounds(150, 80, 165, 25);
        dialog.add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 80, 25);
        dialog.add(passLabel);

        JPasswordField passText = new JPasswordField(20);
        passText.setBounds(150, 120, 165, 25);
        dialog.add(passText);

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(150, 160, 100, 25);
        dialog.add(registerButton);

        registerButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            if (username.trim().isEmpty() || password.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "INSERT INTO admin(username, password) VALUES(?, ?)";
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Admin registered successfully!");
                dialog.dispose();
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) { // MySQL duplicate key error
                    JOptionPane.showMessageDialog(dialog, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        dialog.setVisible(true);
    }

    private static void showAdminLoginDialog(Frame parent) {
        JDialog dialog = new JDialog(parent, "Admin Login", true);
        dialog.setSize(400, 250);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Admin Login", 400);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 80, 25);
        dialog.add(userLabel);

        JTextField userText = new JTextField(20);
        userText.setBounds(150, 80, 165, 25);
        dialog.add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 80, 25);
        dialog.add(passLabel);

        JPasswordField passText = new JPasswordField(20);
        passText.setBounds(150, 120, 165, 25);
        dialog.add(passText);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(150, 160, 100, 25);
        dialog.add(loginButton);

        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(dialog, "Login successful!");
                    dialog.dispose();
                    showAdminDashboard();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                 JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private static void showAdminDashboard() {
        JFrame frame = new JFrame("Admin Dashboard");
        frame.setSize(800, 500);
        frame.getContentPane().setBackground(bgColor);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);

        addHeader(frame, "Admin Dashboard", 800);

        // --- Buttons ---
        JButton addStudentButton = new JButton("Add Student");
        addStudentButton.setBounds(50, 60, 120, 30);
        frame.add(addStudentButton);

        JButton editStudentButton = new JButton("Edit Student");
        editStudentButton.setBounds(180, 60, 120, 30);
        frame.add(editStudentButton);

        JButton deleteStudentButton = new JButton("Delete Student");
        deleteStudentButton.setBounds(310, 60, 120, 30);
        frame.add(deleteStudentButton);

        JButton addTeacherButton = new JButton("Add Teacher");
        addTeacherButton.setBounds(460, 60, 120, 30);
        frame.add(addTeacherButton);
        
        JButton editTeacherButton = new JButton("Edit Teacher");
        editTeacherButton.setBounds(590, 60, 120, 30);
        frame.add(editTeacherButton);
        
        // --- Labels for Lists ---
        JLabel studentLabel = new JLabel("Students");
        studentLabel.setFont(new Font("Arial", Font.BOLD, 14));
        studentLabel.setBounds(50, 110, 100, 25);
        frame.add(studentLabel);

        JLabel teacherLabel = new JLabel("Teachers");
        teacherLabel.setFont(new Font("Arial", Font.BOLD, 14));
        teacherLabel.setBounds(410, 110, 100, 25);
        frame.add(teacherLabel);

        // --- Student List ---
        DefaultListModel<String> studentListModel = new DefaultListModel<>();
        JList<String> studentList = new JList<>(studentListModel);
        JScrollPane studentScrollPane = new JScrollPane(studentList);
        studentScrollPane.setBounds(50, 140, 340, 280);
        frame.add(studentScrollPane);

        // --- Teacher List ---
        DefaultListModel<String> teacherListModel = new DefaultListModel<>();
        JList<String> teacherList = new JList<>(teacherListModel);
        JScrollPane teacherScrollPane = new JScrollPane(teacherList);
        teacherScrollPane.setBounds(410, 140, 340, 280);
        frame.add(teacherScrollPane);

        // --- Data Refresh Logic ---
        Runnable refreshStudentList = () -> {
            studentListModel.clear();
            String sql = "SELECT student_id, name, class FROM students";
            try (Connection conn = DatabaseManager.connect();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String item = String.format("ID: %s, Name: %s, Class: %s",
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getString("class"));
                    studentListModel.addElement(item);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error loading students: " + ex.getMessage());
            }
        };

        Runnable refreshTeacherList = () -> {
            teacherListModel.clear();
            String sql = "SELECT teacher_id, name FROM teachers";
            try (Connection conn = DatabaseManager.connect();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String item = String.format("ID: %s, Name: %s",
                        rs.getString("teacher_id"),
                        rs.getString("name"));
                    teacherListModel.addElement(item);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error loading teachers: " + ex.getMessage());
            }
        };

        // Initial Load
        refreshStudentList.run();
        refreshTeacherList.run();

        // --- Button Action Listeners ---
        addStudentButton.addActionListener(e -> {
            showAddStudentDialog(frame);
            refreshStudentList.run(); 
        });

        addTeacherButton.addActionListener(e -> {
            showAddTeacherDialog(frame);
            refreshTeacherList.run();
        });

        editStudentButton.addActionListener(e -> {
            String selected = studentList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(frame, "Please select a student to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String studentId = selected.split(",")[0].split(":")[1].trim();
            showEditStudentDialog(frame, studentId);
            refreshStudentList.run(); 
        });
        
        editTeacherButton.addActionListener(e -> {
            String selected = teacherList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(frame, "Please select a teacher to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String teacherId = selected.split(",")[0].split(":")[1].trim();
            showEditTeacherDialog(frame, teacherId);
            refreshTeacherList.run();
        });

        deleteStudentButton.addActionListener(e -> {
            String selected = studentList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(frame, "Please select a student to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String studentId = selected.split(",")[0].split(":")[1].trim();
            int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete student " + studentId + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseManager.connect()) {
                    conn.setAutoCommit(false);
                    try (
                        PreparedStatement delAtt = conn.prepareStatement("DELETE FROM attendance WHERE student_id = ?");
                        PreparedStatement delHw = conn.prepareStatement("DELETE FROM homework WHERE student_id = ?");
                        PreparedStatement delGr = conn.prepareStatement("DELETE FROM grades WHERE student_id = ?");
                        PreparedStatement delStu = conn.prepareStatement("DELETE FROM students WHERE student_id = ?");
                    ){
                        delAtt.setString(1, studentId); delAtt.executeUpdate();
                        delHw.setString(1, studentId); delHw.executeUpdate();
                        delGr.setString(1, studentId); delGr.executeUpdate();
                        delStu.setString(1, studentId); delStu.executeUpdate();
                        conn.commit();
                        JOptionPane.showMessageDialog(frame, "Student deleted successfully!");
                        refreshStudentList.run();
                    } catch (SQLException ex) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(frame, "Error deleting student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(frame, "Database connection error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        frame.setVisible(true);
    }
    
    private static void showAddStudentDialog(Frame parent) {
        JDialog dialog = new JDialog(parent, "Add Student", true);
        dialog.setSize(400, 450);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Add Student", 400);

        String[] labels = {"Student ID:", "Name:", "Class:", "Academic Year:", "Phone:", "Gender:", "Age:", "Username:", "Password:"};
        JTextField[] textFields = new JTextField[labels.length];

        int yPos = 60;
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setBounds(20, yPos, 120, 25);
            dialog.add(label);

            if (labels[i].equals("Password:")) {
                textFields[i] = new JPasswordField();
            } else {
                textFields[i] = new JTextField();
            }
            textFields[i].setBounds(150, yPos, 200, 25);
            dialog.add(textFields[i]);
            yPos += 30;
        }

        JButton saveButton = new JButton("Save");
        saveButton.setBounds(150, yPos + 10, 80, 25);
        dialog.add(saveButton);

        saveButton.addActionListener(e -> {
            String sql = "INSERT INTO students(student_id, name, class, academic_year, phone, gender, age, username, password) VALUES(?,?,?,?,?,?,?,?,?)";
            
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                for (int i = 0; i < textFields.length; i++) {
                    if (textFields[i].getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    pstmt.setString(i + 1, textFields[i].getText().trim());
                }

                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Student added successfully!");
                dialog.dispose();

            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) {
                     JOptionPane.showMessageDialog(dialog, "Error: Student ID or Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                     JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        dialog.setVisible(true);
    }
    
    private static void showEditStudentDialog(Frame parent, String studentId) {
        String sqlSelect = "SELECT * FROM students WHERE student_id = ?";
        String[] studentData = new String[9];

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sqlSelect)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                for (int i = 0; i < studentData.length; i++) {
                    studentData[i] = rs.getString(i + 1);
                }
            } else {
                JOptionPane.showMessageDialog(parent, "Could not find student data.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(parent, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parent, "Edit Student", true);
        dialog.setSize(400, 450);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Edit Student", 400);

        String[] labels = {"Student ID:", "Name:", "Class:", "Academic Year:", "Phone:", "Gender:", "Age:", "Username:", "Password:"};
        JTextField[] textFields = new JTextField[labels.length];

        int yPos = 60;
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setBounds(20, yPos, 120, 25);
            dialog.add(label);

            if (labels[i].equals("Password:")) {
                textFields[i] = new JPasswordField();
            } else {
                textFields[i] = new JTextField();
            }
            textFields[i].setText(studentData[i]);
            textFields[i].setBounds(150, yPos, 200, 25);
            
            if (labels[i].equals("Student ID:")) {
                textFields[i].setEditable(false);
            }

            dialog.add(textFields[i]);
            yPos += 30;
        }

        JButton updateButton = new JButton("Update");
        updateButton.setBounds(150, yPos + 10, 80, 25);
        dialog.add(updateButton);

        updateButton.addActionListener(e -> {
            String sqlUpdate = "UPDATE students SET name=?, class=?, academic_year=?, phone=?, gender=?, age=?, username=?, password=? WHERE student_id=?";
            
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                
                for (int i = 1; i < textFields.length; i++) {
                    if (textFields[i].getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    pstmt.setString(i, textFields[i].getText().trim());
                }
                pstmt.setString(9, studentId);

                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Student updated successfully!");
                dialog.dispose();

            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) {
                     JOptionPane.showMessageDialog(dialog, "Error: Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                     JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        dialog.setVisible(true);
    }

    private static void showAddTeacherDialog(Frame parent) {
        JDialog dialog = new JDialog(parent, "Add Teacher", true);
        dialog.setSize(400, 280);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Add Teacher", 400);
        
        String[] labels = {"Teacher ID:", "Name:", "Username:", "Password:"};
        JTextField[] textFields = new JTextField[labels.length];

        int yPos = 60;
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setBounds(20, yPos, 120, 25);
            dialog.add(label);

            if (labels[i].equals("Password:")) {
                textFields[i] = new JPasswordField();
            } else {
                textFields[i] = new JTextField();
            }
            textFields[i].setBounds(150, yPos, 200, 25);
            dialog.add(textFields[i]);
            yPos += 30;
        }

        JButton saveButton = new JButton("Save");
        saveButton.setBounds(150, yPos + 10, 80, 25);
        dialog.add(saveButton);

        saveButton.addActionListener(e -> {
            String sql = "INSERT INTO teachers(teacher_id, name, username, password) VALUES(?,?,?,?)";
            
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                for (int i = 0; i < textFields.length; i++) {
                     if (textFields[i].getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    pstmt.setString(i + 1, textFields[i].getText().trim());
                }
                
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Teacher added successfully!");
                dialog.dispose();

            } catch (SQLException ex) {
                 if (ex.getErrorCode() == 1062) {
                     JOptionPane.showMessageDialog(dialog, "Error: Teacher ID or Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                     JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        dialog.setVisible(true);
    }

    private static void showEditTeacherDialog(Frame parent, String teacherId) {
        String sqlSelect = "SELECT * FROM teachers WHERE teacher_id = ?";
        String[] teacherData = new String[4];

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sqlSelect)) {
            pstmt.setString(1, teacherId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                for (int i = 0; i < teacherData.length; i++) {
                    teacherData[i] = rs.getString(i + 1);
                }
            } else {
                JOptionPane.showMessageDialog(parent, "Could not find teacher data.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(parent, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parent, "Edit Teacher", true);
        dialog.setSize(400, 280);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Edit Teacher", 400);

        String[] labels = {"Teacher ID:", "Name:", "Username:", "Password:"};
        JTextField[] textFields = new JTextField[labels.length];

        int yPos = 60;
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setBounds(20, yPos, 120, 25);
            dialog.add(label);

            if (labels[i].equals("Password:")) {
                textFields[i] = new JPasswordField();
            } else {
                textFields[i] = new JTextField();
            }
            textFields[i].setText(teacherData[i]);
            textFields[i].setBounds(150, yPos, 200, 25);
            
            if (labels[i].equals("Teacher ID:")) {
                textFields[i].setEditable(false);
            }

            dialog.add(textFields[i]);
            yPos += 30;
        }

        JButton updateButton = new JButton("Update");
        updateButton.setBounds(150, yPos + 10, 80, 25);
        dialog.add(updateButton);

        updateButton.addActionListener(e -> {
            String sqlUpdate = "UPDATE teachers SET name=?, username=?, password=? WHERE teacher_id=?";
            
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                
                pstmt.setString(1, textFields[1].getText().trim());
                pstmt.setString(2, textFields[2].getText().trim());
                pstmt.setString(3, textFields[3].getText().trim());
                pstmt.setString(4, teacherId);

                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Teacher updated successfully!");
                dialog.dispose();

            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) {
                     JOptionPane.showMessageDialog(dialog, "Error: Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                     JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        dialog.setVisible(true);
    }
    
    // --- Student Functionality ---
    private static void showStudentLoginDialog(Frame parent) {
         JDialog dialog = new JDialog(parent, "Student Login", true);
        dialog.setSize(400, 250);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Student Login", 400);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 80, 25);
        dialog.add(userLabel);

        JTextField userText = new JTextField(20);
        userText.setBounds(150, 80, 165, 25);
        dialog.add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 80, 25);
        dialog.add(passLabel);

        JPasswordField passText = new JPasswordField(20);
        passText.setBounds(150, 120, 165, 25);
        dialog.add(passText);
        
        JButton loginButton = new JButton("Login");
        loginButton.setBounds(150, 160, 100, 25);
        dialog.add(loginButton);

        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            String sql = "SELECT * FROM students WHERE username = ? AND password = ?";
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(dialog, "Login successful!");
                    dialog.dispose();
                    showStudentDashboard(username);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                 JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialog.setVisible(true);
    }
    
    private static void showStudentDashboard(String username) {
        JFrame frame = new JFrame("Student Dashboard");
        frame.setSize(600, 300);
        frame.getContentPane().setBackground(bgColor);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        
        addHeader(frame, "Student Dashboard", 600);
        
        JButton viewAttendance = new JButton("View Attendance");
        viewAttendance.setBounds(50, 80, 150, 30);
        frame.add(viewAttendance);
        
        JButton viewHomework = new JButton("View Homework");
        viewHomework.setBounds(220, 80, 150, 30);
        frame.add(viewHomework);
        
        JButton viewGrades = new JButton("View Grades");
        viewGrades.setBounds(390, 80, 150, 30);
        frame.add(viewGrades);
        
        String studentId = getStudentId(username);
        if (studentId == null) {
            JOptionPane.showMessageDialog(frame, "Could not find student details.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        viewAttendance.addActionListener(e -> showAttendanceDialog(frame, studentId));
        viewGrades.addActionListener(e -> showRecordsDialog(frame, "Grades", "SELECT subject, grade FROM grades WHERE student_id = ?", studentId));
        viewHomework.addActionListener(e -> showHomeworkDialog(frame, studentId));
        
        frame.setVisible(true);
    }

    // --- Teacher Functionality ---
    private static void showTeacherLoginDialog(Frame parent) {
        JDialog dialog = new JDialog(parent, "Teacher Login", true);
        dialog.setSize(400, 250);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Teacher Login", 400);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 80, 25);
        dialog.add(userLabel);

        JTextField userText = new JTextField(20);
        userText.setBounds(150, 80, 165, 25);
        dialog.add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 80, 25);
        dialog.add(passLabel);

        JPasswordField passText = new JPasswordField(20);
        passText.setBounds(150, 120, 165, 25);
        dialog.add(passText);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(150, 160, 100, 25);
        dialog.add(loginButton);

        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            String sql = "SELECT * FROM teachers WHERE username = ? AND password = ?";
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(dialog, "Login successful!");
                    dialog.dispose();
                    showTeacherDashboard();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                 JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialog.setVisible(true);
    }

    private static void showTeacherDashboard() {
        JFrame frame = new JFrame("Teacher Dashboard");
        frame.setSize(600, 200);
        frame.getContentPane().setBackground(bgColor);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);

        addHeader(frame, "Teacher Dashboard", 600);

        JButton markAttendance = new JButton("Mark Attendance");
        markAttendance.setBounds(20, 80, 150, 30);
        frame.add(markAttendance);

        JButton assignHomework = new JButton("Assign Homework");
        assignHomework.setBounds(190, 80, 150, 30);
        frame.add(assignHomework);

        JButton assignGrades = new JButton("Assign Grades");
        assignGrades.setBounds(360, 80, 150, 30);
        frame.add(assignGrades);

        markAttendance.addActionListener(e -> showMarkAttendanceDialog(frame));
        assignHomework.addActionListener(e -> showAssignHomeworkDialog(frame));
        assignGrades.addActionListener(e -> showAssignGradesDialog(frame));

        frame.setVisible(true);
    }
    
    private static void showMarkAttendanceDialog(Frame parent) {
        Vector<String> studentIds = getStudentIds();
        if (studentIds.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No students found. Please add a student first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parent, "Mark Attendance", true);
        dialog.setSize(400, 310);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Mark Attendance", 400);

        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setBounds(20, 60, 120, 25);
        dialog.add(idLabel);
        
        JComboBox<String> idComboBox = new JComboBox<>(studentIds);
        idComboBox.setBounds(150, 60, 200, 25);
        dialog.add(idComboBox);

        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setBounds(20, 90, 120, 25);
        dialog.add(subjectLabel);
        JTextField subjectField = new JTextField();
        subjectField.setBounds(150, 90, 200, 25);
        dialog.add(subjectField);

        JLabel dateLabel = new JLabel("Date (YYYY-MM-DD):");
        dateLabel.setBounds(20, 120, 120, 25);
        dialog.add(dateLabel);
        JTextField dateField = new JTextField();
        dateField.setBounds(150, 120, 200, 25);
        dialog.add(dateField);

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(20, 150, 120, 25);
        dialog.add(statusLabel);
        String[] statuses = {"Present", "Absent"};
        JComboBox<String> statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setBounds(150, 150, 200, 25);
        dialog.add(statusComboBox);

        JButton saveButton = new JButton("Save");
        saveButton.setBounds(150, 190, 80, 25);
        dialog.add(saveButton);

        saveButton.addActionListener(e -> {
            String studentId = (String) idComboBox.getSelectedItem();
            String subject = subjectField.getText().trim();
            String date = dateField.getText().trim();
            String status = (String) statusComboBox.getSelectedItem();

            if (studentId == null || date.isEmpty() || subject.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "INSERT INTO attendance(student_id, subject, date, status) VALUES(?,?,?,?)";
            try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, studentId);
                pstmt.setString(2, subject);
                pstmt.setString(3, date);
                pstmt.setString(4, status);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Attendance saved to database!");

                String studentName = getStudentNameById(studentId); 

                try {
                    java.io.File txtFile = new java.io.File("attendance_records.txt");
                    boolean fileExists = txtFile.exists();
                    try (java.io.FileWriter fw = new java.io.FileWriter(txtFile, true);
                         java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                        if (!fileExists || txtFile.length() == 0) {
                            pw.println(String.format("%-12s | %-25s | %-15s | %-10s | %-12s", "Student ID", "Name", "Subject", "Status", "Date"));
                            pw.println("-------------------------------------------------------------------------------------");
                        }
                        pw.println(String.format("%-12s | %-25s | %-15s | %-10s | %-12s", studentId, studentName, subject, status, date));
                    }
                } catch (java.io.IOException ioex) {
                    JOptionPane.showMessageDialog(dialog, "Error saving to .txt file: " + ioex.getMessage());
                }

                try {
                    java.io.File csvFile = new java.io.File("attendance_records.csv");
                    boolean fileExists = csvFile.exists();
                    try (java.io.FileWriter fw = new java.io.FileWriter(csvFile, true);
                         java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                        if (!fileExists || csvFile.length() == 0) {
                            pw.println("Student ID,Name,Subject,Status,Date");
                        }
                        pw.println(studentId + "," + studentName + "," + subject + "," + status + "," + date);
                    }
                } catch (java.io.IOException ioex) {
                    JOptionPane.showMessageDialog(dialog, "Error saving to .csv file: " + ioex.getMessage());
                }

                dialog.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialog.setVisible(true);
    }

    private static void showAssignHomeworkDialog(Frame parent) {
        Vector<String> studentIds = getStudentIds();
        if (studentIds.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No students found. Please add a student first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parent, "Assign Homework", true);
        dialog.setSize(400, 250);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Assign Homework", 400);

        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setBounds(20, 60, 120, 25);
        dialog.add(idLabel);

        JComboBox<String> idComboBox = new JComboBox<>(studentIds);
        idComboBox.setBounds(150, 60, 200, 25);
        dialog.add(idComboBox);

        JLabel assignmentLabel = new JLabel("Assignment:");
        assignmentLabel.setBounds(20, 90, 120, 25);
        dialog.add(assignmentLabel);
        JTextField assignmentField = new JTextField();
        assignmentField.setBounds(150, 90, 200, 25);
        dialog.add(assignmentField);

        JButton saveButton = new JButton("Save");
        saveButton.setBounds(150, 130, 80, 25);
        dialog.add(saveButton);

        saveButton.addActionListener(e -> {
            String studentId = (String) idComboBox.getSelectedItem();
            String assignment = assignmentField.getText().trim();
            String status = "Assigned";

            if (studentId == null || assignment.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "INSERT INTO homework(student_id, assignment, status) VALUES(?,?,?)";
            try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, studentId);
                pstmt.setString(2, assignment);
                pstmt.setString(3, status);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Homework saved to database!");

                String studentName = getStudentNameById(studentId);

                try {
                    java.io.File txtFile = new java.io.File("homework_records.txt");
                    boolean fileExists = txtFile.exists();
                    try (java.io.FileWriter fw = new java.io.FileWriter(txtFile, true);
                         java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                        if (!fileExists || txtFile.length() == 0) {
                            pw.println(String.format("%-12s | %-25s | %-10s | %s", "Student ID", "Name", "Status", "Assignment"));
                            pw.println("--------------------------------------------------------------------------------");
                        }
                        pw.println(String.format("%-12s | %-25s | %-10s | %s", studentId, studentName, status, assignment));
                    }
                } catch (java.io.IOException ioex) {
                    JOptionPane.showMessageDialog(dialog, "Error saving to .txt file: " + ioex.getMessage());
                }

                try {
                    java.io.File csvFile = new java.io.File("homework_records.csv");
                    boolean fileExists = csvFile.exists();
                    try (java.io.FileWriter fw = new java.io.FileWriter(csvFile, true);
                         java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                        if (!fileExists || csvFile.length() == 0) {
                            pw.println("Student ID,Name,Status,Assignment");
                        }
                        pw.println(studentId + "," + studentName + "," + status + ",\"" + assignment + "\"");
                    }
                } catch (java.io.IOException ioex) {
                    JOptionPane.showMessageDialog(dialog, "Error saving to .csv file: " + ioex.getMessage());
                }

                dialog.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialog.setVisible(true);
    }

    private static void showAssignGradesDialog(Frame parent) {
        Vector<String> studentIds = getStudentIds();
        if (studentIds.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No students found. Please add a student first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    
        JDialog dialog = new JDialog(parent, "Assign Grades", true);
        dialog.setSize(400, 280);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Assign Grades", 400);

        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setBounds(20, 60, 120, 25);
        dialog.add(idLabel);

        JComboBox<String> idComboBox = new JComboBox<>(studentIds);
        idComboBox.setBounds(150, 60, 200, 25);
        dialog.add(idComboBox);

        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setBounds(20, 90, 120, 25);
        dialog.add(subjectLabel);
        JTextField subjectField = new JTextField();
        subjectField.setBounds(150, 90, 200, 25);
        dialog.add(subjectField);

        JLabel gradeLabel = new JLabel("Grade:");
        gradeLabel.setBounds(20, 120, 120, 25);
        dialog.add(gradeLabel);
        String[] grades = {"O", "A+", "A", "B+", "B", "C", "D", "E", "F"};
        JComboBox<String> gradeComboBox = new JComboBox<>(grades);
        gradeComboBox.setBounds(150, 120, 200, 25);
        dialog.add(gradeComboBox);

        JButton saveButton = new JButton("Save");
        saveButton.setBounds(150, 160, 80, 25);
        dialog.add(saveButton);

        saveButton.addActionListener(e -> {
            String studentId = (String) idComboBox.getSelectedItem();
            String subject = subjectField.getText().trim();
            String grade = (String) gradeComboBox.getSelectedItem();

            if (studentId == null || subject.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "INSERT INTO grades(student_id, subject, grade) VALUES(?,?,?)";
            try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, studentId);
                pstmt.setString(2, subject);
                pstmt.setString(3, grade);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Grade saved to database!");

                String studentName = getStudentNameById(studentId);

                try {
                    java.io.File txtFile = new java.io.File("grades_records.txt");
                    boolean fileExists = txtFile.exists();
                    try (java.io.FileWriter fw = new java.io.FileWriter(txtFile, true);
                         java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                        if (!fileExists || txtFile.length() == 0) {
                            pw.println(String.format("%-12s | %-25s | %-15s | %s", "Student ID", "Name", "Subject", "Grade"));
                            pw.println("--------------------------------------------------------------------");
                        }
                        pw.println(String.format("%-12s | %-25s | %-15s | %s", studentId, studentName, subject, grade));
                    }
                } catch (java.io.IOException ioex) {
                    JOptionPane.showMessageDialog(dialog, "Error saving to .txt file: " + ioex.getMessage());
                }

                try {
                    java.io.File csvFile = new java.io.File("grades_records.csv");
                    boolean fileExists = csvFile.exists();
                    try (java.io.FileWriter fw = new java.io.FileWriter(csvFile, true);
                         java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                        if (!fileExists || csvFile.length() == 0) {
                            pw.println("Student ID,Name,Subject,Grade");
                        }
                        pw.println(studentId + "," + studentName + "," + subject + "," + grade);
                    }
                } catch (java.io.IOException ioex) {
                    JOptionPane.showMessageDialog(dialog, "Error saving to .csv file: " + ioex.getMessage());
                }

                dialog.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialog.setVisible(true);
    }

    // --- Helper & Utility Methods ---

    private static void showRecordsDialog(Frame parent, String title, String sql, String studentId) {
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setSize(400, 340);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        
        addHeader(dialog, title, 400);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> recordsList = new JList<>(listModel);
        
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            
            if (!rs.isBeforeFirst()) { 
                listModel.addElement("No records found.");
            } else {
                while(rs.next()) {
                    String col1Name = meta.getColumnName(1).substring(0, 1).toUpperCase() + meta.getColumnName(1).substring(1);
                    String col2Name = meta.getColumnName(2).substring(0, 1).toUpperCase() + meta.getColumnName(2).substring(1);
                    listModel.addElement(String.format("%s: %s, %s: %s", col1Name, rs.getString(1), col2Name, rs.getString(2)));
                }
            }
        } catch (SQLException ex) {
            listModel.addElement("Error loading records.");
        }
        
        JScrollPane scrollPane = new JScrollPane(recordsList);
        scrollPane.setBounds(20, 60, 345, 220);
        dialog.add(scrollPane);
        
        dialog.setVisible(true);
    }
    
    private static void showAttendanceDialog(Frame parent, String studentId) {
        JDialog dialog = new JDialog(parent, "Attendance Records", true);
        dialog.setSize(500, 340);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        
        addHeader(dialog, "Attendance Records", 500);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> recordsList = new JList<>(listModel);
        
        String sql = "SELECT date, status, subject FROM attendance WHERE student_id = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (!rs.isBeforeFirst()) { 
                listModel.addElement("No records found.");
            } else {
                while(rs.next()) {
                    String record = String.format("Date: %s, Status: %s, Subject: %s", 
                                                  rs.getString("date"), 
                                                  rs.getString("status"), 
                                                  rs.getString("subject"));
                    listModel.addElement(record);
                }
            }
        } catch (SQLException ex) {
            listModel.addElement("Error loading records.");
        }
        
        JScrollPane scrollPane = new JScrollPane(recordsList);
        scrollPane.setBounds(20, 60, 445, 220);
        dialog.add(scrollPane);
        
        dialog.setVisible(true);
    }

    private static void showHomeworkDialog(Frame parent, String studentId) {
        JDialog dialog = new JDialog(parent, "Homework Assignments", true);
        dialog.setSize(500, 350);
        dialog.getContentPane().setBackground(bgColor);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);

        addHeader(dialog, "Homework Assignments", 500);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> homeworkList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(homeworkList);
        scrollPane.setBounds(20, 60, 440, 180);
        dialog.add(scrollPane);

        Runnable refreshHomework = () -> {
            listModel.clear();
            String sql = "SELECT assignment, status FROM homework WHERE student_id = ?";
            try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, studentId);
                ResultSet rs = pstmt.executeQuery();
                if (!rs.isBeforeFirst()) {
                    listModel.addElement("No homework found.");
                } else {
                    while (rs.next()) {
                        listModel.addElement(String.format("Status: %-10s | Assignment: %s", rs.getString("status"), rs.getString("assignment")));
                    }
                }
            } catch (SQLException ex) {
                listModel.addElement("Error loading homework.");
            }
        };

        refreshHomework.run();

        JButton doneButton = new JButton("Mark as Done");
        doneButton.setBounds(180, 250, 120, 25);
        dialog.add(doneButton);

        doneButton.addActionListener(e -> {
            String selectedItem = homeworkList.getSelectedValue();
            if (selectedItem == null || selectedItem.contains("No homework found.")) {
                JOptionPane.showMessageDialog(dialog, "Please select an assignment.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (selectedItem.contains("Status: Done")) {
                JOptionPane.showMessageDialog(dialog, "This assignment is already marked as done.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            String assignmentName = selectedItem.substring(selectedItem.indexOf("Assignment: ") + 12);

            int confirm = JOptionPane.showConfirmDialog(dialog, "Mark this assignment as done?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String sql = "UPDATE homework SET status = 'Done' WHERE student_id = ? AND assignment = ?";
                try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, studentId);
                    pstmt.setString(2, assignmentName);
                    int rowsUpdated = pstmt.executeUpdate();
                    if (rowsUpdated > 0) {
                        JOptionPane.showMessageDialog(dialog, "Assignment marked as done!");
                        refreshHomework.run();
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        dialog.setVisible(true);
    }
    
    private static String getStudentId(String username) {
        String sql = "SELECT student_id FROM students WHERE username = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("student_id");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student ID: " + e.getMessage());
        }
        return null;
    }

    private static void addHeader(Window window, String text, int width) {
        Container container = (window instanceof JFrame) ? ((JFrame)window).getContentPane() : ((JDialog)window).getContentPane();
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(headerColor);
        headerPanel.setBounds(0, 0, width, 50);
        JLabel titleLabel = new JLabel(text);
        titleLabel.setForeground(fontColor);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(titleLabel);
        container.add(headerPanel);
    }

    private static void confirmExit(Frame frame) {
        int result = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to exit?",
            "Exit Confirmation",
            JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            frame.dispose();
            System.exit(0);
        }
    }
    
    private static Vector<String> getStudentIds() {
        Vector<String> studentIds = new Vector<>();
        String sql = "SELECT student_id FROM students ORDER BY student_id";
        try (Connection conn = DatabaseManager.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                studentIds.add(rs.getString("student_id"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student IDs: " + e.getMessage());
        }
        return studentIds;
    }
    
    private static String getStudentNameById(String studentId) {
        String sql = "SELECT name FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student name: " + e.getMessage());
        }
        return "Unknown"; // Return a default value if not found
    }
}
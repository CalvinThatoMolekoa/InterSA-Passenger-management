/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package formativeassessment3gui;

/**
 *
 * @author Mcxvi
 */

import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class FormativeAssessment3GUI extends JFrame {
    private final JTextField nameField, surnameField, destinationField, phoneField;
    private final JButton insertButton, viewButton, exitButton;
    private final JTextArea displayArea;
    public static FormativeAssessment3GUI FormativeAssessment3GUI;

    // Database credentials

    private final String dbUrl = "jdbc:mysql://localhost:3306/fa3_assessment?zeroDateTimeBehavior=CONVERT_TO_NULL";
    private final String dbUsername = "root";
    private final String dbPassword = "Savagersa@26";

    public FormativeAssessment3GUI() {
        setTitle("InterSA: Passenger Management");
        setSize(700, 500);
        setLocationRelativeTo(null); // Center window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        // Load custom font for labels and buttons
        Font labelFont = new Font("SansSerif", Font.BOLD, 16);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 14);

        // Gradient background panel
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(85, 151, 210), getWidth(), getHeight(), new Color(232, 98, 131));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new BorderLayout(15, 15));
        backgroundPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setOpaque(false); // Transparent for gradient background
        
        // Name field
        JLabel nameLabel = new JLabel("Passenger Name:");
        nameLabel.setFont(labelFont);
        nameLabel.setForeground(Color.WHITE);
        nameField = new JTextField(20);
        nameField.setFont(fieldFont);
        inputPanel.add(nameLabel);
        inputPanel.add(nameField);

        // Surname field
        JLabel surnameLabel = new JLabel("Surname:");
        surnameLabel.setFont(labelFont);
        surnameLabel.setForeground(Color.WHITE);
        surnameField = new JTextField(20);
        surnameField.setFont(fieldFont);
        inputPanel.add(surnameLabel);
        inputPanel.add(surnameField);

        // Destination field
        JLabel destinationLabel = new JLabel("Destination:");
        destinationLabel.setFont(labelFont);
        destinationLabel.setForeground(Color.WHITE);
        destinationField = new JTextField(20);
        destinationField.setFont(fieldFont);
        inputPanel.add(destinationLabel);
        inputPanel.add(destinationField);

        // Phone field
        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneLabel.setFont(labelFont);
        phoneLabel.setForeground(Color.WHITE);
        phoneField = new JTextField(20);
        phoneField.setFont(fieldFont);
        inputPanel.add(phoneLabel);
        inputPanel.add(phoneField);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setOpaque(false); // Transparent for gradient background

        insertButton = createStyledButton("Add Passenger", new Color(76, 175, 80), fieldFont);
        viewButton = createStyledButton("View Passengers", new Color(33, 150, 243), fieldFont);
        exitButton = createStyledButton("Exit", new Color(244, 67, 54), fieldFont);

        buttonPanel.add(insertButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(exitButton);

        // Text Area for displaying records
        displayArea = new JTextArea(10, 40);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        displayArea.setEditable(false);
        displayArea.setBackground(Color.WHITE);
        displayArea.setForeground(Color.BLACK);
        displayArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollPane = new JScrollPane(displayArea);

        // Add components to background panel
        backgroundPanel.add(inputPanel, BorderLayout.NORTH);
        backgroundPanel.add(buttonPanel, BorderLayout.CENTER);
        backgroundPanel.add(scrollPane, BorderLayout.SOUTH);

        // Add background panel to the frame
        add(backgroundPanel);

        // Event Listeners
        insertButton.addActionListener(e -> insertRecord());
        viewButton.addActionListener(e -> viewRecords());
        exitButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    // Method to validate input fields
    private boolean validateFields() {
        if (nameField.getText().isEmpty() || surnameField.getText().isEmpty() ||
            destinationField.getText().isEmpty() || phoneField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields must be filled out.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    // Insert a record into the MySQL database
    private void insertRecord() {
        if (!validateFields()) return;

        String sql = "INSERT INTO passenger_details (name, surname, destination, phone) VALUES (?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, nameField.getText());
            preparedStatement.setString(2, surnameField.getText());
            preparedStatement.setString(3, destinationField.getText());
            preparedStatement.setString(4, phoneField.getText());

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                displayArea.append("Passenger added successfully.\n");
            } else {
                displayArea.append("Failed to add passenger.\n");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.append("Database error: " + e.getMessage() + "\n");
        }
    }

    // View records from the MySQL database
    private void viewRecords() {
        String sql = "SELECT * FROM passenger_details";

        try (Connection connection = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            displayArea.setText("Passenger Details:\nName\tSurname\tDestination\tPhone\n");
            displayArea.append("-----------------------------------------------\n");
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                String surname = resultSet.getString("surname");
                String destination = resultSet.getString("destination");
                String phone = resultSet.getString("phone");
                displayArea.append(name + "\t" + surname + "\t" + destination + "\t" + phone + "\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.append("Database error: " + e.getMessage() + "\n");
        }
    }

    // Helper method to create styled buttons
    private JButton createStyledButton(String text, Color backgroundColor, Font font) {
        JButton button = new JButton(text);
        button.setFont(font);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });

        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> FormativeAssessment3GUI = new FormativeAssessment3GUI());
    }
}


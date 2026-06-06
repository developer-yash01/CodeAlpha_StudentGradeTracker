import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class StudentGradeTracker {

    static class Student {
        String name;
        double grade;

        public Student(String name, double grade) {
            this.name = name;
            this.grade = grade;
        }
    }

    private ArrayList<Student> students = new ArrayList<>();
    private JFrame frame;
    private JTextField nameField;
    private JTextField gradeField;
    private JTextArea displayArea;
    private final String FILE_NAME = "grades.txt";

    public StudentGradeTracker() {
        loadData();

        frame = new JFrame("Student Grade Tracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(248, 249, 250));

        Font customFont = new Font("Be Vietnam Pro", Font.PLAIN, 14);
        Font boldFont = new Font("Be Vietnam Pro", Font.BOLD, 14);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(3, 2, 10, 15));
        inputPanel.setBorder(new EmptyBorder(25, 25, 20, 25));
        inputPanel.setBackground(new Color(248, 249, 250));

        JLabel nameLabel = new JLabel("Student Name:");
        nameLabel.setFont(boldFont);
        inputPanel.add(nameLabel);

        nameField = new JTextField();
        nameField.setFont(customFont);
        inputPanel.add(nameField);

        JLabel gradeLabel = new JLabel("Grade:");
        gradeLabel.setFont(boldFont);
        inputPanel.add(gradeLabel);

        gradeField = new JTextField();
        gradeField.setFont(customFont);
        inputPanel.add(gradeField);

        JButton addButton = new JButton("Add Student");
        addButton.setFont(boldFont);
        addButton.setBackground(new Color(41, 128, 185));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);

        JButton calcButton = new JButton("Calculate Summary");
        calcButton.setFont(boldFont);
        calcButton.setBackground(new Color(46, 204, 113));
        calcButton.setForeground(Color.WHITE);
        calcButton.setFocusPainted(false);

        inputPanel.add(addButton);
        inputPanel.add(calcButton);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(customFont);
        displayArea.setMargin(new Insets(15, 15, 15, 15));
        displayArea.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));
        scrollPane.getViewport().setBackground(new Color(248, 249, 250));

        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addStudent();
            }
        });

        calcButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                calculateSummary();
            }
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        refreshDisplay();
    }

    private void loadData() {
        try {
            File file = new File(FILE_NAME);
            if (file.exists()) {
                Scanner fileScanner = new Scanner(file);
                while (fileScanner.hasNextLine()) {
                    String line = fileScanner.nextLine();
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        students.add(new Student(parts[0], Double.parseDouble(parts[1])));
                    }
                }
                fileScanner.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveData() {
        try {
            FileWriter writer = new FileWriter(FILE_NAME);
            for (Student s : students) {
                writer.write(s.name + "," + s.grade + "\n");
            }
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String gradeText = gradeField.getText().trim();

        if (name.isEmpty() || gradeText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter both name and grade.");
            return;
        }

        try {
            double grade = Double.parseDouble(gradeText);
            students.add(new Student(name, grade));
            saveData();
            refreshDisplay();
            nameField.setText("");
            gradeField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid number for the grade.");
        }
    }
    
    private void refreshDisplay() {
        displayArea.setText("");
        for (Student student : students) {
            displayArea.append("Student: " + student.name + "   |   Grade: " + student.grade + "\n");
        }
    }

    private void calculateSummary() {
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No students added yet.");
            return;
        }

        double total = 0;
        double highest = students.get(0).grade;
        double lowest = students.get(0).grade;
        String highestStudent = students.get(0).name;
        String lowestStudent = students.get(0).name;

        displayArea.append("\n=== Summary Report ===\n");
        for (Student student : students) {
            total += student.grade;
            if (student.grade > highest) {
                highest = student.grade;
                highestStudent = student.name;
            }
            if (student.grade < lowest) {
                lowest = student.grade;
                lowestStudent = student.name;
            }
        }

        double average = total / students.size();

        displayArea.append(String.format("Average Score: %.2f\n", average));
        displayArea.append("Highest Score: " + highest + " (" + highestStudent + ")\n");
        displayArea.append("Lowest Score: " + lowest + " (" + lowestStudent + ")\n");
        displayArea.append("======================\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new StudentGradeTracker();
            }
        });
    }
}
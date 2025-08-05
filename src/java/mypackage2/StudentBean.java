package mypackage2;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import java.sql.*;
import java.util.*;

@ManagedBean(name = "studentBean")
@ViewScoped
public class StudentBean {

    private Student student = new Student();
    private List<Student> students;
    private Student selectedStudent = new Student();

    private List<String> classList;
    private Map<String, List<String>> subjectMap;
    private List<String> subjectsForClass;

    @PostConstruct
    public void init() {
        loadStudents();
        classList = Arrays.asList("Class 1", "Class 2", "Class 3");

        subjectMap = new HashMap<>();
        subjectMap.put("Class 1", Arrays.asList("Math", "English", "Science"));
        subjectMap.put("Class 2", Arrays.asList("Biology", "Chemistry", "Physics"));
        subjectMap.put("Class 3", Arrays.asList("History", "Geography", "Economics"));

        subjectsForClass = new ArrayList<>();
    }

    public void onClassChange() {
        subjectsForClass = subjectMap.getOrDefault(student.getStudentClass(), new ArrayList<>());
    }

    public void onClassChangeEdit() {
        subjectsForClass = subjectMap.getOrDefault(selectedStudent.getStudentClass(), new ArrayList<>());
    }

    public void save() {
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO students (name, address, class, subject) VALUES (?, ?, ?, ?)");
            ps.setString(1, student.getName());
            ps.setString(2, student.getAddress());
            ps.setString(3, student.getStudentClass());
            ps.setString(4, student.getSubject());
            ps.executeUpdate();

            student = new Student(); // reset
            loadStudents();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Student saved!"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update() {
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE students SET name=?, address=?, class=?, subject=? WHERE id=?");
            ps.setString(1, selectedStudent.getName());
            ps.setString(2, selectedStudent.getAddress());
            ps.setString(3, selectedStudent.getStudentClass());
            ps.setString(4, selectedStudent.getSubject());
            ps.setInt(5, selectedStudent.getId());
            ps.executeUpdate();

            loadStudents();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Student updated!"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete(Student stu) {
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE id=?");
            ps.setInt(1, stu.getId());
            ps.executeUpdate();

            loadStudents();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Student deleted!"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadStudents() {
        students = new ArrayList<>();
        try (Connection conn = getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM students");

            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setAddress(rs.getString("address"));
                s.setStudentClass(rs.getString("class"));
                s.setSubject(rs.getString("subject"));
                students.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/your_db", "root", "your_password");
    }

    // Getters and Setters
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public List<Student> getStudents() { return students; }

    public List<String> getClassList() { return classList; }

    public List<String> getSubjectsForClass() { return subjectsForClass; }

    public Student getSelectedStudent() { return selectedStudent; }
    public void setSelectedStudent(Student selectedStudent) { this.selectedStudent = selectedStudent; }
}

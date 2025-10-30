package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AttendanceRecord implements Serializable {

    private String studentId;
    private String studentName;
    private String program; // New field for the student's program/course
    private String date;
    private String status; // Present, Absent, Excuse
    private static final long serialVersionUID = 1L;
    
    // Default constructor sets the current date and default status
    public AttendanceRecord() {
        this.status = "Present"; 
        this.date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    // Getters and Setters

    public String getStudentId() {
        return studentId;
    }
    public void setStudentId(String studentId){
       this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", program='" + program + '\'' +
                ", date=" + date +
                ", status='" + status + '\'' +
                '}';
    }
}
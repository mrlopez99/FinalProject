package controller;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import model.AttendanceRecord;
import model.AttendanceManager;
import ui.MainForm2; // Assuming the view class is still named MainForm

 
public class AttendanceController {
    private final AttendanceManager model;
    private MainForm2 view; 

    public AttendanceController(AttendanceManager model) {
        this.model = model;
    }

    public void setView(MainForm2 view) {
        this.view = view;
    }
        
    /**
     * Handles recording a new attendance entry.
     * @param name The student's name.
     * @param program The student's program/course.
     * @param date The date of the attendance.
     */
   public void handleRecordAttendance(String name, String program, String date){ 
    // 1. CRITICAL FIX: Only validate Name and Program for ADD mode.
    // The date should be optional and default to the model's constructor (today's date).
    if (name.trim().isEmpty() || program.trim().isEmpty()){
        return;
    }
    
    // Create the new attendance record
    AttendanceRecord record = new AttendanceRecord();
    record.setStudentName(name);
    record.setProgram(program);
    
    // 2. CRITICAL FIX: If date is passed (i.e., not null/empty), set it. Otherwise,
    // rely on the default date set in the AttendanceRecord constructor.
    if (date != null && !date.trim().isEmpty()) {
        record.setDate(date);
    }
    // Note: The record.setDate will be skipped, keeping the default date from the constructor.

    record.setStatus("Present"); // Default new status

    this.model.addRecord(record);
    this.model.saveRecords();
    
    if (this.view != null){
        this.view.refreshRecordList(); 
    }
}
    public boolean handleDeleteRecord(String recordId){
        
        AttendanceRecord record = this.model.deleteRecord(recordId); 
        if (record != null){
            this.model.saveRecords();
            System.out.println("Deleted Record: " + record);
            if (view != null) {
                this.view.refreshRecordList();
            }
            return true;
        }else{
            System.out.println("Record not found");
            return  false;
        }
    }

    /**
     * Handles updating an existing attendance record.
     * @param recordId The unique ID of the attendance record.
     * @param name The updated student's name.
     * @param program The updated student's program/course.
     * @param date The updated date.
     * @param status The new attendance status (Present, Absent, Excuse).
     * @return true if updated, false otherwise.
     */
    public boolean handleUpdateAttendance(String recordId, String name, String program, String date, String status){
        if (name.trim().isEmpty() || program.trim().isEmpty() || date.trim().isEmpty() || status.trim().isEmpty()) {
            return false;
        }
        
        AttendanceRecord record = this.model.findRecord(recordId);
        if (record == null) {
            return false;
        }
        
        record.setStudentName(name);
        record.setProgram(program);
        record.setDate(date);
        record.setStatus(status);

        boolean updated = this.model.updateRecord(record);
        
        if (updated) {
            this.model.saveRecords();
            
            if (this.view != null) {
                this.view.refreshRecordList();
            }
            return true;
        }
        return false;
    }

    public List<AttendanceRecord> getAllRecords(){ // Renamed method
        Collection<AttendanceRecord> recordsFromMap = this.model.findAll().values();
        return new ArrayList<>(recordsFromMap);
    }
    
    public AttendanceRecord getRecordDetails(String recordId){ // Renamed method
        return this.model.findRecord(recordId);
    }
}
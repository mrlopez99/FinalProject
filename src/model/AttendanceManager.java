package model;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import util.IdGenerator;


public class AttendanceManager {
    // New filename
    private static final String FILE_NAME = "student_attendance.ser";
    // Stores records, keyed by a unique record ID (like the old barcode)
    private HashMap<String, AttendanceRecord> records;

    public AttendanceManager() {
        records = new HashMap<>(); 
        loadRecords(); 
    }

   public void addRecord(AttendanceRecord record) {
    if (record == null) {
        return;
    }

    // Set default year to current year
    int year = LocalDate.now().getYear(); 
    String dateString = record.getDate();

    // Check if dateString is valid before trying to split and parse
    if (dateString != null && !dateString.trim().isEmpty()) {
        try {
            String[] parts = dateString.split("/");
            // Assuming dd/MM/yyyy format, year is parts[2]
            if (parts.length == 3) {
                year = Integer.parseInt(parts[2]);
            }
        } catch (Exception e) {
             Logger.getLogger(AttendanceManager.class.getName()).log(Level.WARNING, "Could not parse year from date: " + dateString + ", using current year.", e);
        }
    }

    // Generate a unique ID (ATT-XXXXXX)
    String recordId = IdGenerator.generateNewId(year);
    while (records.containsKey(recordId)) {
        recordId = IdGenerator.generateNewId(year);
    }
    
    record.setStudentId(recordId); 
    records.put(recordId, record);
}
    
    public AttendanceRecord deleteRecord(String recordId){
        return records.remove(recordId); 
    }

    public AttendanceRecord findRecord(String recordId) {
        return records.get(recordId);
    }
    
    public HashMap<String, AttendanceRecord> findAll(){
        return records;
    }
    
    public boolean updateRecord(AttendanceRecord updatedRecord) {
        if (records.containsKey(updatedRecord.getStudentId())) { // Check existence using the recordId (stored in studentId field)
            records.put(updatedRecord.getStudentId(), updatedRecord);
            return true;
        }
        return false;
    }
    
    public void loadRecords(){
        try(FileInputStream fis = new FileInputStream(this.FILE_NAME);
            ObjectInputStream ois = new ObjectInputStream(fis)){
            
            Object readObj = ois.readObject();
            this.records = (HashMap<String, AttendanceRecord>) readObj;
            
        } catch (IOException | ClassNotFoundException e) {
            if (!e.getMessage().contains("No such file")) {
                Logger.getLogger(AttendanceManager.class.getName()).log(Level.SEVERE, "Error loading records.", e);
            }
        }
    }
    
    public int saveRecords(){
        int errorCode = 0;
        try(FileOutputStream fos = new FileOutputStream(this.FILE_NAME);
            ObjectOutputStream oos = new ObjectOutputStream(fos)){
            
            oos.writeObject(records); 
            
        }catch(IOException e){
            errorCode = 1;
            Logger.getLogger(AttendanceManager.class.getName()).log(Level.SEVERE, "Error saving records.", e);
        }
        return errorCode;
    }
}
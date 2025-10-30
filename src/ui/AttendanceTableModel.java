package ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.AttendanceRecord;

/**
 * Custom TableModel to display AttendanceRecord objects in a JTable.
 */
public class AttendanceTableModel extends AbstractTableModel {
    private List<AttendanceRecord> records;
    // Updated column names
    private final String[] COLUMN_NAMES = {"Record ID", "Name", "Program", "Date", "Status"};
    
    public AttendanceTableModel() {
        this.records = new ArrayList<>();
    }

    public AttendanceRecord getRecordAt(int row) {
        return records.get(row);
    }

    @Override
    public int getRowCount() {
        return this.records.size();
    }

    @Override
    public int getColumnCount() {
        return this.COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        AttendanceRecord record = records.get(rowIndex);
        
        return switch (columnIndex) {
            case 0 ->  record.getStudentId();
            case 1 ->  record.getStudentName();
            case 2 -> record.getProgram(); // New Column
            case 3 -> record.getDate();
            case 4 ->  record.getStatus();
            default ->  null;
        };
    }
    
    /**
     * Replaces the list of records in the model and fires an update event.
     * @param records The new list of AttendanceRecord objects.
     */
    public void setRecords(List<AttendanceRecord> records){
        this.records = records;
        fireTableDataChanged();
    }
    
    public String getRecordId(int rowIndex){
        // We are using the studentId field in the model to store the unique Record ID
        return records.get(rowIndex).getStudentId();
    }
}
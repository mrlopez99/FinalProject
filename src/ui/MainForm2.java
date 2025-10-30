/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ui;

import controller.AttendanceController;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.TableColumnModel;
import model.AttendanceRecord;

/**
 *
 * @author jheso
 */
public class MainForm2 extends javax.swing.JFrame {

    private AttendanceController controller; 
    private AttendanceTableModel tableModel;
    private String selectedRecordId; 
    private String saveMode;

     
    public MainForm2(AttendanceController controller) {
        this.controller = controller;
        // CRITICAL: Must use the new AttendanceTableModel class
        this.tableModel = new AttendanceTableModel(); 
                
        initComponents();
        setUpDefaultDisplay();
        
        setupListTable();
        setUpRowSelectionListener();        
        
        // CRITICAL: Ensure this calls the method below
        refreshRecordList(); // Renamed to reflect AttendanceRecord
    }

    private void setUpDefaultDisplay(){
        // default labels and textfield visibility. 
        // Name and Program remain visible for initial ADD. Date and Status are hidden/optional for ADD.
        this.jLabeldate.setVisible(false); // Date field
        this.jLabelstatus.setVisible(false); // Status field
        
        this.jTextAreadate.setVisible(false);
        this.jTextAreastatus.setVisible(false);
        
        // default textfield text (clearing fields)
        this.jTextAreaname.setText("");
        this.jTextAreaprogram.setText("");
        this.jTextAreadate.setText("");
        this.jTextAreastatus.setText("");
        
        // default buttons
        this.buttondelete.setEnabled(false);
        // default action for save is add
        this.saveMode = "ADD";
    }
    
    private void setupListTable() {
        //set the modified tablemodel
        jTable1.setModel(tableModel);
        jTable1.getTableHeader().setReorderingAllowed(false);
        jTable1.setAutoCreateColumnsFromModel(true);
        jTable1.createDefaultColumnsFromModel();
        setupTableColumnWidths();
    }
    
    // Public method for controller to update the table (CRITICAL: Renamed from refreshStudentList)
    public void refreshRecordList(){
        String savedSelectedId = this.selectedRecordId; 
        System.out.println("Selected Record ID:" + savedSelectedId);
                
        // CRITICAL: Uses getAllRecords from the controller
        List<AttendanceRecord> records = controller.getAllRecords();
        for (AttendanceRecord record : records) {
            System.out.println(record);
        }
        
        // Update the JTableModel (CRITICAL: setRecords)
        this.tableModel.setRecords(records);
        
        if (savedSelectedId != null) {
            int newModelRow = -1;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                // CRITICAL: Use the getStudentId getter from the AttendanceRecord model
                if (savedSelectedId.equals(tableModel.getRecordAt(i).getStudentId())) { 
                    newModelRow = i;
                    break;
                }
            }
            if (newModelRow != -1) {
                int newTableRow = jTable1.convertRowIndexToView(newModelRow);
                jTable1.setRowSelectionInterval(newTableRow, newTableRow);                
            } else {
                // Record was deleted, clear selection
                this.selectedRecordId = null;
                setUpDefaultDisplay();
            }
        }
    }
    
    private void setupTableColumnWidths(){
        TableColumnModel columnModel = jTable1.getColumnModel();

        // Column 0: Record ID (Previously Student ID, but it's the unique ID for the record) 
        columnModel.getColumn(0).setPreferredWidth(70); columnModel.getColumn(0).setMaxWidth(70); columnModel.getColumn(0).setMinWidth(70);
        // Column 1: Name 
        columnModel.getColumn(1).setPreferredWidth(200);
        // Column 2: Program 
        columnModel.getColumn(2).setPreferredWidth(70); columnModel.getColumn(2).setMaxWidth(70); columnModel.getColumn(2).setMinWidth(70);
        // Column 3: Date 
        columnModel.getColumn(3).setPreferredWidth(70); columnModel.getColumn(3).setMaxWidth(70); columnModel.getColumn(3).setMinWidth(70);
        // Column 4: Status 
        columnModel.getColumn(4).setPreferredWidth(50); columnModel.getColumn(4).setMaxWidth(70); columnModel.getColumn(4).setMinWidth(50);
    
        jTable1.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_LAST_COLUMN);
    }
    
    private void setUpRowSelectionListener(){
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = jTable1.getSelectedRow();
                //if row is selected
                if (selectedRow != -1) {
                    int modelRow = jTable1.convertRowIndexToModel(selectedRow);
                    // CRITICAL: Use getRecordId() from AttendanceTableModel
                    String recordId = this.tableModel.getRecordId(modelRow); 
                    // CRITICAL: Use getRecordDetails from controller
                    AttendanceRecord selectedRecord = controller.getRecordDetails(recordId); 
                    displaySelectedRecord(selectedRecord);
                }
            } else {
                // When selection is cleared
                if (jTable1.getSelectedRow() == -1 && this.selectedRecordId != null) {
                    setUpDefaultDisplay();
                    this.selectedRecordId = null;
                }
            }
        });         
    }
    
    private void displaySelectedRecord(AttendanceRecord record){
        // 1. Map fields from AttendanceRecord object to UI text areas
        this.jTextAreaname.setText(record.getStudentName()); // CRITICAL: Use getStudentName
        this.jTextAreaprogram.setText(record.getProgram());  
        this.jTextAreadate.setText(record.getDate());        
        this.jTextAreastatus.setText(record.getStatus());
        
        // CRITICAL: Store the unique ID for this record for updates/deletes
        this.selectedRecordId = record.getStudentId(); 
        
        // Make ALL fields visible for editing/viewing/update mode
        this.jLabeldate.setVisible(true);
        this.jTextAreadate.setVisible(true);
        this.jLabelprogram.setVisible(true);
        this.jTextAreaprogram.setVisible(true);
        this.jLabelstatus.setVisible(true);
        this.jTextAreastatus.setVisible(true);
        
        // enables the delete button and switches to update mode
        this.buttondelete.setEnabled(true);
        this.saveMode = "UPDATE";
        System.out.println("SaveMode:" + saveMode);
    }
    
    // CRITICAL: Renamed from addStudent/updateStudent to saveRecord to handle both modes
    private void saveRecord(){ 
        // Get ALL data from UI fields
        String name = this.jTextAreaname.getText().trim();
        String program = this.jTextAreaprogram.getText().trim(); 
        String date = this.jTextAreadate.getText().trim();
        String status = this.jTextAreastatus.getText().trim();
        
        boolean success = false;

        if (this.saveMode.equalsIgnoreCase("ADD")) {
            // Check required fields for ADD: Name, Program, and Date (Date defaults to today in model, but user might input)
            if (name.isEmpty() || program.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Program are required to record attendance.", "Add Record", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // CRITICAL: Call controller to handle adding a new record. Date is generated in model, so we only pass name/program here.
            controller.handleRecordAttendance(name, program, date.isEmpty() ? null : date); 
            success = true;
            JOptionPane.showMessageDialog(this, "Attendance Successfully Recorded", "Add Record", JOptionPane.INFORMATION_MESSAGE);
            
        } else if(this.saveMode.equalsIgnoreCase("UPDATE")){
            // Check required fields for UPDATE: All fields are required when modifying an existing record
            if (name.isEmpty() || program.isEmpty() || date.isEmpty() || status.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required for Update", "Update Record", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // CRITICAL: Call controller for UPDATE (passing ID, name, program, date, status)
            // Note: Update must include the date and status
            boolean res = controller.handleUpdateAttendance(this.selectedRecordId, name, program, date, status);
            
            if (res) {
                JOptionPane.showMessageDialog(this, "Attendance Successfully Updated", "Update Record", JOptionPane.INFORMATION_MESSAGE);
                success = true;
            } else {
                JOptionPane.showMessageDialog(this, "An error occurred while updating the record", "Update Record", JOptionPane.ERROR_MESSAGE);
            }
        }       
        
        // clear fields and return display to default if successful
        if (success) {
            this.jTable1.clearSelection();
            setUpDefaultDisplay();
            this.selectedRecordId = null;
        }       
    }
    
    // CRITICAL: Renamed from deleteStudent to deleteRecord
    private void deleteRecord(){
        if (this.selectedRecordId != null) {
            int confirmDeletion = JOptionPane.showConfirmDialog(
                        this, 
                        "Are you sure you want to delete this attendance record? This cannot be undone.",
                        "Confirm Record Deletion", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
            //if response is yes
            if (confirmDeletion == JOptionPane.YES_OPTION) {
                // CRITICAL: Use handleDeleteRecord from controller
                boolean success = controller.handleDeleteRecord(this.selectedRecordId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Attendance Record Successfully Deleted", "Record Deletion", JOptionPane.INFORMATION_MESSAGE);
                    //clear the display
                    this.jTable1.clearSelection();
                    setUpDefaultDisplay();
                    this.selectedRecordId = null;
                } else { //error message if deletion failed
                    JOptionPane.showMessageDialog(this, "An error occurred while deleting the record", "Record Deletion", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabelname = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextAreaname = new javax.swing.JTextArea();
        jLabeldate = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextAreadate = new javax.swing.JTextArea();
        jLabelprogram = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextAreaprogram = new javax.swing.JTextArea();
        jLabelstatus = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTextAreastatus = new javax.swing.JTextArea();
        buttonsave = new java.awt.Button();
        buttondelete = new java.awt.Button();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(700, 500));

        jPanel1.setBackground(new java.awt.Color(255, 255, 204));
        jPanel1.setForeground(new java.awt.Color(255, 255, 204));

        jLabel1.setBackground(new java.awt.Color(0, 204, 0));
        jLabel1.setFont(new java.awt.Font("SimSun", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 204, 51));
        jLabel1.setText("Student Attendance ");

        jLabelname.setText("Name");

        jTextAreaname.setColumns(20);
        jTextAreaname.setRows(5);
        jScrollPane1.setViewportView(jTextAreaname);

        jLabeldate.setText("Date");

        jTextAreadate.setColumns(20);
        jTextAreadate.setRows(5);
        jTextAreadate.setText("\n");
        jScrollPane2.setViewportView(jTextAreadate);

        jLabelprogram.setText("Program");

        jTextAreaprogram.setColumns(20);
        jTextAreaprogram.setRows(5);
        jScrollPane3.setViewportView(jTextAreaprogram);

        jLabelstatus.setText("Status");

        jTextAreastatus.setColumns(20);
        jTextAreastatus.setRows(5);
        jScrollPane4.setViewportView(jTextAreastatus);

        buttonsave.setLabel("SAVE");
        buttonsave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonsaveActionPerformed(evt);
            }
        });

        buttondelete.setLabel("DELETE");
        buttondelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttondeleteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabelname)
                    .addComponent(jLabeldate)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 298, Short.MAX_VALUE)
                    .addComponent(jLabelprogram)
                    .addComponent(jLabelstatus)
                    .addComponent(jScrollPane4))
                .addGap(22, 22, 22))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(198, 198, 198)
                .addComponent(buttonsave, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(86, 86, 86)
                .addComponent(buttondelete, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabelname)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabelprogram)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabeldate)
                    .addComponent(jLabelstatus))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(buttonsave, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(buttondelete, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Student ID", "Name", "Program", "Date", "Status"
            }
        ));
        jTable1.setPreferredSize(new java.awt.Dimension(300, 200));
        jScrollPane5.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 653, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(248, 248, 248)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(45, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 62, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void buttondeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttondeleteActionPerformed
       
        System.out.println("Delete is clicked!");
        deleteRecord();
    }//GEN-LAST:event_buttondeleteActionPerformed

    private void buttonsaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonsaveActionPerformed
    System.out.println("Save is clicked!"); 
    saveRecord();
     }//GEN-LAST:event_buttonsaveActionPerformed

    
   
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private java.awt.Button buttondelete;
    private java.awt.Button buttonsave;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabeldate;
    private javax.swing.JLabel jLabelname;
    private javax.swing.JLabel jLabelprogram;
    private javax.swing.JLabel jLabelstatus;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextArea jTextAreadate;
    private javax.swing.JTextArea jTextAreaname;
    private javax.swing.JTextArea jTextAreaprogram;
    private javax.swing.JTextArea jTextAreastatus;
    // End of variables declaration//GEN-END:variables
}

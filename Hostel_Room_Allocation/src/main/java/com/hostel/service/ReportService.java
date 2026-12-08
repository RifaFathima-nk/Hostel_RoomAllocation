package com.hostel.service;

import com.hostel.dao.AllocationDAO;
import com.hostel.model.Allocation;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ReportService {

    private final AllocationDAO allocationDAO = new AllocationDAO();

    public boolean generateAllocationReport(String filePath) {
        List<Allocation> allocations = allocationDAO.getAllAllocations();
        File file = new File(filePath);
        
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("====================================================\n");
            writer.write("           HOSTEL ROOM ALLOCATION REPORT            \n");
            writer.write("====================================================\n");
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            writer.write("Generated on: " + sdf.format(new Date()) + "\n\n");
            
            writer.write(String.format("%-15s %-15s %-15s %-20s\n", "Allocation ID", "Student ID", "Room No", "Date"));
            writer.write("------------------------------------------------------------------\n");
            
            for (Allocation alloc : allocations) {
                writer.write(String.format("%-15d %-15d %-15s %-20s\n", 
                        alloc.getAllocationId(), 
                        alloc.getStudentId(), 
                        alloc.getRoomNo(), 
                        sdf.format(alloc.getAllocationDate())));
            }
            
            writer.write("------------------------------------------------------------------\n");
            writer.write("Total Allocations: " + allocations.size() + "\n");
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}

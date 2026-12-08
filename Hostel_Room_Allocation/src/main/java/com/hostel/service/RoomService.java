package com.hostel.service;

import com.hostel.dao.AllocationDAO;
import com.hostel.dao.RequestDAO;
import com.hostel.dao.RoomDAO;
import com.hostel.model.Request;
import com.hostel.model.Room;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class RoomService {

    private final RoomDAO roomDAO = new RoomDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final AllocationDAO allocationDAO = new AllocationDAO();
    
    // Using a single thread executor to process allocations one by one safely
    private final ExecutorService allocationExecutor = Executors.newSingleThreadExecutor();

    public void processAllocation(Request request, String targetRoomNo, String adminMessage, Consumer<Boolean> callback) {
        allocationExecutor.submit(() -> {
            try {
                // Simulate some processing time
                Thread.sleep(1000);

                // Check for available room of preferred type
                List<Room> rooms = roomDAO.getAllRooms();
                Room targetRoom = null;
                for (Room room : rooms) {
                    if (room.getRoomNo().equalsIgnoreCase(targetRoomNo) && "AVAILABLE".equals(room.getStatus())) {
                        targetRoom = room;
                        break;
                    }
                }

                if (targetRoom != null) {
                    // Update occupancy
                    int newOccupancy = targetRoom.getOccupancy() + 1;
                    boolean roomUpdated = roomDAO.updateRoomOccupancy(targetRoom.getRoomNo(), newOccupancy);

                    if (roomUpdated) {
                        // Create allocation
                        boolean allocationCreated = allocationDAO.createAllocation(request.getStudentId(), targetRoom.getRoomNo());
                        if (allocationCreated) {
                            // Update request status
                            requestDAO.updateRequestStatus(request.getRequestId(), "APPROVED", adminMessage);
                            if (callback != null) callback.accept(true);
                            return;
                        }
                    }
                }
                
                // If no room available or error occurred
                requestDAO.updateRequestStatus(request.getRequestId(), "REJECTED", adminMessage);
                if (callback != null) callback.accept(false);

            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) callback.accept(false);
            }
        });
    }

    public void shutdown() {
        allocationExecutor.shutdown();
    }
}

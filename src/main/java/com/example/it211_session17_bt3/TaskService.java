package com.example.it211_session17_bt3;

import org.springframework.stereotype.Service;
import java.util.UUID;

@Service("taskService")
public class TaskService {

    public boolean isTaskOwner(UUID taskId, String username) {
        // Giả định logic kiểm tra xem người dùng có phải là chủ sở hữu của task không
        return true;
    }

    public String getTaskCreator(UUID taskId) {
        // Giả định logic lấy ra tên người dùng đã tạo task
        return "some_username";
    }
}

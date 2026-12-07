package com.example.TaskManagement.dto;

import java.util.List;

public class TaskSearchResponseDTO {

    private String message;
    private int status;
    private List<TaskResponseDTO> data;

    public TaskSearchResponseDTO() {
    }

    public TaskSearchResponseDTO(
            String message,
            int status,
            List<TaskResponseDTO> data) {

        this.message = message;
        this.status = status;
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public List<TaskResponseDTO> getData() {
        return data;
    }

    public void setData(List<TaskResponseDTO> data) {
        this.data = data;
    }
}
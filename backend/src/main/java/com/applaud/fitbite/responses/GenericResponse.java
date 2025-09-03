package com.applaud.fitbite.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;


// Generic response class for consistent JSON response format
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GenericResponse implements Serializable {
    private boolean success;
    private String message;
    private Object data;

    // Private constructor for immutability
    public GenericResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static GenericResponse success(String message, Object data) {
        return new GenericResponse(true, message, data);
    }

    public static GenericResponse error(String message) {
        return new GenericResponse(false, message, null);
    }
    public boolean isSuccess() {
        return success;
    }
    public String getMessage() {
        return message;
    }
    public Object getData() {
        return data;
    }
}
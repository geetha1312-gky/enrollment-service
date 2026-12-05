package com.example.enrollmentservice;

public class CourseServiceUnavailableException extends RuntimeException {

    public CourseServiceUnavailableException(String message) {
        super(message);
    }
}
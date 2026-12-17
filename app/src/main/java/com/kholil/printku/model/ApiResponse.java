package com.kholil.printku.model;

public class ApiResponse<T> {
    public boolean success;
    public String message;
    public T data;
}
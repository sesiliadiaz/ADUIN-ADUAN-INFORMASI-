/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.model;

/**
 *
 * @author zerli
 */
import java.time.LocalDateTime;

public class Response {

    private int id;
    private String message;
    private LocalDateTime responseDate;

    public Response(int id, String message) {
        this.id = id;
        this.message = message;
        this.responseDate = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getResponseDate() {
        return responseDate;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
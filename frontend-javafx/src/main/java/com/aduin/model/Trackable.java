/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.aduin.model;

/**
 *
 * @author zerli
 */
import java.util.List;

public interface Trackable {

    ComplaintStatus getStatus();

    List<StatusHistory> getHistory();
}

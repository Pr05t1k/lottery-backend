package com.lottery.model;

public class Ticket {
    public int id;
    public int drawId;
    public String combination;
    public Status status;
    
    public enum Status {
        PENDING, WIN, LOSE
    }
}
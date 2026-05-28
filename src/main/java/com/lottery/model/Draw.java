package com.lottery.model;

import java.time.LocalDateTime;

public class Draw {
    public int id;
    public DrawStatus status;
    public String winningCombination;
    public LocalDateTime createdAt;
}
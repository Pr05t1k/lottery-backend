package com.lottery.service;

import com.lottery.model.*;
import com.lottery.repository.LotteryRepository;
import com.lottery.exception.LotteryException;
import com.lottery.util.CombinationGenerator;
import java.util.List;

public class LotteryService {
    private final LotteryRepository repository;

    public LotteryService(LotteryRepository repository) {
        this.repository = repository;
    }

    public Draw createDraw() {
        return repository.createDraw();
    }

    public List<Draw> getActiveDraws() {
        return repository.getActiveDraws();
    }

    public Ticket buyTicket(int drawId, String combination) {
        Draw draw = repository.getActiveDraws().stream()
                .filter(d -> d.id == drawId)
                .findFirst()
                .orElse(null);
        if (draw == null) {
            throw new LotteryException("Draw not active or doesn't exist");
        }
        return repository.createTicket(drawId, combination);
    }

    public Draw completeDraw(int drawId) {
        String winning = CombinationGenerator.generate();
        Draw updated = repository.completeDraw(drawId, winning);
        if (updated == null) {
            throw new LotteryException("Draw not found or already completed");
        }
        repository.updateTicketStatuses(drawId, winning);
        return updated;
    }

    public Ticket getTicketResult(int ticketId) {
        Ticket ticket = repository.getTicket(ticketId);
        if (ticket == null) {
            throw new LotteryException("Ticket not found");
        }
        return ticket;
    }
}
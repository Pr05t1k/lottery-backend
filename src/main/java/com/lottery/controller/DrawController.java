package com.lottery.controller;

import com.lottery.model.*;
import com.lottery.service.LotteryService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import java.util.Map;

public class DrawController {
    private final LotteryService service;

    public DrawController(LotteryService service) {
        this.service = service;
    }

    public void register(Javalin app) {
        app.post("/draws", this::createDraw);
        app.get("/draws", ctx -> ctx.json(service.getActiveDraws()));
        app.post("/draws/{id}/tickets", this::createTicket);
        app.post("/draws/{id}/complete", this::completeDraw);
        app.get("/tickets/{id}", this::getTicket);
    }

    private void createDraw(Context ctx) {
        ctx.json(service.createDraw());
    }

    private void createTicket(Context ctx) {
        int drawId = Integer.parseInt(ctx.pathParam("id"));
        Map<String, String> body = ctx.bodyAsClass(Map.class);
        String combination = body.get("combination");
        
        if (combination == null || !combination.matches("\\d+-\\d+-\\d+-\\d+-\\d+")) {
            ctx.status(400).json(Map.of("error", "Invalid combination format. Expected: num-num-num-num-num"));
            return;
        }
        
        ctx.json(service.buyTicket(drawId, combination));
    }

    private void completeDraw(Context ctx) {
        int drawId = Integer.parseInt(ctx.pathParam("id"));
        ctx.json(service.completeDraw(drawId));
    }

    private void getTicket(Context ctx) {
        int ticketId = Integer.parseInt(ctx.pathParam("id"));
        ctx.json(service.getTicketResult(ticketId));
    }
}
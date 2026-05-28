package com.lottery;

import com.lottery.controller.DrawController;
import com.lottery.repository.LotteryRepository;
import com.lottery.service.LotteryService;
import com.lottery.exception.LotteryException;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.Map;

public class Application {
    public static void main(String[] args) {
        // Настраиваем Jackson для поддержки LocalDateTime
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        LotteryRepository repository = new LotteryRepository();
        LotteryService service = new LotteryService(repository);
        DrawController controller = new DrawController(service);

        Javalin app = Javalin.create(config -> {
            config.showJavalinBanner = false;
            config.jsonMapper(new io.javalin.json.JavalinJackson(objectMapper));
        }).start(8080);

        app.exception(LotteryException.class, (e, ctx) -> {
            ctx.status(HttpStatus.BAD_REQUEST).json(Map.of("error", e.getMessage()));
        });

        app.exception(Exception.class, (e, ctx) -> {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).json(Map.of("error", "Internal server error: " + e.getMessage()));
        });

        controller.register(app);
        System.out.println("🎰 Lottery backend started on http://localhost:8080");
        System.out.println("📋 API endpoints:");
        System.out.println("   POST   /draws");
        System.out.println("   GET    /draws");
        System.out.println("   POST   /draws/{id}/tickets");
        System.out.println("   POST   /draws/{id}/complete");
        System.out.println("   GET    /tickets/{id}");
    }
}
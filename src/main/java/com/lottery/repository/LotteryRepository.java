package com.lottery.repository;

import com.lottery.model.*;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LotteryRepository {
    private final HikariDataSource dataSource;

    public LotteryRepository() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/lottery"));
        config.setUsername(System.getenv().getOrDefault("DB_USER", "postgres"));
        config.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "postgres"));
        dataSource = new HikariDataSource(config);
        initTables();
    }

    private void initTables() {
        try (Statement stmt = dataSource.getConnection().createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS draws (" +
                    "id SERIAL PRIMARY KEY, status VARCHAR(20) DEFAULT 'ACTIVE', " +
                    "winning_combination VARCHAR(100), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            stmt.execute("CREATE TABLE IF NOT EXISTS tickets (" +
                    "id SERIAL PRIMARY KEY, draw_id INTEGER REFERENCES draws(id), " +
                    "combination VARCHAR(100) NOT NULL, status VARCHAR(20) DEFAULT 'PENDING', " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_tickets_draw_id ON tickets(draw_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_draws_status ON draws(status)");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    public Draw createDraw() {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(
                "INSERT INTO draws (status) VALUES ('ACTIVE') RETURNING id, status, winning_combination, created_at")) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapDraw(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public List<Draw> getActiveDraws() {
        List<Draw> list = new ArrayList<>();
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(
                "SELECT id, status, winning_combination, created_at FROM draws WHERE status = 'ACTIVE'")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapDraw(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Ticket createTicket(int drawId, String combination) {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(
                "INSERT INTO tickets (draw_id, combination, status) VALUES (?, ?, 'PENDING') RETURNING id, draw_id, combination, status")) {
            ps.setInt(1, drawId);
            ps.setString(2, combination);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapTicket(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public Draw completeDraw(int drawId, String winningCombination) {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(
                "UPDATE draws SET status = 'COMPLETED', winning_combination = ? WHERE id = ? AND status = 'ACTIVE' RETURNING *")) {
            ps.setString(1, winningCombination);
            ps.setInt(2, drawId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapDraw(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public void updateTicketStatuses(int drawId, String winningCombination) {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(
                "UPDATE tickets SET status = CASE WHEN combination = ? THEN 'WIN' ELSE 'LOSE' END WHERE draw_id = ?")) {
            ps.setString(1, winningCombination);
            ps.setInt(2, drawId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Ticket getTicket(int ticketId) {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(
                "SELECT id, draw_id, combination, status FROM tickets WHERE id = ?")) {
            ps.setInt(1, ticketId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapTicket(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private Draw mapDraw(ResultSet rs) throws SQLException {
        Draw d = new Draw();
        d.id = rs.getInt("id");
        d.status = DrawStatus.valueOf(rs.getString("status"));
        d.winningCombination = rs.getString("winning_combination");
        d.createdAt = rs.getTimestamp("created_at").toLocalDateTime();
        return d;
    }

    private Ticket mapTicket(ResultSet rs) throws SQLException {
        Ticket t = new Ticket();
        t.id = rs.getInt("id");
        t.drawId = rs.getInt("draw_id");
        t.combination = rs.getString("combination");
        t.status = Ticket.Status.valueOf(rs.getString("status"));
        return t;
    }
}
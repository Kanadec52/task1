package ru.university.goncharov.repository;

import ru.university.goncharov.model.Birthday;
import ru.university.goncharov.model.Event;
import ru.university.goncharov.model.Meeting;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TodoRepositoryH2Impl implements TodoRepository {

    private final String url;
    private final String user;
    private final String password;


    public TodoRepositoryH2Impl() {
        this("jdbc:h2:file:./data/events_db", "sa", "");
    }


    public TodoRepositoryH2Impl(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        initTable();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void initTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS events (
                    id VARCHAR(36) PRIMARY KEY,
                    type VARCHAR(10) NOT NULL,
                    event_date DATE NOT NULL,
                    description VARCHAR(500),
                    name VARCHAR(36),
                    time_birth TIME,
                    gift VARCHAR(64),
                    interlocutor VARCHAR(64),
                    start_time TIME
                );
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка инициализации таблицы H2", e);
        }
    }

    @Override
    public List<Event> getAll() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                events.add(mapRowToEvent(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка событий", e);
        }
        return events;
    }

    @Override
    public Event addEvent(Event event) {
        if (event instanceof Birthday birthday) {
            return addBirthday(birthday);
        } else if (event instanceof Meeting meeting) {
            return addMeeting(meeting);
        }
        throw new IllegalArgumentException("Неизвестный тип события: " + event.getClass().getName());
    }

    @Override
    public Birthday addBirthday(Birthday birthday) {
        String sql = """
                INSERT INTO events (id, type, event_date, description, name, time_birth, gift)
                VALUES (?, 'BIRTHDAY', ?, ?, ?, ?, ?)
                """;
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, birthday.getId());
            pstmt.setDate(2, Date.valueOf(birthday.getDate()));
            pstmt.setString(3, birthday.getDescription());
            pstmt.setString(4, birthday.getName());
            pstmt.setTime(5, birthday.getTime() != null ? Time.valueOf(birthday.getTime()) : null);
            pstmt.setString(6, birthday.getGift());

            pstmt.executeUpdate();
            return birthday;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при добавлении дня рождения", e);
        }
    }

    @Override
    public Meeting addMeeting(Meeting meeting) {
        String sql = """
                INSERT INTO events (id, type, event_date, description, interlocutor, start_time)
                VALUES (?, 'MEETING', ?, ?, ?, ?)
                """;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, meeting.getId());
            pstmt.setDate(2, Date.valueOf(meeting.getDate()));
            pstmt.setString(3, meeting.getDescription());
            pstmt.setString(4, meeting.getInterlocutor());
            pstmt.setTime(5, meeting.getStartTime() != null ? Time.valueOf(meeting.getStartTime()) : null);

            pstmt.executeUpdate();
            return meeting;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при добавлении встречи", e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении события", e);
        }
    }




    private Event mapRowToEvent(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String type = rs.getString("type");
        LocalDate date = rs.getDate("event_date").toLocalDate();
        String description = rs.getString("description");

        if ("BIRTHDAY".equals(type)) {
            String name = rs.getString("name");
            Time sqlTime = rs.getTime("time_birth");
            LocalTime timeBirth = (sqlTime != null) ? sqlTime.toLocalTime() : null;
            String gift = rs.getString("gift");

            Birthday birthday = new Birthday(date, description, name, timeBirth, gift);
            birthday.setId(id);
            return birthday;
        } else {
            String interlocutor = rs.getString("interlocutor");
            Time sqlTime = rs.getTime("start_time");
            LocalTime startTime = (sqlTime != null) ? sqlTime.toLocalTime() : null;

            Meeting meeting = new Meeting(date, description, interlocutor, startTime);
            meeting.setId(id);
            return meeting;
        }
    }
}
package ru.university.goncharov.repository;


import org.springframework.stereotype.Repository;
import ru.university.goncharov.model.Birthday;
import ru.university.goncharov.model.Event;
import ru.university.goncharov.model.Meeting;


import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TodoRepositoryH2Impl implements TodoRepository {

    private String url = "jdbc:h2:file:./data/events_db";
    private String user = "sa";
    private String password = "";

    public TodoRepositoryH2Impl() {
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
    public List<Event>  getAll(){
        List<Event> events = new ArrayList<>();
        String sql = """
                SELECT * FROM events
            """;
        try (Connection conn = getConnection();
            Statement stmt = conn.createStatement()) {
            ResultSet res = stmt.executeQuery(sql);

            while (res.next()) {
                String id = res.getString("id");
                String type = res.getString("type");
                LocalDate date = res.getDate("event_date").toLocalDate();
                String description = res.getString("description");

                if ("BIRTHDAY".equals(type)) {
                    String name = res.getString("name");
                    Time sqlTime = res.getTime("time_birth");
                    LocalTime timeBirth;
                    if (sqlTime != null) {
                        timeBirth = sqlTime.toLocalTime();
                    }else {
                        timeBirth = null;
                    }
                    String gift = res.getString("gift");

                    Birthday birthday = new Birthday(date, description, name, timeBirth, gift);
                    birthday.setId(id);
                    events.add(birthday);
                } else {
                    String interlocutor = res.getString("interlocutor");
                    Time sqlTime = res.getTime("start_time");
                    LocalTime startTime;
                    if (sqlTime != null) {
                        startTime = sqlTime.toLocalTime();
                    }else{
                        startTime = null;
                    }

                    Meeting meeting = new Meeting(date, description, interlocutor, startTime);
                    meeting.setId(id);
                    events.add(meeting);
                }
            }

        }catch (SQLException e) {
            throw new RuntimeException("Ошибка получения событий", e);
        }
        return events;
    }

    @Override
    public Birthday addBirthday(Birthday birthday) {
        String sql = """
                INSERT INTO events (id, type, event_date, description, name, time_birth, gift)
                VALUES (?, 'BIRTHDAY', ?, ?, ?, ?,?)                
                """;
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, birthday.getId());
            pstmt.setDate(2, Date.valueOf(birthday.getDate()));
            pstmt.setString(3, birthday.getDescription());
            pstmt.setString(4, birthday.getName());
            pstmt.setTime(5, Time.valueOf(birthday.getTime()));
            pstmt.setString(6, birthday.getGift());

            pstmt.executeUpdate();
            return birthday;

        }catch (SQLException e) {
            throw new RuntimeException("Ошибка получения события - день рождения", e);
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
            pstmt.setTime(5, Time.valueOf(meeting.getStartTime()));


            pstmt.executeUpdate();
            return meeting;

        }catch (SQLException e) {
            throw new RuntimeException("Ошибка получения события - важная встреча", e);
        }
    }
    public Optional<Event> getById(String id) {
        String sql = """
                SELECT * FROM events WHERE id = ?;
                
        """;
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, id);
            ResultSet res = pstmt.executeQuery();

            if (res.next()) {
                String type = res.getString("type");
                LocalDate date = res.getDate("event_date").toLocalDate();
                String description = res.getString("description");

                if ("BIRTHDAY".equals(type)) {
                    String name = res.getString("name");
                    Time sqlTime = res.getTime("time_birth");
                    LocalTime timeBirth;
                    if (sqlTime != null) {
                        timeBirth = sqlTime.toLocalTime();
                    } else {
                        timeBirth = null;
                    }
                    String gift = res.getString("gift");

                    Birthday birthday = new Birthday(date, description, name, timeBirth, gift);
                    birthday.setId(id);
                    return Optional.of(birthday);
                } else {
                    String interlocutor = res.getString("interlocutor");
                    Time sqlTime = res.getTime("start_time");
                    LocalTime startTime;
                    if (sqlTime != null) {
                        startTime = sqlTime.toLocalTime();
                    } else {
                        startTime = null;
                    }

                    Meeting meeting = new Meeting(date, description, interlocutor, startTime);
                    meeting.setId(id);
                    return Optional.of(meeting);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения событий", e);
        }
        return Optional.empty();
    }


    public boolean deleteById(String id) {
        String sql = """
                DELETE FROM events WHERE id = ?;
        """;
        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
                pstmt.setString(1, id);
                pstmt.executeUpdate();
            }catch (SQLException e) {
            throw new RuntimeException("не удалось удлаить событие по заданному id", e);

        }
        return true;
    }

    @Override
    public  Event addEvent(Event event){
        if (event instanceof Birthday birthday){
            return addBirthday(birthday);
        }else  if (event instanceof Meeting meeting){
            return addMeeting(meeting);
        }
        throw new IllegalArgumentException("Неизвестный тип события");
    }

    @Override
    public Event update(String id, Event event) {
        String sql = """
                UPDATE events
                SET type = ?,
                    event_date = ?,
                    description = ?,
                    name = ?,
                    time_birth = ?,
                    gift = ?,
                    interlocutor = ?,
                    start_time = ?
                    WHERE id = ?; 
                    
                
        """;
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(2, Date.valueOf(event.getDate()));
            pstmt.setString(3, event.getDescription());
            pstmt.setString(9, id);

            if (event instanceof Birthday birthday){
                pstmt.setString(1,"BIRTHDAY");
                pstmt.setString(4, birthday.getName());
                pstmt.setTime(5, Time.valueOf(birthday.getTime()));
                pstmt.setString(6, birthday.getGift());

                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.TIME);

            }else if (event instanceof Meeting meeting){
                pstmt.setString(1, "MEETING");
                pstmt.setNull(4, Types.VARCHAR);
                pstmt.setNull(5, Types.TIME);
                pstmt.setNull(6, Types.VARCHAR);
                pstmt.setString(7, meeting.getInterlocutor());
                pstmt.setTime(8, Time.valueOf(meeting.getStartTime()));

            }else{
                throw new IllegalArgumentException("неизветсный тип события");
            }
            pstmt.executeUpdate();
            event.setId(id);
            return event;
        }catch (SQLException e) {
            throw new RuntimeException("Не удалось обновить событие", e);
        }
    }
}
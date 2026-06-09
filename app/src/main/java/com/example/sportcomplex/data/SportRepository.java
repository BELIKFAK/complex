package com.example.sportcomplex.data;

import android.content.Context;

import com.example.sportcomplex.model.AttendanceRecord;
import com.example.sportcomplex.model.Client;
import com.example.sportcomplex.model.DashboardStats;
import com.example.sportcomplex.model.OptionItem;
import com.example.sportcomplex.model.ReportSummary;
import com.example.sportcomplex.model.ScheduleRecord;
import com.example.sportcomplex.model.SportSection;
import com.example.sportcomplex.model.SubscriptionRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SportRepository {
    private static final String DB_URL = "jdbc:mysql://10.0.2.2:3306/sportcomplex"
            + "?useUnicode=true&characterEncoding=UTF-8"
            + "&useSSL=false&serverTimezone=UTC&connectTimeout=5000&socketTimeout=5000";
    private static final String DB_USER = "sport";
    private static final String DB_PASSWORD = "sportpass";

    public SportRepository(Context context) {
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Не найден MySQL JDBC драйвер", exception);
        }
    }

    public DashboardStats dashboard() throws Exception {
        try (Connection connection = open()) {
            return new DashboardStats(
                    intValue(connection, "SELECT COUNT(*) FROM subscriptions WHERE status = 'active'"),
                    intValue(connection, "SELECT COUNT(*) FROM training_sessions WHERE DATE(start_at) = CURDATE()"),
                    intValue(connection, "SELECT COUNT(*) FROM attendance"),
                    doubleValue(connection, "SELECT COALESCE(SUM(CASE WHEN payment_type = 'sale' THEN amount ELSE -amount END), 0) FROM payments")
            );
        }
    }

public List<Client> clients() throws Exception {
        List<Client> result = new ArrayList<>();
        String sql = "SELECT client_id, full_name, phone, DATE_FORMAT(registration_date, '%Y-%m-%d'), status "
                + "FROM clients ORDER BY client_id DESC";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet cursor = statement.executeQuery()) {
            while (cursor.next()) {
                result.add(new Client(
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5)
                ));
            }
        }
        return result;
    }

    public void addClient(String fullName, String phone, String registrationDate, String status) throws Exception {
        String sql = "INSERT INTO clients (full_name, phone, registration_date, status) VALUES (?, ?, ?, ?)";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, phone);
            statement.setDate(3, date(registrationDate));
            statement.setString(4, status);
            statement.executeUpdate();
        }
    }

    public List<SportSection> sections() throws Exception {
        List<SportSection> result = new ArrayList<>();
        String sql = "SELECT section_id, title, sport_type, level, capacity FROM sport_sections ORDER BY section_id DESC";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet cursor = statement.executeQuery()) {
            while (cursor.next()) {
                result.add(new SportSection(
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getInt(5)
                ));
            }
        }
        return result;
    }

    public void addSection(String title, String sportType, String level, String capacity) throws Exception {
        String sql = "INSERT INTO sport_sections (title, sport_type, level, capacity) VALUES (?, ?, ?, ?)";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setString(2, sportType);
            statement.setString(3, level);
            statement.setInt(4, positiveInt(capacity, "вместимость"));
            statement.executeUpdate();
        }
    }

    public List<OptionItem> plans() throws Exception {
        return options("SELECT plan_id, CONCAT(title, ' - ', price, ' руб.') FROM subscription_plans ORDER BY plan_id");
    }

    public List<OptionItem> trainers() throws Exception {
        return options("SELECT trainer_id, full_name FROM trainers ORDER BY trainer_id");
    }

    public List<OptionItem> halls() throws Exception {
        return options("SELECT hall_id, CONCAT(title, ' (', capacity, ' мест)') FROM halls ORDER BY hall_id");
    }

    public List<SubscriptionRecord> subscriptions() throws Exception {
        List<SubscriptionRecord> result = new ArrayList<>();
        String sql = "SELECT s.subscription_id, c.full_name, ss.title, p.title, "
                + "DATE_FORMAT(s.valid_from, '%Y-%m-%d'), DATE_FORMAT(s.valid_to, '%Y-%m-%d'), "
                + "s.remaining_visits, s.status "
                + "FROM subscriptions s "
                + "JOIN clients c ON c.client_id = s.client_id "
                + "JOIN sport_sections ss ON ss.section_id = s.section_id "
                + "JOIN subscription_plans p ON p.plan_id = s.plan_id "
                + "WHERE s.status = 'active' "
                + "ORDER BY s.subscription_id DESC";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet cursor = statement.executeQuery()) {
            while (cursor.next()) {
                result.add(new SubscriptionRecord(
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getInt(7),
                        cursor.getString(8)
                ));
            }
        }
        return result;
    }

    public void addSubscription(int clientId, int sectionId, int planId,
                                String validFrom, String validTo, String visits) throws Exception {
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            try {
                int visitsCount = positiveInt(visits, "количество посещений");
                double price = doubleValue(connection, "SELECT price FROM subscription_plans WHERE plan_id = ?", planId);

                long subscriptionId;
                String subscriptionSql = "INSERT INTO subscriptions "
                        + "(client_id, section_id, plan_id, valid_from, valid_to, visits_total, remaining_visits) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(subscriptionSql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setInt(1, clientId);
                    statement.setInt(2, sectionId);
                    statement.setInt(3, planId);
                    statement.setDate(4, date(validFrom));
                    statement.setDate(5, date(validTo));
                    statement.setInt(6, visitsCount);
                    statement.setInt(7, visitsCount);
                    statement.executeUpdate();
                    subscriptionId = generatedId(statement);
                }

                String paymentSql = "INSERT INTO payments (subscription_id, client_id, payment_type, amount) VALUES (?, ?, 'sale', ?)";
                try (PreparedStatement payment = connection.prepareStatement(paymentSql)) {
                    payment.setLong(1, subscriptionId);
                    payment.setInt(2, clientId);
                    payment.setDouble(3, price);
                    payment.executeUpdate();
                }

                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public List<ScheduleRecord> schedule() throws Exception {
        List<ScheduleRecord> result = new ArrayList<>();
        String sql = "SELECT ts.session_id, ss.title, tr.full_name, h.title, "
                + "DATE_FORMAT(ts.start_at, '%Y-%m-%d %H:%i'), ts.duration_minutes, ts.max_places, "
                + "COUNT(a.attendance_id) "
                + "FROM training_sessions ts "
                + "JOIN sport_sections ss ON ss.section_id = ts.section_id "
                + "JOIN trainers tr ON tr.trainer_id = ts.trainer_id "
                + "JOIN halls h ON h.hall_id = ts.hall_id "
                + "LEFT JOIN attendance a ON a.session_id = ts.session_id "
                + "GROUP BY ts.session_id, ss.title, tr.full_name, h.title, ts.start_at, ts.duration_minutes, ts.max_places "
                + "ORDER BY ts.start_at DESC";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet cursor = statement.executeQuery()) {
            while (cursor.next()) {
                result.add(new ScheduleRecord(
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getInt(6),
                        cursor.getInt(7),
                        cursor.getInt(8)
                ));
            }
        }
        return result;
    }

    public void addSession(int sectionId, int trainerId, int hallId, String date, String time,
                           String duration, String places) throws Exception {
        int durationMinutes = positiveInt(duration, "длительность");
        int maxPlaces = positiveInt(places, "количество мест");
        Timestamp startAt = timestamp(date, time);
        Timestamp endAt = plusMinutes(startAt, durationMinutes);

        try (Connection connection = open()) {
            if (hasConflict(connection, "trainer_id", trainerId, startAt, endAt)) {
                throw new IllegalArgumentException("Тренер уже назначен на занятие в это время");
            }
            if (hasConflict(connection, "hall_id", hallId, startAt, endAt)) {
                throw new IllegalArgumentException("Зал уже занят в это время");
            }
            int trainerLimit = intValue(connection, "SELECT max_sessions_day FROM trainers WHERE trainer_id = ?", trainerId);
            int dayLoad = intValue(connection,
                    "SELECT COUNT(*) FROM training_sessions WHERE trainer_id = ? AND DATE(start_at) = ?",
                    trainerId, date(date));
            if (trainerLimit > 0 && dayLoad >= trainerLimit) {
                throw new IllegalArgumentException("У тренера превышена дневная нагрузка");
            }

            String sql = "INSERT INTO training_sessions "
                    + "(section_id, trainer_id, hall_id, start_at, duration_minutes, max_places) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, sectionId);
                statement.setInt(2, trainerId);
                statement.setInt(3, hallId);
                statement.setTimestamp(4, startAt);
                statement.setInt(5, durationMinutes);
                statement.setInt(6, maxPlaces);
                statement.executeUpdate();
            }
        }
    }

    public List<AttendanceRecord> attendance() throws Exception {
        List<AttendanceRecord> result = new ArrayList<>();
        String sql = "SELECT c.full_name, ss.title, DATE_FORMAT(ts.start_at, '%Y-%m-%d %H:%i'), "
                + "DATE_FORMAT(a.marked_at, '%Y-%m-%d %H:%i') "
                + "FROM attendance a "
                + "JOIN clients c ON c.client_id = a.client_id "
                + "JOIN training_sessions ts ON ts.session_id = a.session_id "
                + "JOIN sport_sections ss ON ss.section_id = ts.section_id "
                + "ORDER BY a.marked_at DESC";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet cursor = statement.executeQuery()) {
            while (cursor.next()) {
                result.add(new AttendanceRecord(
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4)
                ));
            }
        }
        return result;
    }

    public void markAttendance(int sessionId, int subscriptionId) throws Exception {
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            try {
                int subscriptionSection = intValue(connection,
                        "SELECT section_id FROM subscriptions WHERE subscription_id = ? AND status = 'active'",
                        subscriptionId);
                int clientId = intValue(connection,
                        "SELECT client_id FROM subscriptions WHERE subscription_id = ?",
                        subscriptionId);
                int remaining = intValue(connection,
                        "SELECT remaining_visits FROM subscriptions WHERE subscription_id = ?",
                        subscriptionId);
                int sessionSection = intValue(connection,
                        "SELECT section_id FROM training_sessions WHERE session_id = ?",
                        sessionId);

                if (subscriptionSection == 0 || clientId == 0) {
                    throw new IllegalArgumentException("Абонемент не найден");
                }
                if (sessionSection == 0) {
                    throw new IllegalArgumentException("Тренировка не найдена");
                }
                if (subscriptionSection != sessionSection) {
                    throw new IllegalArgumentException("Абонемент относится к другой секции");
                }
                if (remaining <= 0) {
                    throw new IllegalArgumentException("По абонементу не осталось посещений");
                }
                if (intValue(connection,
                        "SELECT COUNT(*) FROM attendance WHERE session_id = ? AND subscription_id = ?",
                        sessionId, subscriptionId) > 0) {
                    throw new IllegalArgumentException("Посещение уже отмечено");
                }

                int maxPlaces = intValue(connection, "SELECT max_places FROM training_sessions WHERE session_id = ?", sessionId);
                int usedPlaces = intValue(connection, "SELECT COUNT(*) FROM attendance WHERE session_id = ?", sessionId);
                if (usedPlaces >= maxPlaces) {
                    throw new IllegalArgumentException("В тренировке уже нет свободных мест");
                }

                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO attendance (session_id, subscription_id, client_id) VALUES (?, ?, ?)")) {
                    insert.setInt(1, sessionId);
                    insert.setInt(2, subscriptionId);
                    insert.setInt(3, clientId);
                    insert.executeUpdate();
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE subscriptions SET remaining_visits = remaining_visits - 1 WHERE subscription_id = ?")) {
                    update.setInt(1, subscriptionId);
                    update.executeUpdate();
                }
                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public ReportSummary reports(String start, String end) throws Exception {
        Date startDate = date(start);
        Date endDate = date(end);
        Timestamp startTime = Timestamp.valueOf(start + " 00:00:00");
        Timestamp endTime = Timestamp.valueOf(end + " 23:59:59");
        try (Connection connection = open()) {
            double sales = doubleValue(connection,
                    "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_type = 'sale' AND paid_at BETWEEN ? AND ?",
                    startTime, endTime);
            double refunds = doubleValue(connection,
                    "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_type = 'refund' AND paid_at BETWEEN ? AND ?",
                    startTime, endTime);
            int clients = intValue(connection,
                    "SELECT COUNT(*) FROM clients WHERE registration_date BETWEEN ? AND ?",
                    startDate, endDate);
            int sections = intValue(connection, "SELECT COUNT(*) FROM sport_sections");
            int sessions = intValue(connection,
                    "SELECT COUNT(*) FROM training_sessions WHERE start_at BETWEEN ? AND ?",
                    startTime, endTime);
            int attendance = intValue(connection,
                    "SELECT COUNT(*) FROM attendance WHERE marked_at BETWEEN ? AND ?",
                    startTime, endTime);
            return new ReportSummary(sales, refunds, sales - refunds, clients, sections, sessions, attendance);
        }
    }

    private List<OptionItem> options(String sql) throws Exception {
        List<OptionItem> result = new ArrayList<>();
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet cursor = statement.executeQuery()) {
            while (cursor.next()) {
                result.add(new OptionItem(cursor.getInt(1), cursor.getString(2)));
            }
        }
        return result;
    }

    private Connection open() throws Exception {
        Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        try (Statement statement = connection.createStatement()) {
            statement.execute("SET NAMES utf8mb4");
        }
        return connection;
    }

    private boolean hasConflict(Connection connection, String field, int id, Timestamp startAt, Timestamp endAt) throws Exception {
        String sql = "SELECT session_id FROM training_sessions "
                + "WHERE " + field + " = ? AND start_at < ? "
                + "AND DATE_ADD(start_at, INTERVAL duration_minutes MINUTE) > ? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.setTimestamp(2, endAt);
            statement.setTimestamp(3, startAt);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next();
            }
        }
    }

    private int intValue(Connection connection, String sql, Object... params) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParams(statement, params);
            try (ResultSet cursor = statement.executeQuery()) {
                if (cursor.next()) {
                    return cursor.getInt(1);
                }
                return 0;
            }
        }
    }

    private double doubleValue(Connection connection, String sql, Object... params) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParams(statement, params);
            try (ResultSet cursor = statement.executeQuery()) {
                if (cursor.next()) {
                    return cursor.getDouble(1);
                }
                return 0;
            }
        }
    }

    private void setParams(PreparedStatement statement, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }

    private long generatedId(PreparedStatement statement) throws Exception {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getLong(1);
            }
            return 0;
        }
    }

    private int positiveInt(String value, String label) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) {
                throw new IllegalArgumentException("Поле должно быть больше нуля: " + label);
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Некорректное число: " + label);
        }
    }

    private Date date(String value) {
        try {
            return Date.valueOf(value.trim());
        } catch (Exception exception) {
            throw new IllegalArgumentException("Дата должна быть в формате 2026-06-01");
        }
    }

    private Timestamp timestamp(String date, String time) {
        String clearTime = time.trim();
        if (clearTime.length() == 5) {
            clearTime += ":00";
        }
        try {
            return Timestamp.valueOf(date.trim() + " " + clearTime);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Дата и время должны быть в формате 2026-06-01 и 18:00");
        }
    }

    private Timestamp plusMinutes(Timestamp timestamp, int minutes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(timestamp);
        calendar.add(Calendar.MINUTE, minutes);
        return new Timestamp(calendar.getTimeInMillis());
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new java.util.Date());
    }
}

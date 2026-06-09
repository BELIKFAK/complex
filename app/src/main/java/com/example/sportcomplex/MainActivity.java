package com.example.sportcomplex;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sportcomplex.data.SportRepository;
import com.example.sportcomplex.model.AttendanceRecord;
import com.example.sportcomplex.model.Client;
import com.example.sportcomplex.model.DashboardStats;
import com.example.sportcomplex.model.OptionItem;
import com.example.sportcomplex.model.ReportSummary;
import com.example.sportcomplex.model.ScheduleRecord;
import com.example.sportcomplex.model.SportSection;
import com.example.sportcomplex.model.SubscriptionRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private SportRepository repository;

    private TextView textStatus;
    private TextView textActiveSubscriptions;
    private TextView textTodaySessions;
    private TextView textAttendance;
    private TextView textRevenue;
    private TextView textSessionWarning;
private TextView textFinanceReport;
    private TextView textStatisticReport;

    private View screenDashboard;
    private View screenClients;
    private View screenSections;
    private View screenSubscriptions;
    private View screenSchedule;
    private View screenAttendance;
    private View screenReports;

    private EditText inputClientName;
    private EditText inputClientPhone;
    private EditText inputClientDate;
    private Spinner spinnerClientStatus;
    private ListView listClients;

    private EditText inputSectionTitle;
    private EditText inputSportType;
    private EditText inputSectionLevel;
    private EditText inputSectionCapacity;
    private ListView listSections;

    private Spinner spinnerSubscriptionClient;
    private Spinner spinnerSubscriptionSection;
    private Spinner spinnerSubscriptionPlan;
    private EditText inputSubscriptionStart;
    private EditText inputSubscriptionEnd;
    private EditText inputSubscriptionVisits;
    private ListView listSubscriptions;

    private Spinner spinnerSessionSection;
    private Spinner spinnerSessionTrainer;
    private Spinner spinnerSessionHall;
    private EditText inputSessionDate;
    private EditText inputSessionTime;
    private EditText inputSessionDuration;
    private EditText inputSessionPlaces;
    private ListView listSchedule;

    private Spinner spinnerAttendanceSession;
    private Spinner spinnerAttendanceSubscription;
    private ListView listAttendance;

    private EditText inputReportStart;
    private EditText inputReportEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new SportRepository(this);
        bindViews();
        setupNavigation();
        setupDefaults();
        setupButtons();
        refreshAll();
    }

    private void bindViews() {
        textStatus = findViewById(R.id.textStatus);
        textActiveSubscriptions = findViewById(R.id.textActiveSubscriptions);
        textTodaySessions = findViewById(R.id.textTodaySessions);
        textAttendance = findViewById(R.id.textAttendance);
        textRevenue = findViewById(R.id.textRevenue);
        textSessionWarning = findViewById(R.id.textSessionWarning);
        textFinanceReport = findViewById(R.id.textFinanceReport);
        textStatisticReport = findViewById(R.id.textStatisticReport);

        screenDashboard = findViewById(R.id.screenDashboard);
        screenClients = findViewById(R.id.screenClients);
        screenSections = findViewById(R.id.screenSections);
        screenSubscriptions = findViewById(R.id.screenSubscriptions);
        screenSchedule = findViewById(R.id.screenSchedule);
        screenAttendance = findViewById(R.id.screenAttendance);
        screenReports = findViewById(R.id.screenReports);

        inputClientName = findViewById(R.id.inputClientName);
        inputClientPhone = findViewById(R.id.inputClientPhone);
        inputClientDate = findViewById(R.id.inputClientDate);
        spinnerClientStatus = findViewById(R.id.spinnerClientStatus);
        listClients = findViewById(R.id.listClients);

        inputSectionTitle = findViewById(R.id.inputSectionTitle);
        inputSportType = findViewById(R.id.inputSportType);
        inputSectionLevel = findViewById(R.id.inputSectionLevel);
        inputSectionCapacity = findViewById(R.id.inputSectionCapacity);
        listSections = findViewById(R.id.listSections);

        spinnerSubscriptionClient = findViewById(R.id.spinnerSubscriptionClient);
        spinnerSubscriptionSection = findViewById(R.id.spinnerSubscriptionSection);
        spinnerSubscriptionPlan = findViewById(R.id.spinnerSubscriptionPlan);
        inputSubscriptionStart = findViewById(R.id.inputSubscriptionStart);
        inputSubscriptionEnd = findViewById(R.id.inputSubscriptionEnd);
        inputSubscriptionVisits = findViewById(R.id.inputSubscriptionVisits);
        listSubscriptions = findViewById(R.id.listSubscriptions);

        spinnerSessionSection = findViewById(R.id.spinnerSessionSection);
        spinnerSessionTrainer = findViewById(R.id.spinnerSessionTrainer);
        spinnerSessionHall = findViewById(R.id.spinnerSessionHall);
        inputSessionDate = findViewById(R.id.inputSessionDate);
        inputSessionTime = findViewById(R.id.inputSessionTime);
        inputSessionDuration = findViewById(R.id.inputSessionDuration);
        inputSessionPlaces = findViewById(R.id.inputSessionPlaces);
        listSchedule = findViewById(R.id.listSchedule);

        spinnerAttendanceSession = findViewById(R.id.spinnerAttendanceSession);
        spinnerAttendanceSubscription = findViewById(R.id.spinnerAttendanceSubscription);
        listAttendance = findViewById(R.id.listAttendance);

        inputReportStart = findViewById(R.id.inputReportStart);
        inputReportEnd = findViewById(R.id.inputReportEnd);
    }

    private void setupNavigation() {
        findViewById(R.id.navDashboard).setOnClickListener(v -> showScreen(screenDashboard));
        findViewById(R.id.navClients).setOnClickListener(v -> showScreen(screenClients));
        findViewById(R.id.navSections).setOnClickListener(v -> showScreen(screenSections));
        findViewById(R.id.navSubscriptions).setOnClickListener(v -> showScreen(screenSubscriptions));
        findViewById(R.id.navSchedule).setOnClickListener(v -> showScreen(screenSchedule));
        findViewById(R.id.navAttendance).setOnClickListener(v -> showScreen(screenAttendance));
        findViewById(R.id.navReports).setOnClickListener(v -> showScreen(screenReports));
    }

    private void setupDefaults() {
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"Активный", "Неактивный"}
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClientStatus.setAdapter(statusAdapter);

        inputClientDate.setText(today());
        inputSubscriptionStart.setText(today());
        inputSubscriptionEnd.setText(monthEnd());
        inputSubscriptionVisits.setText("8");
        inputSessionDate.setText(today());
        inputSessionTime.setText("18:00");
        inputSessionDuration.setText("60");
        inputSessionPlaces.setText("16");
        inputReportStart.setText(monthStart());
        inputReportEnd.setText(today());
    }

    private void setupButtons() {
        findViewById(R.id.buttonSaveClient).setOnClickListener(v -> saveClient());
        findViewById(R.id.buttonSaveSection).setOnClickListener(v -> saveSection());
        findViewById(R.id.buttonSaveSubscription).setOnClickListener(v -> saveSubscription());
        findViewById(R.id.buttonSaveSession).setOnClickListener(v -> saveSession());
        findViewById(R.id.buttonMarkAttendance).setOnClickListener(v -> markAttendance());
        findViewById(R.id.buttonLoadReport).setOnClickListener(v -> loadReport());
    }

    private void showScreen(View selected) {
        screenDashboard.setVisibility(selected == screenDashboard ? View.VISIBLE : View.GONE);
        screenClients.setVisibility(selected == screenClients ? View.VISIBLE : View.GONE);
        screenSections.setVisibility(selected == screenSections ? View.VISIBLE : View.GONE);
        screenSubscriptions.setVisibility(selected == screenSubscriptions ? View.VISIBLE : View.GONE);
        screenSchedule.setVisibility(selected == screenSchedule ? View.VISIBLE : View.GONE);
        screenAttendance.setVisibility(selected == screenAttendance ? View.VISIBLE : View.GONE);
        screenReports.setVisibility(selected == screenReports ? View.VISIBLE : View.GONE);
    }

    private void refreshAll() {
        String reportStart = text(inputReportStart);
        String reportEnd = text(inputReportEnd);
        runAsync("Загрузка данных из MySQL", () -> {
            ScreenData data = new ScreenData();
            data.dashboard = repository.dashboard();
            data.clients = repository.clients();
            data.sections = repository.sections();
            data.plans = repository.plans();
            data.trainers = repository.trainers();
            data.halls = repository.halls();
            data.subscriptions = repository.subscriptions();
            data.schedule = repository.schedule();
            data.attendance = repository.attendance();
            data.report = repository.reports(reportStart, reportEnd);
            return data;
        }, this::showData);
    }

    private void showData(ScreenData data) {
        showDashboard(data.dashboard);
        showList(listClients, clientRows(data.clients));
        showList(listSections, sectionRows(data.sections));
        showList(listSubscriptions, subscriptionRows(data.subscriptions));
        showList(listSchedule, scheduleRows(data.schedule));
        showList(listAttendance, attendanceRows(data.attendance));
        showReport(data.report);

        setOptions(spinnerSubscriptionClient, clientOptions(data.clients, "Сначала добавьте клиента"));
        setOptions(spinnerSubscriptionSection, sectionOptions(data.sections, "Сначала добавьте секцию"));
        setOptions(spinnerSubscriptionPlan, withPlaceholder(data.plans, "Нет тарифов"));
        setOptions(spinnerSessionSection, sectionOptions(data.sections, "Сначала добавьте секцию"));
        setOptions(spinnerSessionTrainer, withPlaceholder(data.trainers, "Нет тренеров"));
        setOptions(spinnerSessionHall, withPlaceholder(data.halls, "Нет залов"));
        setOptions(spinnerAttendanceSession, scheduleOptions(data.schedule, "Нет тренировок"));
        setOptions(spinnerAttendanceSubscription, subscriptionOptions(data.subscriptions, "Нет активных абонементов"));
    }

    private void showDashboard(DashboardStats stats) {
        textActiveSubscriptions.setText("Активные абонементы: " + stats.activeSubscriptions);
        textTodaySessions.setText("Тренировки сегодня: " + stats.todaySessions);
        textAttendance.setText("Отмечено посещений: " + stats.attendanceCount);
        textRevenue.setText(String.format(Locale.getDefault(), "Выручка: %.2f руб.", stats.revenue));
    }

    private void showReport(ReportSummary report) {
        textFinanceReport.setText(String.format(
                Locale.getDefault(),
                "Финансовая сводка\nПродажи: %.2f руб.\nВозвраты: %.2f руб.\nИтого: %.2f руб.",
                report.sales,
                report.refunds,
                report.revenue
        ));
        textStatisticReport.setText(
                "Статистическая сводка\n"
                        + "Клиенты: " + report.clients + "\n"
                        + "Секции: " + report.sections + "\n"
                        + "Тренировки: " + report.sessions + "\n"
                        + "Посещения: " + report.attendance
        );
    }

    private void saveClient() {
        String name = text(inputClientName);
        String phone = text(inputClientPhone);
        String date = text(inputClientDate);
        if (name.isEmpty() || phone.isEmpty() || date.isEmpty()) {
            toast("Заполните ФИО, телефон и дату");
            return;
        }
        String status = spinnerClientStatus.getSelectedItemPosition() == 0 ? "active" : "inactive";
        runAsync("Сохранение клиента", () -> {
            repository.addClient(name, phone, date, status);
            return null;
        }, ignored -> {
            inputClientName.setText("");
            inputClientPhone.setText("");
            inputClientDate.setText(today());
            refreshAll();
        });
    }

    private void saveSection() {
        String title = text(inputSectionTitle);
        String sport = text(inputSportType);
        String level = text(inputSectionLevel);
        String capacity = text(inputSectionCapacity);
        if (title.isEmpty() || sport.isEmpty() || level.isEmpty() || capacity.isEmpty()) {
            toast("Заполните данные секции");
            return;
        }
        runAsync("Сохранение секции", () -> {
            repository.addSection(title, sport, level, capacity);
            return null;
        }, ignored -> {
            inputSectionTitle.setText("");
            inputSportType.setText("");
            inputSectionLevel.setText("");
            inputSectionCapacity.setText("");
            refreshAll();
        });
    }

    private void saveSubscription() {
        OptionItem client = selectedOption(spinnerSubscriptionClient);
        OptionItem section = selectedOption(spinnerSubscriptionSection);
        OptionItem plan = selectedOption(spinnerSubscriptionPlan);
        String start = text(inputSubscriptionStart);
        String end = text(inputSubscriptionEnd);
        String visits = text(inputSubscriptionVisits);
        if (!hasRealSelection(client, section, plan) || start.isEmpty() || end.isEmpty() || visits.isEmpty()) {
            toast("Выберите клиента, секцию, тариф и срок");
            return;
        }
        runAsync("Оформление абонемента", () -> {
            repository.addSubscription(client.id, section.id, plan.id, start, end, visits);
            return null;
        }, ignored -> refreshAll());
    }

    private void saveSession() {
        OptionItem section = selectedOption(spinnerSessionSection);
        OptionItem trainer = selectedOption(spinnerSessionTrainer);
        OptionItem hall = selectedOption(spinnerSessionHall);
        String date = text(inputSessionDate);
        String time = text(inputSessionTime);
        String duration = text(inputSessionDuration);
        String places = text(inputSessionPlaces);
        textSessionWarning.setText("");
        if (!hasRealSelection(section, trainer, hall)
                || date.isEmpty() || time.isEmpty() || duration.isEmpty() || places.isEmpty()) {
            toast("Заполните параметры тренировки");
            return;
        }
        runAsync("Добавление тренировки", () -> {
            repository.addSession(section.id, trainer.id, hall.id, date, time, duration, places);
            return null;
        }, ignored -> refreshAll());
    }

    private void markAttendance() {
        OptionItem session = selectedOption(spinnerAttendanceSession);
        OptionItem subscription = selectedOption(spinnerAttendanceSubscription);
        if (!hasRealSelection(session, subscription)) {
            toast("Выберите тренировку и абонемент");
            return;
        }
        runAsync("Отметка посещения", () -> {
            repository.markAttendance(session.id, subscription.id);
            return null;
        }, ignored -> refreshAll());
    }

    private void loadReport() {
        String start = text(inputReportStart);
        String end = text(inputReportEnd);
        if (start.isEmpty() || end.isEmpty()) {
            toast("Укажите период отчета");
            return;
        }
        runAsync("Формирование отчета", () -> repository.reports(start, end), this::showReport);
    }

    private List<String> clientRows(List<Client> clients) {
        List<String> rows = new ArrayList<>();
        for (Client client : clients) {
            rows.add(client.rowText());
        }
        return rows;
    }

    private List<String> sectionRows(List<SportSection> sections) {
        List<String> rows = new ArrayList<>();
        for (SportSection section : sections) {
            rows.add(section.rowText());
        }
        return rows;
    }

    private List<String> subscriptionRows(List<SubscriptionRecord> subscriptions) {
        List<String> rows = new ArrayList<>();
        for (SubscriptionRecord subscription : subscriptions) {
            rows.add(subscription.rowText());
        }
        return rows;
    }

    private List<String> scheduleRows(List<ScheduleRecord> schedule) {
        List<String> rows = new ArrayList<>();
        for (ScheduleRecord session : schedule) {
            rows.add(session.rowText());
        }
        return rows;
    }

    private List<String> attendanceRows(List<AttendanceRecord> attendance) {
        List<String> rows = new ArrayList<>();
        for (AttendanceRecord record : attendance) {
            rows.add(record.rowText());
        }
        return rows;
    }

    private List<OptionItem> clientOptions(List<Client> clients, String placeholder) {
        List<OptionItem> result = new ArrayList<>();
        for (Client client : clients) {
            result.add(client.option());
        }
        return withPlaceholder(result, placeholder);
    }

    private List<OptionItem> sectionOptions(List<SportSection> sections, String placeholder) {
        List<OptionItem> result = new ArrayList<>();
        for (SportSection section : sections) {
            result.add(section.option());
        }
        return withPlaceholder(result, placeholder);
    }

    private List<OptionItem> scheduleOptions(List<ScheduleRecord> schedule, String placeholder) {
        List<OptionItem> result = new ArrayList<>();
        for (ScheduleRecord session : schedule) {
            result.add(session.option());
        }
        return withPlaceholder(result, placeholder);
    }

    private List<OptionItem> subscriptionOptions(List<SubscriptionRecord> subscriptions, String placeholder) {
        List<OptionItem> result = new ArrayList<>();
        for (SubscriptionRecord subscription : subscriptions) {
            result.add(subscription.option());
        }
        return withPlaceholder(result, placeholder);
    }

    private List<OptionItem> withPlaceholder(List<OptionItem> source, String placeholder) {
        if (!source.isEmpty()) {
            return source;
        }
        List<OptionItem> result = new ArrayList<>();
        result.add(new OptionItem(0, placeholder));
        return result;
    }

    private void showList(ListView listView, List<String> rows) {
        if (rows.isEmpty()) {
            rows.add("Записей пока нет");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows);
        listView.setAdapter(adapter);
    }

    private void setOptions(Spinner spinner, List<OptionItem> options) {
        ArrayAdapter<OptionItem> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                options
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private OptionItem selectedOption(Spinner spinner) {
        Object item = spinner.getSelectedItem();
        if (item instanceof OptionItem) {
            return (OptionItem) item;
        }
        return new OptionItem(0, "");
    }

    private boolean hasRealSelection(OptionItem... items) {
        for (OptionItem item : items) {
            if (item == null || item.id <= 0) {
                return false;
            }
        }
        return true;
    }

    private String text(EditText editText) {
        return editText.getText().toString().trim();
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().getTime());
    }

    private String monthStart() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.getTime());
    }

    private String monthEnd() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.getTime());
    }

    private <T> void runAsync(String message, Work<T> work, Done<T> done) {
        textStatus.setText(message);
        executor.execute(() -> {
            try {
                T result = work.run();
                runOnUiThread(() -> {
                    textStatus.setText("Готово");
                    done.run(result);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> showError(exception));
            }
        });
    }

    private void showError(Exception exception) {
        String message = exception.getMessage() == null ? "Ошибка соединения" : exception.getMessage();
        textStatus.setText("Ошибка подключения к MySQL");
        textSessionWarning.setText(message);
        toast(message);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private interface Work<T> {
        T run() throws Exception;
    }

    private interface Done<T> {
        void run(T result);
    }

    private static class ScreenData {
        DashboardStats dashboard;
        List<Client> clients;
        List<SportSection> sections;
        List<OptionItem> plans;
        List<OptionItem> trainers;
        List<OptionItem> halls;
        List<SubscriptionRecord> subscriptions;
        List<ScheduleRecord> schedule;
        List<AttendanceRecord> attendance;
        ReportSummary report;
    }
}

package com.example.schotonaymnom;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreatePaintActivity extends AppCompatActivity {
    private RequestRepo requestRepo;
    private EditText editTextDate, editTextTime;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_paint);

        requestRepo = new RequestRepo(this);
        calendar = Calendar.getInstance();

        initViews();
        setDefaultDateTime();
        setupClickListeners();
    }

    private void initViews() {
        editTextDate = findViewById(R.id.editTextDate);
        editTextTime = findViewById(R.id.editTextTime);

        // Делаем поля только для чтения - выбор только через пикеры
        editTextDate.setFocusable(false);
        editTextDate.setClickable(true);

        editTextTime.setFocusable(false);
        editTextTime.setClickable(true);

        Button submitButton = findViewById(R.id.buttonSubmit);
        submitButton.setOnClickListener(v -> submitPaintRequest());
    }

    private void setupClickListeners() {
        // Обработчик для выбора даты
        editTextDate.setOnClickListener(v -> showDatePicker());

        // Обработчик для выбора времени
        editTextTime.setOnClickListener(v -> showTimePicker());
    }

    private void setDefaultDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        String currentDate = dateFormat.format(calendar.getTime());
        String currentTime = timeFormat.format(calendar.getTime());

        editTextDate.setText(currentDate);
        editTextTime.setText(currentTime);
    }

    private void showDatePicker() {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Обновляем календарь с выбранной датой
                    calendar.set(selectedYear, selectedMonth, selectedDay);

                    // Форматируем дату в формат дд.мм.гггг
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                    String date = dateFormat.format(calendar.getTime());
                    editTextDate.setText(date);
                },
                year, month, day
        );

        datePickerDialog.setTitle("Выберите дату приема");
        datePickerDialog.show();
    }

    private void showTimePicker() {
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {
                    // Обновляем календарь с выбранным временем
                    calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
                    calendar.set(Calendar.MINUTE, selectedMinute);

                    // Форматируем время в формат чч:мм
                    SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                    String time = timeFormat.format(calendar.getTime());
                    editTextTime.setText(time);
                },
                hour, minute, true // 24-часовой формат
        );

        timePickerDialog.setTitle("Выберите время приема");
        timePickerDialog.show();
    }

    private void submitPaintRequest() {
        EditText clientName = findViewById(R.id.editTextClientName);
        EditText carModel = findViewById(R.id.editTextCarModel);
        EditText color = findViewById(R.id.editTextColor);
        EditText description = findViewById(R.id.editTextDescription);
        EditText cost = findViewById(R.id.editTextCost);

        // Проверка обязательных полей
        if (clientName.getText().toString().trim().isEmpty()) {
            clientName.setError("Введите имя клиента");
            clientName.requestFocus();
            return;
        }

        if (carModel.getText().toString().trim().isEmpty()) {
            carModel.setError("Введите модель компьютера");
            carModel.requestFocus();
            return;
        }

        if (color.getText().toString().trim().isEmpty()) {
            color.setError("Введите цвет покраски");
            color.requestFocus();
            return;
        }

        if (description.getText().toString().trim().isEmpty()) {
            description.setError("Введите описание работ");
            description.requestFocus();
            return;
        }

        double costValue;
        try {
            costValue = Double.parseDouble(cost.getText().toString());
            if (costValue < 0) {
                cost.setError("Стоимость не может быть отрицательной");
                cost.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            cost.setError("Введите корректную стоимость");
            cost.requestFocus();
            return;
        }

        // Создание заявки
        try {
            long result = requestRepo.addPaintRequest(
                    clientName.getText().toString().trim(),
                    carModel.getText().toString().trim(),
                    color.getText().toString().trim(),
                    description.getText().toString().trim(),
                    editTextDate.getText().toString().trim(),
                    editTextTime.getText().toString().trim(),
                    costValue
            );

            if (result != -1) {
                Toast.makeText(this, "Заявка на покраску создана!", Toast.LENGTH_SHORT).show();

                // Отправляем broadcast для обновления
                Intent refreshIntent = new Intent("REFRESH_REQUESTS");
                sendBroadcast(refreshIntent);

                finish();
            } else {
                Toast.makeText(this, "Ошибка при создании заявки", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
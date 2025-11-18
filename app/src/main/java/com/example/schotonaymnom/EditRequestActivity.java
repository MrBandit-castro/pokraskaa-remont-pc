package com.example.schotonaymnom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditRequestActivity extends AppCompatActivity {
    private RequestRepo requestRepo;
    private Request currentRequest;
    private EditText editClientName, editCarModel, editColor, editDescription, editCost;
    private Spinner statusSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_request);

        requestRepo = new RequestRepo(this);

        initViews();
        loadRequestData();
        setupClickListeners();
    }

    private void initViews() {
        editClientName = findViewById(R.id.editClientName);
        editCarModel = findViewById(R.id.editCarModel);
        editColor = findViewById(R.id.editColor);
        editDescription = findViewById(R.id.editDescription);
        editCost = findViewById(R.id.editCost);
        statusSpinner = findViewById(R.id.statusSpinner);

        // Настройка spinner для статусов
        String[] statuses = {"В работе", "Выполнено"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(adapter);
    }

    private void loadRequestData() {
        int requestId = getIntent().getIntExtra("request_id", -1);
        if (requestId == -1) {
            Toast.makeText(this, "Ошибка загрузки заявки", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentRequest = requestRepo.getRequestById(requestId);

        if (currentRequest != null) {
            editClientName.setText(currentRequest.getClientName());
            editCarModel.setText(currentRequest.getCarModel());
            editColor.setText(currentRequest.getColor());
            editDescription.setText(currentRequest.getDescription());
            editCost.setText(String.valueOf((int)currentRequest.getCost()));

            // Установка текущего статуса в spinner
            String currentStatusText = getStatusText(currentRequest.getStatus());
            for (int i = 0; i < statusSpinner.getCount(); i++) {
                if (statusSpinner.getItemAtPosition(i).toString().equals(currentStatusText)) {
                    statusSpinner.setSelection(i);
                    break;
                }
            }

            // Скрываем поле цвета для заявок на ремонт
            if (DatabaseHelper.TYPE_REPAIR.equals(currentRequest.getType())) {
                findViewById(R.id.colorLabel).setVisibility(View.GONE);
                editColor.setVisibility(View.GONE);
            }
        } else {
            Toast.makeText(this, "Заявка не найдена", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupClickListeners() {
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnBack = findViewById(R.id.btnBack);

        btnSave.setOnClickListener(v -> saveRequest());
        btnDelete.setOnClickListener(v -> deleteRequest());
        btnBack.setOnClickListener(v -> finish());
    }

    private void saveRequest() {
        if (currentRequest == null) return;

        // Проверка обязательных полей
        if (editClientName.getText().toString().trim().isEmpty()) {
            editClientName.setError("Введите имя клиента");
            return;
        }

        if (editCarModel.getText().toString().trim().isEmpty()) {
            editCarModel.setError("Введите модель");
            return;
        }

        if (editDescription.getText().toString().trim().isEmpty()) {
            editDescription.setError("Введите описание");
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(editCost.getText().toString());
            if (cost < 0) {
                editCost.setError("Стоимость не может быть отрицательной");
                return;
            }
        } catch (NumberFormatException e) {
            editCost.setError("Введите корректную стоимость");
            return;
        }

        // Обновляем данные
        currentRequest.setClientName(editClientName.getText().toString().trim());
        currentRequest.setCarModel(editCarModel.getText().toString().trim());
        currentRequest.setColor(editColor.getText().toString().trim());
        currentRequest.setDescription(editDescription.getText().toString().trim());
        currentRequest.setCost(cost);

        // Устанавливаем статус из spinner
        String selectedStatus = statusSpinner.getSelectedItem().toString();
        currentRequest.setStatus(getStatusFromText(selectedStatus));

        // Сохраняем в базу
        boolean success = requestRepo.updateRequest(currentRequest);

        if (success) {
            Toast.makeText(this, "Заявка обновлена", Toast.LENGTH_SHORT).show();

            // Отправляем broadcast для обновления списков
            Intent refreshIntent = new Intent("REFRESH_REQUESTS");
            sendBroadcast(refreshIntent);

            finish();
        } else {
            Toast.makeText(this, "Ошибка при обновлении", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteRequest() {
        if (currentRequest == null) return;

        boolean success = requestRepo.deleteRequest(currentRequest.getId());

        if (success) {
            Toast.makeText(this, "Заявка удалена", Toast.LENGTH_SHORT).show();

            // Отправляем broadcast для обновления списков
            Intent refreshIntent = new Intent("REFRESH_REQUESTS");
            sendBroadcast(refreshIntent);

            finish();
        } else {
            Toast.makeText(this, "Ошибка при удалении", Toast.LENGTH_SHORT).show();
        }
    }

    private String getStatusText(String status) {
        if (DatabaseHelper.STATUS_IN_PROGRESS.equals(status)) {
            return "В работе";
        } else if (DatabaseHelper.STATUS_DONE.equals(status)) {
            return "Выполнено";
        }
        return status;
    }

    private String getStatusFromText(String statusText) {
        if ("В работе".equals(statusText)) {
            return DatabaseHelper.STATUS_IN_PROGRESS;
        } else if ("Выполнено".equals(statusText)) {
            return DatabaseHelper.STATUS_DONE;
        }
        return DatabaseHelper.STATUS_IN_PROGRESS;
    }
}
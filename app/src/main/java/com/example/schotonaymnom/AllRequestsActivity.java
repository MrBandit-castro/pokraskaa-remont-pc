package com.example.schotonaymnom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class AllRequestsActivity extends AppCompatActivity {
    private RequestRepo requestRepo;
    private LinearLayout requestsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_requests);

        requestRepo = new RequestRepo(this);
        requestsContainer = findViewById(R.id.requestsContainer);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        loadAllRequests();
    }

    private void loadAllRequests() {
        requestsContainer.removeAllViews();
        List<Request> allRequests = requestRepo.getAllRequests();

        if (allRequests.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("Нет заявок");
            emptyText.setTextColor(getResources().getColor(R.color.white));
            emptyText.setTextSize(16);
            emptyText.setPadding(32, 32, 32, 32);
            emptyText.setGravity(View.TEXT_ALIGNMENT_CENTER);
            requestsContainer.addView(emptyText);
            return;
        }

        for (Request request : allRequests) {
            View requestCard = createRequestCard(request);
            requestsContainer.addView(requestCard);
        }
    }

    private View createRequestCard(Request request) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);

        // Устанавливаем фон через код вместо XML
        card.setBackgroundColor(getResources().getColor(R.color.dark_gray));
        card.setPadding(32, 32, 32, 32);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);

        // Клиент
        TextView clientText = new TextView(this);
        clientText.setText("Клиент: " + request.getClientName());
        clientText.setTextColor(getResources().getColor(R.color.white));
        clientText.setTextSize(16);
        clientText.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(clientText);

        // Модель
        TextView modelText = new TextView(this);
        String modelInfo = request.getCarModel();
        if (DatabaseHelper.TYPE_PAINT.equals(request.getType()) &&
                request.getColor() != null && !request.getColor().isEmpty()) {
            modelInfo += " - " + request.getColor();
        }
        modelText.setText("Модель: " + modelInfo + " (" +
                (DatabaseHelper.TYPE_REPAIR.equals(request.getType()) ? "Ремонт" : "Покраска") + ")");
        modelText.setTextColor(getResources().getColor(R.color.gray));
        modelText.setTextSize(14);
        card.addView(modelText);

        // Описание
        TextView descText = new TextView(this);
        descText.setText("Описание: " + request.getDescription());
        descText.setTextColor(getResources().getColor(R.color.white));
        descText.setTextSize(12);
        descText.setMaxLines(3);
        card.addView(descText);

        // Дата и стоимость
        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView dateText = new TextView(this);
        dateText.setText("Дата: " + request.getDate() + " " + request.getTime());
        dateText.setTextColor(getResources().getColor(R.color.gray));
        dateText.setTextSize(12);
        dateText.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView costText = new TextView(this);
        costText.setText("Стоимость: " + (int)request.getCost() + " руб");
        costText.setTextColor(getResources().getColor(R.color.green));
        costText.setTextSize(12);
        costText.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        infoLayout.addView(dateText);
        infoLayout.addView(costText);
        card.addView(infoLayout);

        // Статус и кнопка
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView statusText = new TextView(this);
        statusText.setText(getStatusText(request.getStatus()));
        statusText.setTextColor(getStatusColor(request.getStatus()));
        statusText.setTextSize(12);
        statusText.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button editBtn = new Button(this);
        editBtn.setText("Редактировать");
        editBtn.setBackgroundColor(getResources().getColor(R.color.green));
        editBtn.setTextColor(getResources().getColor(R.color.white));
        editBtn.setOnClickListener(v -> editRequest(request));

        actionLayout.addView(statusText);
        actionLayout.addView(editBtn);
        card.addView(actionLayout);

        return card;
    }

    private void editRequest(Request request) {
        // Открываем активность редактирования
        Intent intent = new Intent(this, EditRequestActivity.class);
        intent.putExtra("request_id", request.getId());
        startActivity(intent);
    }

    private String getStatusText(String status) {
        if (DatabaseHelper.STATUS_IN_PROGRESS.equals(status)) {
            return "В работе";
        } else if (DatabaseHelper.STATUS_DONE.equals(status)) {
            return "Выполнено";
        }
        return status;
    }

    private int getStatusColor(String status) {
        if (DatabaseHelper.STATUS_DONE.equals(status)) {
            return getResources().getColor(R.color.darkgreen);
        } else {
            return getResources().getColor(R.color.yellow);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllRequests();
    }
}
package com.example.schotonaymnom;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private RequestRepo requestRepo;
    private TextView textClock;
    private Handler timeHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestRepo = new RequestRepo(this);

        initViews();
        startTimeUpdater();
        updateRecentRequests();
    }

    private void initViews() {
        textClock = findViewById(R.id.textClock);

        Button btnCreateRepair = findViewById(R.id.btnCreateRepair);
        Button btnCreatePaint = findViewById(R.id.btnCreatePaint);
        Button btnStats = findViewById(R.id.btnStats);

        // Проверяем существует ли кнопка перед использованием
        Button btnViewAll = findViewById(R.id.btnViewAll);

        btnCreateRepair.setOnClickListener(v -> {
            startActivity(new Intent(this, RemontActivity.class));
        });

        btnCreatePaint.setOnClickListener(v -> {
            startActivity(new Intent(this, CreatePaintActivity.class));
        });

        btnStats.setOnClickListener(v -> {
            startActivity(new Intent(this, StatsActivity.class));
        });

        // Добавляем обработчик только если кнопка существует
        if (btnViewAll != null) {
            btnViewAll.setOnClickListener(v -> {
                startActivity(new Intent(this, AllRequestsActivity.class));
            });
        }
    }

    // Обновление времени в реальном времени
    private void startTimeUpdater() {
        timeHandler = new Handler();
        timeHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateCurrentTime();
                timeHandler.postDelayed(this, 1000);
            }
        }, 0);
    }

    private void updateCurrentTime() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        Date currentDate = new Date();
        String time = timeFormat.format(currentDate);
        textClock.setText(time);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateRecentRequests();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timeHandler != null) {
            timeHandler.removeCallbacksAndMessages(null);
        }
    }

    private void updateRecentRequests() {
        List<Request> recentRequests = requestRepo.getRecentRequests(2);

        if (recentRequests.size() > 0) {
            updateRequestCard(1, recentRequests.get(0));
        } else {
            hideRequestCard(1);
        }

        if (recentRequests.size() > 1) {
            updateRequestCard(2, recentRequests.get(1));
        } else {
            hideRequestCard(2);
        }
    }

    private void updateRequestCard(int cardNumber, Request request) {
        String clientNameId = "tvClientName" + cardNumber;
        String modelId = "tvModel" + cardNumber;
        String dateId = "tvDate" + cardNumber;
        String statusId = "tvStatus" + cardNumber;
        String cardId = "cardRequest" + cardNumber;

        int clientNameResId = getResources().getIdentifier(clientNameId, "id", getPackageName());
        int modelResId = getResources().getIdentifier(modelId, "id", getPackageName());
        int dateResId = getResources().getIdentifier(dateId, "id", getPackageName());
        int statusResId = getResources().getIdentifier(statusId, "id", getPackageName());
        int cardResId = getResources().getIdentifier(cardId, "id", getPackageName());

        TextView tvClientName = findViewById(clientNameResId);
        TextView tvModel = findViewById(modelResId);
        TextView tvDate = findViewById(dateResId);
        TextView tvStatus = findViewById(statusResId);
        View cardView = findViewById(cardResId);

        cardView.setVisibility(View.VISIBLE);
        tvClientName.setText(request.getClientName());

        if (DatabaseHelper.TYPE_REPAIR.equals(request.getType())) {
            tvModel.setText(request.getCarModel() + " (Ремонт)");
        } else {
            String displayText = request.getCarModel();
            if (request.getColor() != null && !request.getColor().isEmpty()) {
                displayText += " - " + request.getColor();
            }
            tvModel.setText(displayText + " (Покраска)");
        }

        tvDate.setText(request.getDate());
        tvStatus.setText(getStatusText(request.getStatus()));

        if (DatabaseHelper.STATUS_DONE.equals(request.getStatus())) {
            tvStatus.setTextColor(getResources().getColor(R.color.darkgreen));
        } else {
            tvStatus.setTextColor(getResources().getColor(R.color.yellow));
        }
    }

    private void hideRequestCard(int cardNumber) {
        String cardId = "cardRequest" + cardNumber;
        int cardResId = getResources().getIdentifier(cardId, "id", getPackageName());
        View cardView = findViewById(cardResId);
        if (cardView != null) {
            cardView.setVisibility(View.GONE);
        }
    }

    private String getStatusText(String status) {
        if (status == null) return "Неизвестно";

        switch (status) {
            case DatabaseHelper.STATUS_IN_PROGRESS:
                return "В работе";
            case DatabaseHelper.STATUS_DONE:
                return "Выполнено";
            default:
                return status;
        }
    }
}
package com.example.schotonaymnom;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class StatsActivity extends AppCompatActivity {
    private RequestRepo requestRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        requestRepo = new RequestRepo(this);

        Button refreshButton = findViewById(R.id.btnRefresh);
        refreshButton.setOnClickListener(v -> updateStatistics());

        updateStatistics();
    }

    private void updateStatistics() {
        try {
            // Статистика ремонта
            int repairTotal = requestRepo.getTotalRequestCount(DatabaseHelper.TYPE_REPAIR);
            int repairInProgress = requestRepo.getRequestCount(DatabaseHelper.TYPE_REPAIR, DatabaseHelper.STATUS_IN_PROGRESS);
            int repairDone = requestRepo.getRequestCount(DatabaseHelper.TYPE_REPAIR, DatabaseHelper.STATUS_DONE);
            double repairTotalCost = requestRepo.getTotalCost(DatabaseHelper.TYPE_REPAIR, DatabaseHelper.STATUS_DONE);

            TextView tvRepairTotal = findViewById(R.id.tvRepairTotal);
            TextView tvRepairInProgress = findViewById(R.id.tvRepairInProgress);
            TextView tvRepairDone = findViewById(R.id.tvRepairDone);
            TextView tvRepairTotalCost = findViewById(R.id.tvRepairTotalCost);

            tvRepairTotal.setText(String.valueOf(repairTotal));
            tvRepairInProgress.setText(String.valueOf(repairInProgress));
            tvRepairDone.setText(String.valueOf(repairDone));
            tvRepairTotalCost.setText(String.format("%.0f руб", repairTotalCost));

            // Статистика покраски
            int paintTotal = requestRepo.getTotalRequestCount(DatabaseHelper.TYPE_PAINT);
            int paintInProgress = requestRepo.getRequestCount(DatabaseHelper.TYPE_PAINT, DatabaseHelper.STATUS_IN_PROGRESS);
            int paintDone = requestRepo.getRequestCount(DatabaseHelper.TYPE_PAINT, DatabaseHelper.STATUS_DONE);
            double paintTotalCost = requestRepo.getTotalCost(DatabaseHelper.TYPE_PAINT, DatabaseHelper.STATUS_DONE);

            TextView tvPaintTotal = findViewById(R.id.tvPaintTotal);
            TextView tvPaintInProgress = findViewById(R.id.tvPaintInProgress);
            TextView tvPaintDone = findViewById(R.id.tvPaintDone);
            TextView tvPaintTotalCost = findViewById(R.id.tvPaintTotalCost);

            tvPaintTotal.setText(String.valueOf(paintTotal));
            tvPaintInProgress.setText(String.valueOf(paintInProgress));
            tvPaintDone.setText(String.valueOf(paintDone));
            tvPaintTotalCost.setText(String.format("%.0f руб", paintTotalCost));

        } catch (Exception e) {
            Toast.makeText(this, "Ошибка загрузки статистики: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
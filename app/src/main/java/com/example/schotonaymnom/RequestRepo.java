package com.example.schotonaymnom;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class RequestRepo {
    private DatabaseHelper dbHelper;

    public RequestRepo(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Добавление заявки на ремонт
    public long addRepairRequest(String clientName, String carModel, String description,
                                 String date, String time, double cost) {
        return addRequest(DatabaseHelper.TYPE_REPAIR, clientName, carModel, "",
                description, date, time, cost);
    }

    // Добавление заявки на покраску
    public long addPaintRequest(String clientName, String carModel, String color,
                                String description, String date, String time, double cost) {
        return addRequest(DatabaseHelper.TYPE_PAINT, clientName, carModel, color,
                description, date, time, cost);
    }

    private long addRequest(String type, String clientName, String carModel, String color,
                            String description, String date, String time, double cost) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TYPE, type);
        values.put(DatabaseHelper.COLUMN_CLIENT_NAME, clientName);
        values.put(DatabaseHelper.COLUMN_CAR_MODEL, carModel);
        values.put(DatabaseHelper.COLUMN_COLOR, color);
        values.put(DatabaseHelper.COLUMN_DESCRIPTION, description);
        values.put(DatabaseHelper.COLUMN_DATE, date);
        values.put(DatabaseHelper.COLUMN_TIME, time);
        values.put(DatabaseHelper.COLUMN_COST, cost);
        values.put(DatabaseHelper.COLUMN_STATUS, DatabaseHelper.STATUS_IN_PROGRESS);

        long result = db.insert(DatabaseHelper.TABLE_REQUESTS, null, values);
        db.close();
        return result;
    }

    // Безопасное получение значения из курсора
    private String getStringSafe(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        return index != -1 ? cursor.getString(index) : "";
    }

    private int getIntSafe(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        return index != -1 ? cursor.getInt(index) : 0;
    }

    private double getDoubleSafe(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        return index != -1 ? cursor.getDouble(index) : 0.0;
    }

    // Получение всех заявок
    public List<Request> getAllRequests() {
        List<Request> requests = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_REQUESTS,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COLUMN_DATE + " DESC, " + DatabaseHelper.COLUMN_TIME + " DESC"
        );

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        Request request = new Request();
                        request.setId(getIntSafe(cursor, DatabaseHelper.COLUMN_ID));
                        request.setType(getStringSafe(cursor, DatabaseHelper.COLUMN_TYPE));
                        request.setClientName(getStringSafe(cursor, DatabaseHelper.COLUMN_CLIENT_NAME));
                        request.setCarModel(getStringSafe(cursor, DatabaseHelper.COLUMN_CAR_MODEL));
                        request.setColor(getStringSafe(cursor, DatabaseHelper.COLUMN_COLOR));
                        request.setDescription(getStringSafe(cursor, DatabaseHelper.COLUMN_DESCRIPTION));
                        request.setDate(getStringSafe(cursor, DatabaseHelper.COLUMN_DATE));
                        request.setTime(getStringSafe(cursor, DatabaseHelper.COLUMN_TIME));
                        request.setStatus(getStringSafe(cursor, DatabaseHelper.COLUMN_STATUS));
                        request.setCost(getDoubleSafe(cursor, DatabaseHelper.COLUMN_COST));
                        requests.add(request);
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        db.close();
        return requests;
    }

    // Получение последних N заявок
    public List<Request> getRecentRequests(int limit) {
        List<Request> requests = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_REQUESTS,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COLUMN_DATE + " DESC, " + DatabaseHelper.COLUMN_TIME + " DESC",
                String.valueOf(limit)
        );

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        Request request = new Request();
                        request.setId(getIntSafe(cursor, DatabaseHelper.COLUMN_ID));
                        request.setType(getStringSafe(cursor, DatabaseHelper.COLUMN_TYPE));
                        request.setClientName(getStringSafe(cursor, DatabaseHelper.COLUMN_CLIENT_NAME));
                        request.setCarModel(getStringSafe(cursor, DatabaseHelper.COLUMN_CAR_MODEL));
                        request.setColor(getStringSafe(cursor, DatabaseHelper.COLUMN_COLOR));
                        request.setDescription(getStringSafe(cursor, DatabaseHelper.COLUMN_DESCRIPTION));
                        request.setDate(getStringSafe(cursor, DatabaseHelper.COLUMN_DATE));
                        request.setTime(getStringSafe(cursor, DatabaseHelper.COLUMN_TIME));
                        request.setStatus(getStringSafe(cursor, DatabaseHelper.COLUMN_STATUS));
                        request.setCost(getDoubleSafe(cursor, DatabaseHelper.COLUMN_COST));
                        requests.add(request);
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        db.close();
        return requests;
    }

    // Получение заявок по типу
    public List<Request> getRequestsByType(String type) {
        List<Request> requests = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DatabaseHelper.COLUMN_TYPE + " = ?";
        String[] selectionArgs = {type};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_REQUESTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_DATE + " DESC, " + DatabaseHelper.COLUMN_TIME + " DESC"
        );

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        Request request = new Request();
                        request.setId(getIntSafe(cursor, DatabaseHelper.COLUMN_ID));
                        request.setType(getStringSafe(cursor, DatabaseHelper.COLUMN_TYPE));
                        request.setClientName(getStringSafe(cursor, DatabaseHelper.COLUMN_CLIENT_NAME));
                        request.setCarModel(getStringSafe(cursor, DatabaseHelper.COLUMN_CAR_MODEL));
                        request.setColor(getStringSafe(cursor, DatabaseHelper.COLUMN_COLOR));
                        request.setDescription(getStringSafe(cursor, DatabaseHelper.COLUMN_DESCRIPTION));
                        request.setDate(getStringSafe(cursor, DatabaseHelper.COLUMN_DATE));
                        request.setTime(getStringSafe(cursor, DatabaseHelper.COLUMN_TIME));
                        request.setStatus(getStringSafe(cursor, DatabaseHelper.COLUMN_STATUS));
                        request.setCost(getDoubleSafe(cursor, DatabaseHelper.COLUMN_COST));
                        requests.add(request);
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        db.close();
        return requests;
    }

    // ОБНОВЛЕНИЕ ЗАЯВКИ
    public boolean updateRequest(Request request) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CLIENT_NAME, request.getClientName());
        values.put(DatabaseHelper.COLUMN_CAR_MODEL, request.getCarModel());
        values.put(DatabaseHelper.COLUMN_COLOR, request.getColor());
        values.put(DatabaseHelper.COLUMN_DESCRIPTION, request.getDescription());
        values.put(DatabaseHelper.COLUMN_COST, request.getCost());
        values.put(DatabaseHelper.COLUMN_STATUS, request.getStatus());

        int result = db.update(DatabaseHelper.TABLE_REQUESTS, values,
                DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(request.getId())});
        db.close();
        return result > 0;
    }

    // УДАЛЕНИЕ ЗАЯВКИ
    public boolean deleteRequest(int requestId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete(DatabaseHelper.TABLE_REQUESTS,
                DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(requestId)});
        db.close();
        return result > 0;
    }

    // ПОЛУЧЕНИЕ ЗАЯВКИ ПО ID
    public Request getRequestById(int requestId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Request request = null;

        Cursor cursor = db.query(DatabaseHelper.TABLE_REQUESTS, null,
                DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(requestId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            request = new Request();
            request.setId(getIntSafe(cursor, DatabaseHelper.COLUMN_ID));
            request.setType(getStringSafe(cursor, DatabaseHelper.COLUMN_TYPE));
            request.setClientName(getStringSafe(cursor, DatabaseHelper.COLUMN_CLIENT_NAME));
            request.setCarModel(getStringSafe(cursor, DatabaseHelper.COLUMN_CAR_MODEL));
            request.setColor(getStringSafe(cursor, DatabaseHelper.COLUMN_COLOR));
            request.setDescription(getStringSafe(cursor, DatabaseHelper.COLUMN_DESCRIPTION));
            request.setDate(getStringSafe(cursor, DatabaseHelper.COLUMN_DATE));
            request.setTime(getStringSafe(cursor, DatabaseHelper.COLUMN_TIME));
            request.setStatus(getStringSafe(cursor, DatabaseHelper.COLUMN_STATUS));
            request.setCost(getDoubleSafe(cursor, DatabaseHelper.COLUMN_COST));
            cursor.close();
        }
        db.close();
        return request;
    }

    // Статистика по типам и статусам
    public int getRequestCount(String type, String status) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COLUMN_TYPE + " = ? AND " + DatabaseHelper.COLUMN_STATUS + " = ?";
        String[] selectionArgs = {type, status};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_REQUESTS,
                new String[]{"COUNT(*)"},
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    // Общая стоимость по типу и статусу
    public double getTotalCost(String type, String status) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COLUMN_TYPE + " = ? AND " + DatabaseHelper.COLUMN_STATUS + " = ?";
        String[] selectionArgs = {type, status};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_REQUESTS,
                new String[]{"SUM(" + DatabaseHelper.COLUMN_COST + ")"},
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        double total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        db.close();
        return total;
    }

    // Общее количество заявок по типу
    public int getTotalRequestCount(String type) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COLUMN_TYPE + " = ?";
        String[] selectionArgs = {type};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_REQUESTS,
                new String[]{"COUNT(*)"},
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }
}
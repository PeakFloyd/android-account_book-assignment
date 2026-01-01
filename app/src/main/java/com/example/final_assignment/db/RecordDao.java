package com.example.final_assignment.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.final_assignment.bean.RecordBean;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据访问对象 (多用户版本)
 */
public class RecordDao {

    private DatabaseHelper dbHelper;
    private int currentUserId;  // 当前登录用户ID

    public RecordDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * 设置当前用户ID
     */
    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    /**
     * 添加一条记录
     */
    public long insertRecord(RecordBean record) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_USER_ID_FK, currentUserId);  // 关联用户
        values.put(DatabaseHelper.COLUMN_TYPE, record.getType());
        values.put(DatabaseHelper.COLUMN_CATEGORY, record.getCategory());
        values.put(DatabaseHelper.COLUMN_AMOUNT, record.getAmount());
        values.put(DatabaseHelper.COLUMN_TIME, record.getTime());
        values.put(DatabaseHelper.COLUMN_REMARK, record.getRemark());

        long result = db.insert(DatabaseHelper.TABLE_RECORDS, null, values);
        db.close();
        return result;
    }

    /**
     * 删除一条记录
     */
    public int deleteRecord(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // 只能删除当前用户的记录
        int result = db.delete(DatabaseHelper.TABLE_RECORDS,
                DatabaseHelper.COLUMN_ID + "=? AND " + DatabaseHelper.COLUMN_USER_ID_FK + "=?",
                new String[]{String.valueOf(id), String.valueOf(currentUserId)});
        db.close();
        return result;
    }

    /**
     * 更新一条记录
     */
    public int updateRecord(RecordBean record) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TYPE, record.getType());
        values.put(DatabaseHelper.COLUMN_CATEGORY, record.getCategory());
        values.put(DatabaseHelper.COLUMN_AMOUNT, record.getAmount());
        values.put(DatabaseHelper.COLUMN_TIME, record.getTime());
        values.put(DatabaseHelper.COLUMN_REMARK, record.getRemark());

        // 只能更新当前用户的记录
        int result = db.update(DatabaseHelper.TABLE_RECORDS, values,
                DatabaseHelper.COLUMN_ID + "=? AND " + DatabaseHelper.COLUMN_USER_ID_FK + "=?",
                new String[]{String.valueOf(record.getId()), String.valueOf(currentUserId)});
        db.close();
        return result;
    }

    /**
     * 查询当前用户的所有记录
     */
    public List<RecordBean> getAllRecords() {
        List<RecordBean> records = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // 只查询当前用户的记录
        Cursor cursor = db.query(DatabaseHelper.TABLE_RECORDS, null,
                DatabaseHelper.COLUMN_USER_ID_FK + "=?",
                new String[]{String.valueOf(currentUserId)},
                null, null, DatabaseHelper.COLUMN_TIME + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                RecordBean record = new RecordBean();
                record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
                record.setType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)));
                record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY)));
                record.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT)));
                record.setTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME)));
                record.setRemark(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_REMARK)));
                records.add(record);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return records;
    }

    /**
     * 根据ID查询单条记录
     */
    public RecordBean getRecordById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // 只能查询当前用户的记录
        Cursor cursor = db.query(DatabaseHelper.TABLE_RECORDS, null,
                DatabaseHelper.COLUMN_ID + "=? AND " + DatabaseHelper.COLUMN_USER_ID_FK + "=?",
                new String[]{String.valueOf(id), String.valueOf(currentUserId)},
                null, null, null);

        RecordBean record = null;
        if (cursor != null && cursor.moveToFirst()) {
            record = new RecordBean();
            record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
            record.setType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)));
            record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY)));
            record.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT)));
            record.setTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME)));
            record.setRemark(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_REMARK)));
            cursor.close();
        }
        db.close();
        return record;
    }

    /**
     * 计算总支出
     */
    public double getTotalExpense() {
        return getTotalAmount("支出");
    }

    /**
     * 计算总收入
     */
    public double getTotalIncome() {
        return getTotalAmount("收入");
    }

    /**
     * 计算指定类型的总金额
     */
    private double getTotalAmount(String type) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT SUM(" + DatabaseHelper.COLUMN_AMOUNT + ") FROM " +
                DatabaseHelper.TABLE_RECORDS + " WHERE " + DatabaseHelper.COLUMN_TYPE + "=? AND " +
                DatabaseHelper.COLUMN_USER_ID_FK + "=?";
        Cursor cursor = db.rawQuery(sql, new String[]{type, String.valueOf(currentUserId)});

        double total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        db.close();
        return total;
    }
}
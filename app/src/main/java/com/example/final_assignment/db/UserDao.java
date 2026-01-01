package com.example.final_assignment.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.final_assignment.bean.UserBean;

/**
 * 用户数据访问对象
 */
public class UserDao {

    private DatabaseHelper dbHelper;

    public UserDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * 注册用户
     * @param user 用户对象
     * @return 插入的行ID (成功) 或 -1 (失败)
     */
    public long register(UserBean user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 检查用户名是否已存在
        if (isUsernameExists(user.getUsername())) {
            db.close();
            return -2; // -2 表示用户名已存在
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_USER_USERNAME, user.getUsername());
        values.put(DatabaseHelper.COLUMN_USER_PASSWORD, user.getPassword());

        long result = db.insert(DatabaseHelper.TABLE_USERS, null, values);
        Log.e("1","1");

        db.close();
        return result;
    }

    /**
     * 登录验证
     * @param username 用户名
     * @param password 密码
     * @return 用户对象 (成功) 或 null (失败)
     */
    public UserBean login(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.COLUMN_USER_USERNAME + "=? AND " +
                        DatabaseHelper.COLUMN_USER_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);

        UserBean user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new UserBean();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_USERNAME)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PASSWORD)));
            cursor.close();
        }
        db.close();
        return user;
    }

    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return true-存在, false-不存在
     */
    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.COLUMN_USER_USERNAME + "=?",
                new String[]{username},
                null, null, null);

        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) {
            cursor.close();
        }
//        db.close();
        return exists;
    }

    /**
     * 根据ID获取用户
     * @param userId 用户ID
     * @return 用户对象
     */
    public UserBean getUserById(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        UserBean user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new UserBean();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_USERNAME)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PASSWORD)));
            cursor.close();
        }
        db.close();
        return user;
    }
}
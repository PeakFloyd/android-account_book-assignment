package com.example.final_assignment.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * 数据库辅助类 (多用户版本)
 * 负责数据库的创建和版本管理
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "finance.db";
    private static final int DATABASE_VERSION = 2;  // 版本升级到2

    // 用户表
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_USERNAME = "username";
    public static final String COLUMN_USER_PASSWORD = "password";

    // 记录表
    public static final String TABLE_RECORDS = "records";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USER_ID_FK = "user_id";  // 外键
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_REMARK = "remark";

    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建用户表
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COLUMN_USER_PASSWORD + " TEXT NOT NULL"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // 创建记录表 (添加user_id外键)
        String CREATE_RECORDS_TABLE = "CREATE TABLE " + TABLE_RECORDS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_ID_FK + " INTEGER NOT NULL, "
                + COLUMN_TYPE + " TEXT NOT NULL, "
                + COLUMN_CATEGORY + " TEXT NOT NULL, "
                + COLUMN_AMOUNT + " REAL NOT NULL, "
                + COLUMN_TIME + " TEXT NOT NULL, "
                + COLUMN_REMARK + " TEXT, "
                + "FOREIGN KEY(" + COLUMN_USER_ID_FK + ") REFERENCES "
                + TABLE_USERS + "(" + COLUMN_USER_ID + ")"
                + ")";
        db.execSQL(CREATE_RECORDS_TABLE);

        // 插入测试用户
        insertTestUser(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // 从版本1升级到版本2
            // 创建用户表
            String CREATE_USERS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " ("
                    + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_USER_USERNAME + " TEXT NOT NULL UNIQUE, "
                    + COLUMN_USER_PASSWORD + " TEXT NOT NULL"
                    + ")";
            db.execSQL(CREATE_USERS_TABLE);

            // 如果记录表已存在，需要添加user_id列
            db.execSQL("ALTER TABLE " + TABLE_RECORDS + " ADD COLUMN "
                    + COLUMN_USER_ID_FK + " INTEGER DEFAULT 1");

            // 插入测试用户
            insertTestUser(db);
        }
    }

    /**
     * 插入测试用户
     */
    private void insertTestUser(SQLiteDatabase db) {
        // 插入admin用户 (ID将是1)
        db.execSQL("INSERT INTO " + TABLE_USERS + " VALUES(null, 'admin', '123456')");

        // 插入测试数据 (关联到admin用户)
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " VALUES(null, 1, '支出', '餐饮', 35.5, '2024-12-14 12:30', '午餐')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " VALUES(null, 1, '支出', '交通', 12.0, '2024-12-14 08:15', '地铁')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " VALUES(null, 1, '收入', '工资', 5000.0, '2024-12-01 10:00', '十二月工资')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " VALUES(null, 1, '支出', '购物', 299.0, '2024-12-13 15:20', '买衣服')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " VALUES(null, 1, '支出', '娱乐', 80.0, '2024-12-12 20:00', '电影票')");
    }
}
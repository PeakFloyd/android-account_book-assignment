package com.example.final_assignment.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.final_assignment.R;
import com.example.final_assignment.bean.RecordBean;
import com.example.final_assignment.db.RecordDao;
import com.example.final_assignment.utils.DateUtil;
import com.example.final_assignment.utils.UserManager;

import java.util.Calendar;

/**
 * 添加/编辑记录页面
 * 演示控件使用、数据收集、数据回传
 */
public class AddRecordActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private RadioButton rbExpense;
    private RadioButton rbIncome;
    private Spinner spinnerCategory;
    private EditText etAmount;
    private Button btnSelectDate;
    private Button btnSelectTime;
    private TextView tvSelectedDateTime;
    private EditText etRemark;
    private Button btnSave;

    private RecordDao recordDao;

    // 支出分类
    private String[] expenseCategories = {"餐饮", "交通", "购物", "娱乐", "医疗", "其他"};

    // 收入分类
    private String[] incomeCategories = {"工资", "奖金", "投资", "其他"};

    // 当前选择的日期时间
    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;
    private int selectedHour;
    private int selectedMinute;

    // 编辑模式相关
    private boolean isEditMode = false;
    private int editRecordId = -1;
    private RecordBean editRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_record);

        // 检查是否为编辑模式
        checkEditMode();

        // 初始化
        initViews();
        initData();
        setListeners();

        // 如果是编辑模式，填充数据
        if (isEditMode) {
            fillEditData();
        }
    }

    /**
     * 检查是否为编辑模式
     */
    private void checkEditMode() {
        editRecordId = getIntent().getIntExtra("edit_record_id", -1);
        if (editRecordId != -1) {
            isEditMode = true;
            setTitle("编辑账单");
        } else {
            setTitle("添加账单");
        }
    }

    /**
     * 初始化控件
     */
    private void initViews() {
        rgType = findViewById(R.id.rg_type);
        rbExpense = findViewById(R.id.rb_expense);
        rbIncome = findViewById(R.id.rb_income);
        spinnerCategory = findViewById(R.id.spinner_category);
        etAmount = findViewById(R.id.et_amount);
        btnSelectDate = findViewById(R.id.btn_select_date);
        btnSelectTime = findViewById(R.id.btn_select_time);
        tvSelectedDateTime = findViewById(R.id.tv_selected_datetime);
        etRemark = findViewById(R.id.et_remark);
        btnSave = findViewById(R.id.btn_save);
    }

    /**
     * 初始化数据
     */
    private void initData() {
        recordDao = new RecordDao(this);
        recordDao.setCurrentUserId(UserManager.getInstance().getCurrentUserId());

        // 初始化日期时间为当前时间
        Calendar calendar = Calendar.getInstance();
        selectedYear = calendar.get(Calendar.YEAR);
        selectedMonth = calendar.get(Calendar.MONTH);
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);
        selectedHour = calendar.get(Calendar.HOUR_OF_DAY);
        selectedMinute = calendar.get(Calendar.MINUTE);
        updateDateTimeDisplay();

        // 初始化Spinner为支出分类
        updateCategorySpinner(true);
    }

    /**
     * 填充编辑数据
     */
    private void fillEditData() {
        editRecord = recordDao.getRecordById(editRecordId);
        if (editRecord == null) {
            Toast.makeText(this, "记录不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 设置类型
        if ("支出".equals(editRecord.getType())) {
            rbExpense.setChecked(true);
            updateCategorySpinner(true);
        } else {
            rbIncome.setChecked(true);
            updateCategorySpinner(false);
        }

        // 设置分类
        String[] categories = "支出".equals(editRecord.getType()) ? expenseCategories : incomeCategories;
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(editRecord.getCategory())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }

        // 设置金额
        etAmount.setText(String.valueOf(editRecord.getAmount()));

        // 设置时间
        String time = editRecord.getTime();
        try {
            String[] parts = time.split(" ");
            String[] dateParts = parts[0].split("-");
            String[] timeParts = parts[1].split(":");

            selectedYear = Integer.parseInt(dateParts[0]);
            selectedMonth = Integer.parseInt(dateParts[1]) - 1;
            selectedDay = Integer.parseInt(dateParts[2]);
            selectedHour = Integer.parseInt(timeParts[0]);
            selectedMinute = Integer.parseInt(timeParts[1]);

            updateDateTimeDisplay();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 设置备注
        etRemark.setText(editRecord.getRemark());

        // 修改按钮文字
        btnSave.setText("更新");
    }

    /**
     * 设置监听器
     */
    private void setListeners() {
        // 类型切换监听
        rgType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rb_expense) {
                    updateCategorySpinner(true);
                } else {
                    updateCategorySpinner(false);
                }
            }
        });

        // 日期选择按钮
        btnSelectDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // 时间选择按钮
        btnSelectTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        // 保存按钮
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveRecord();
            }
        });
    }

    /**
     * 更新分类Spinner
     * @param isExpense 是否为支出
     */
    private void updateCategorySpinner(boolean isExpense) {
        String[] categories = isExpense ? expenseCategories : incomeCategories;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    /**
     * 显示日期选择器
     */
    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        selectedYear = year;
                        selectedMonth = month;
                        selectedDay = dayOfMonth;
                        updateDateTimeDisplay();
                    }
                }, selectedYear, selectedMonth, selectedDay);
        dialog.show();
    }

    /**
     * 显示时间选择器
     */
    private void showTimePicker() {
        TimePickerDialog dialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        selectedHour = hourOfDay;
                        selectedMinute = minute;
                        updateDateTimeDisplay();
                    }
                }, selectedHour, selectedMinute, true);
        dialog.show();
    }

    /**
     * 更新日期时间显示
     */
    private void updateDateTimeDisplay() {
        String dateTime = DateUtil.buildDateTime(selectedYear, selectedMonth, selectedDay,
                selectedHour, selectedMinute);
        tvSelectedDateTime.setText(dateTime);
    }

    /**
     * 保存记录
     */
    private void saveRecord() {
        // 获取类型
        String type = rbExpense.isChecked() ? "支出" : "收入";

        // 获取分类
        String category = spinnerCategory.getSelectedItem().toString();

        // 获取金额
        String amountStr = etAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "请输入金额", Toast.LENGTH_SHORT).show();
            return;
        }
        double amount = Double.parseDouble(amountStr);
        if (amount <= 0) {
            Toast.makeText(this, "金额必须大于0", Toast.LENGTH_SHORT).show();
            return;
        }

        // 获取时间
        String time = tvSelectedDateTime.getText().toString();

        // 获取备注
        String remark = etRemark.getText().toString().trim();
        if (TextUtils.isEmpty(remark)) {
            remark = "无备注";
        }

        // 创建或更新记录对象
        if (isEditMode) {
            // 编辑模式 - 更新记录
            editRecord.setType(type);
            editRecord.setCategory(category);
            editRecord.setAmount(amount);
            editRecord.setTime(time);
            editRecord.setRemark(remark);

            int result = recordDao.updateRecord(editRecord);
            if (result > 0) {
                Toast.makeText(this, "更新成功", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "更新失败", Toast.LENGTH_SHORT).show();
            }
        } else {
            // 添加模式 - 插入新记录
            RecordBean record = new RecordBean(type, category, amount, time, remark);
            long result = recordDao.insertRecord(record);
            if (result != -1) {
                Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
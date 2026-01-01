package com.example.final_assignment.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.final_assignment.R;
import com.example.final_assignment.bean.RecordBean;
import com.example.final_assignment.db.RecordDao;
import com.example.final_assignment.utils.UserManager;

/**
 * 详情页面 (完整版)
 * 演示数据传递、对话框、删除操作、编辑跳转
 */
public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailAmount;
    private TextView tvDetailType;
    private TextView tvDetailCategory;
    private TextView tvDetailTime;
    private TextView tvDetailRemark;
    private Button btnEdit;
    private Button btnDelete;

    private RecordDao recordDao;
    private RecordBean currentRecord;
    private int recordId;

    private static final int REQUEST_CODE_EDIT = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // 接收传递的记录ID
        Intent intent = getIntent();
        recordId = intent.getIntExtra("record_id", -1);

        if (recordId == -1) {
            Toast.makeText(this, "数据错误", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 初始化
        initViews();
        initData();
        setListeners();
    }

    /**
     * 初始化控件
     */
    private void initViews() {
        tvDetailAmount = findViewById(R.id.tv_detail_amount);
        tvDetailType = findViewById(R.id.tv_detail_type);
        tvDetailCategory = findViewById(R.id.tv_detail_category);
        tvDetailTime = findViewById(R.id.tv_detail_time);
        tvDetailRemark = findViewById(R.id.tv_detail_remark);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);
    }

    /**
     * 初始化数据
     */
    private void initData() {
        recordDao = new RecordDao(this);
        recordDao.setCurrentUserId(UserManager.getInstance().getCurrentUserId());

        loadRecordData();
    }

    /**
     * 加载记录数据
     */
    private void loadRecordData() {
        // 根据ID查询记录
        currentRecord = recordDao.getRecordById(recordId);

        if (currentRecord == null) {
            Toast.makeText(this, "记录不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 显示数据
        displayRecord();
    }

    /**
     * 显示记录数据
     */
    private void displayRecord() {
        // 设置金额和颜色
        String amountText;
        int color;
        if ("支出".equals(currentRecord.getType())) {
            amountText = "-" + String.format("%.2f", currentRecord.getAmount());
            color = getResources().getColor(android.R.color.holo_red_dark);
        } else {
            amountText = "+" + String.format("%.2f", currentRecord.getAmount());
            color = getResources().getColor(android.R.color.holo_green_dark);
        }
        tvDetailAmount.setText(amountText);
        tvDetailAmount.setTextColor(color);

        // 设置其他信息
        tvDetailType.setText(currentRecord.getType());
        tvDetailCategory.setText(currentRecord.getCategory());
        tvDetailTime.setText(currentRecord.getTime());
        tvDetailRemark.setText(currentRecord.getRemark());
    }

    /**
     * 设置监听器
     */
    private void setListeners() {
        // 编辑按钮 - 跳转到AddRecordActivity进行编辑
        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editRecord();
            }
        });

        // 删除按钮
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteDialog();
            }
        });
    }

    /**
     * 编辑记录 - 跳转到AddRecordActivity
     */
    private void editRecord() {
        Intent intent = new Intent(DetailActivity.this, AddRecordActivity.class);
        // 传递记录ID，标识为编辑模式
        intent.putExtra("edit_record_id", recordId);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
    }

    /**
     * 显示删除确认对话框
     */
    private void showDeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("删除确认");
        builder.setMessage("确定要删除这条记录吗?");
        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteRecord();
            }
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    /**
     * 删除记录
     */
    private void deleteRecord() {
        int result = recordDao.deleteRecord(recordId);
        if (result > 0) {
            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
            // 返回结果给主界面
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 处理编辑返回结果
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_EDIT && resultCode == RESULT_OK) {
            // 编辑成功，刷新显示
            loadRecordData();
            Toast.makeText(this, "编辑成功", Toast.LENGTH_SHORT).show();

            // 通知MainActivity刷新数据
            setResult(RESULT_OK);
        }
    }
}
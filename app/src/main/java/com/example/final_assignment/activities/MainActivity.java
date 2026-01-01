package com.example.final_assignment.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.final_assignment.R;
import com.example.final_assignment.adapter.RecordAdapter;
import com.example.final_assignment.bean.RecordBean;
import com.example.final_assignment.db.RecordDao;
import com.example.final_assignment.utils.MusicManager;
import com.example.final_assignment.utils.UserManager;

import java.util.List;

/**
 * 主界面 (多用户版本 + 侧边栏)
 */
public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvEmpty;
    private ListView lvRecords;
    private Button btnAdd;
    private Button btnMenu;
    private Button btnMusicControl;

    // 侧边栏控件
    private TextView tvDrawerUsername;
    private TextView tvDrawerIncome;
    private TextView tvDrawerExpense;
    private Button btnLogout;

    private RecordDao recordDao;
    private RecordAdapter adapter;
    private List<RecordBean> recordList;
    private MusicManager musicManager;
    private UserManager userManager;

    private static final int REQUEST_CODE_ADD = 1001;
    private static final int REQUEST_CODE_DETAIL = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userManager = UserManager.getInstance();

        // 检查是否已登录
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        initData();

        musicManager = MusicManager.getInstance();
        updateMusicButton();

        setListeners();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        tvTotalIncome = findViewById(R.id.tv_total_income);
        tvTotalExpense = findViewById(R.id.tv_total_expense);
        tvEmpty = findViewById(R.id.tv_empty);
        lvRecords = findViewById(R.id.lv_records);
        btnAdd = findViewById(R.id.btn_add);
        btnMenu = findViewById(R.id.btn_menu);
        btnMusicControl = findViewById(R.id.btn_music_control);

        // 侧边栏控件 - 需要通过 drawer_layout 找到侧边栏视图
        View drawerView = findViewById(R.id.drawer_menu);
        if (drawerView != null) {
            tvDrawerUsername = drawerView.findViewById(R.id.tv_drawer_username);
            tvDrawerIncome = drawerView.findViewById(R.id.tv_drawer_income);
            tvDrawerExpense = drawerView.findViewById(R.id.tv_drawer_expense);
            btnLogout = drawerView.findViewById(R.id.btn_logout);
        }
    }

    private void initData() {
        recordDao = new RecordDao(this);
        // 设置当前用户ID
        recordDao.setCurrentUserId(userManager.getCurrentUserId());

        loadRecords();
        updateDrawerInfo();
    }

    private void loadRecords() {
        recordList = recordDao.getAllRecords();

        if (adapter == null) {
            adapter = new RecordAdapter(this, recordList);
            lvRecords.setAdapter(adapter);
        } else {
            adapter.updateData(recordList);
        }

        updateSummary();

        if (recordList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            lvRecords.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            lvRecords.setVisibility(View.VISIBLE);
        }
    }

    private void updateSummary() {
        double totalIncome = recordDao.getTotalIncome();
        double totalExpense = recordDao.getTotalExpense();

        tvTotalIncome.setText(String.format("%.2f", totalIncome));
        tvTotalExpense.setText(String.format("%.2f", totalExpense));
    }

    /**
     * 更新侧边栏信息
     */
    private void updateDrawerInfo() {
        tvDrawerUsername.setText(userManager.getCurrentUsername());

        double totalIncome = recordDao.getTotalIncome();
        double totalExpense = recordDao.getTotalExpense();

        tvDrawerIncome.setText(String.format("%.2f", totalIncome));
        tvDrawerExpense.setText(String.format("%.2f", totalExpense));
    }

    private void updateMusicButton() {
        if (musicManager.isPlaying()) {
            btnMusicControl.setText("🎵 音乐:开启");
            btnMusicControl.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            btnMusicControl.setText("🎵 音乐:关闭");
            btnMusicControl.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }
    }

    private void setListeners() {
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddRecordActivity.class);
                startActivityForResult(intent, REQUEST_CODE_ADD);
            }
        });

        // 菜单按钮 - 打开侧边栏
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        btnMusicControl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                musicManager.toggleMusic(MainActivity.this);
                updateMusicButton();

                String status = musicManager.isPlaying() ? "已开启" : "已关闭";
                Toast.makeText(MainActivity.this, "背景音乐" + status, Toast.LENGTH_SHORT).show();
            }
        });

        // 登出按钮
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        lvRecords.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                RecordBean record = recordList.get(position);

                Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                intent.putExtra("record_id", record.getId());
                startActivityForResult(intent, REQUEST_CODE_DETAIL);
            }
        });
    }

    /**
     * 登出
     */
    private void logout() {
        // 停止音乐
        musicManager.stopMusic(this);

        // 清除用户信息
        userManager.logout();

        // 返回登录页面
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);

        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            loadRecords();
            updateDrawerInfo();

            if (requestCode == REQUEST_CODE_ADD) {
                Toast.makeText(this, "添加成功", Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_CODE_DETAIL) {
                Toast.makeText(this, "操作完成", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
        updateDrawerInfo();
        updateMusicButton();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isFinishing()) {
            musicManager.stopMusic(this);
        }
    }

    @Override
    public void onBackPressed() {
        // 如果侧边栏打开，先关闭侧边栏
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
package com.example.final_assignment.activities;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.util.Log;

import com.example.final_assignment.R;

/**
 * 音乐播放服务 (优化版)
 * 展示Service组件的使用和生命周期
 */
public class MusicService extends Service {

    private static final String TAG = "MusicService";
    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: 服务创建");

        try {
            // 初始化MediaPlayer
            mediaPlayer = MediaPlayer.create(this, R.raw.bgm);
            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true); // 设置循环播放
                Log.d(TAG, "MediaPlayer初始化成功");
            } else {
                Log.e(TAG, "MediaPlayer创建失败");
            }
        } catch (Exception e) {
            Log.e(TAG, "音乐初始化错误: " + e.getMessage());
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand: 服务启动");

        // 开始播放音乐
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            try {
                mediaPlayer.start();
                Log.d(TAG, "音乐开始播放");
            } catch (Exception e) {
                Log.e(TAG, "音乐播放错误: " + e.getMessage());
            }
        }

        // 如果服务被系统杀死后重启,不会重新传递Intent
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: 服务销毁");

        // 停止并释放MediaPlayer资源
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
                Log.d(TAG, "音乐播放器已释放");
            } catch (Exception e) {
                Log.e(TAG, "停止音乐错误: " + e.getMessage());
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        // 此服务不支持绑定
        return null;
    }
}
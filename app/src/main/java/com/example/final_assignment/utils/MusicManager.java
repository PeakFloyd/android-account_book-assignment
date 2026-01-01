package com.example.final_assignment.utils;

import android.content.Context;
import android.content.Intent;
import com.example.final_assignment.service.MusicService;

/**
 * 音乐管理器 - 单例模式
 * 统一管理整个应用的背景音乐状态
 */
public class MusicManager {

    private static MusicManager instance;
    private boolean isPlaying = false;

    private MusicManager() {}

    /**
     * 获取单例对象
     */
    public static MusicManager getInstance() {
        if (instance == null) {
            instance = new MusicManager();
        }
        return instance;
    }

    /**
     * 启动音乐
     */
    public void startMusic(Context context) {
        if (!isPlaying) {
            Intent intent = new Intent(context, MusicService.class);
            context.startService(intent);
            isPlaying = true;
        }
    }

    /**
     * 停止音乐
     */
    public void stopMusic(Context context) {
        if (isPlaying) {
            Intent intent = new Intent(context, MusicService.class);
            context.stopService(intent);
            isPlaying = false;
        }
    }

    /**
     * 获取播放状态
     */
    public boolean isPlaying() {
        return isPlaying;
    }

    /**
     * 切换音乐状态 (开/关)
     */
    public void toggleMusic(Context context) {
        if (isPlaying) {
            stopMusic(context);
        } else {
            startMusic(context);
        }
    }
}
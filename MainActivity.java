package com.example.usage_stats;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private static final int MY_PERMISSIONS_REQUEST_PACKAGE_USAGE_STATS = 100;
    private ListView listView;
    private UsageStatsManager usageStatsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        listView = findViewById(R.id.listView);
        
        // 检查是否有PACKAGE_USAGE_STATS权限
        if (!hasUsageStatsPermission()) {
            // 如果没有权限，跳转到设置页面让用户授权
            requestUsageStatsPermission();
        } else {
            // 如果有权限，获取应用使用统计信息
            getAppUsageStats();
        }
    }

    // 检查是否有PACKAGE_USAGE_STATS权限
    private boolean hasUsageStatsPermission() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = 0;
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT) {
            mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(), getPackageName());
        }
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    // 请求PACKAGE_USAGE_STATS权限
    private void requestUsageStatsPermission() {
        Intent intent = new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
        startActivityForResult(intent, MY_PERMISSIONS_REQUEST_PACKAGE_USAGE_STATS);
    }

    // 获取应用使用统计信息
    private void getAppUsageStats() {
        usageStatsManager = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        
        // 获取今天的开始时间和结束时间
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startTime = calendar.getTimeInMillis();
        long endTime = System.currentTimeMillis();
        
        // 查询应用使用统计信息
        List<android.app.usage.UsageStats> usageStatsList = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY, startTime, endTime);
        
        // 过滤掉使用时间为0的应用，并按使用时间降序排序
        List<AppUsageInfo> appUsageInfoList = new ArrayList<>();
        if (usageStatsList != null && !usageStatsList.isEmpty()) {
            for (android.app.usage.UsageStats usageStats : usageStatsList) {
                if (usageStats.getTotalTimeInForeground() > 0) {
                    try {
                        // 获取应用名称和图标
                        PackageManager packageManager = getPackageManager();
                        ApplicationInfo appInfo = packageManager.getApplicationInfo(
                                usageStats.getPackageName(), 0);
                        String appName = packageManager.getApplicationLabel(appInfo).toString();
                        
                        // 添加到列表中
                        appUsageInfoList.add(new AppUsageInfo(
                                appName,
                                usageStats.getPackageName(),
                                usageStats.getTotalTimeInForeground()
                        ));
                    } catch (PackageManager.NameNotFoundException e) {
                        e.printStackTrace();
                    }
                }
            }
            
            // 按使用时间降序排序
            Collections.sort(appUsageInfoList, new Comparator<AppUsageInfo>() {
                @Override
                public int compare(AppUsageInfo o1, AppUsageInfo o2) {
                    return Long.compare(o2.getUsageTime(), o1.getUsageTime());
                }
            });
            
            // 显示应用使用统计信息
            displayAppUsageStats(appUsageInfoList);
        } else {
            Toast.makeText(this, "没有获取到应用使用统计信息", Toast.LENGTH_SHORT).show();
        }
    }

    // 显示应用使用统计信息
    private void displayAppUsageStats(List<AppUsageInfo> appUsageInfoList) {
        List<String> appUsageStrings = new ArrayList<>();
        
        for (AppUsageInfo appUsageInfo : appUsageInfoList) {
            long usageTime = appUsageInfo.getUsageTime();
            String usageTimeString = formatDuration(usageTime);
            appUsageStrings.add(appUsageInfo.getAppName() + " (" + 
                    appUsageInfo.getPackageName() + ")\n使用时间: " + usageTimeString);
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, appUsageStrings);
        listView.setAdapter(adapter);
    }

    // 格式化时间（毫秒）为小时:分钟:秒格式
    private String formatDuration(long millis) {
        long hours = TimeUnit.MILLISECONDS.toHours(millis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) - TimeUnit.HOURS.toMinutes(hours);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(minutes);
        
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == MY_PERMISSIONS_REQUEST_PACKAGE_USAGE_STATS) {
            // 检查用户是否授权
            if (hasUsageStatsPermission()) {
                // 如果用户授权，获取应用使用统计信息
                getAppUsageStats();
            } else {
                // 如果用户未授权，显示提示信息
                Toast.makeText(this, "需要授权才能获取应用使用统计信息", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 应用使用信息类
    private static class AppUsageInfo {
        private String appName;
        private String packageName;
        private long usageTime; // 单位：毫秒

        public AppUsageInfo(String appName, String packageName, long usageTime) {
            this.appName = appName;
            this.packageName = packageName;
            this.usageTime = usageTime;
        }

        public String getAppName() {
            return appName;
        }

        public String getPackageName() {
            return packageName;
        }

        public long getUsageTime() {
            return usageTime;
        }
    }
}
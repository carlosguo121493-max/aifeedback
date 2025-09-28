# Android应用使用统计示例

这个项目演示了如何使用Android的UsageStatsManager API来查询并获取今天（当前自然日）设备上各个应用的使用时间数据。

## 功能说明

这个示例应用程序可以：
1. 检查是否有`PACKAGE_USAGE_STATS`权限
2. 如果没有权限，引导用户到系统设置页面授权
3. 获取今天（从00:00开始到当前时间）所有应用的使用统计信息
4. 按使用时间从长到短排序并显示应用名称、包名和使用时间

## 代码结构

1. **MainActivity.java** - 主要的活动类，包含了权限检查、获取使用统计信息和显示结果的逻辑
2. **activity_main.xml** - 布局文件，定义了显示应用使用统计信息的界面
3. **AndroidManifest.xml** - 应用清单文件，声明了所需的权限和组件
4. **strings.xml** - 字符串资源文件，存储应用程序的字符串资源

## 关键代码说明

### 权限检查

应用需要`PACKAGE_USAGE_STATS`权限才能访问应用使用统计信息。这个权限是一个系统级权限，用户必须手动在系统设置中授权。代码中使用了`AppOpsManager`来检查是否有权限：

```java
private boolean hasUsageStatsPermission() {
    AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
    int mode = 0;
    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT) {
        mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());
    }
    return mode == AppOpsManager.MODE_ALLOWED;
}
```

### 获取应用使用统计信息

使用`UsageStatsManager`的`queryUsageStats`方法获取应用使用统计信息：

```java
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
```

### 按使用时间排序

代码中使用`Collections.sort`方法按使用时间从长到短排序应用：

```java
// 按使用时间降序排序
Collections.sort(appUsageInfoList, new Comparator<AppUsageInfo>() {
    @Override
    public int compare(AppUsageInfo o1, AppUsageInfo o2) {
        return Long.compare(o2.getUsageTime(), o1.getUsageTime());
    }
});
```

## 使用方法

1. 将这些文件添加到你的Android项目中
2. 在Android Studio中构建并运行应用程序
3. 应用程序会提示你授予使用统计访问权限
4. 在系统设置中授予权限后，应用程序将显示今天所有应用的使用时间统计信息

## 注意事项

- `PACKAGE_USAGE_STATS`权限是一个系统级权限，需要用户手动在系统设置中授权
- 这个示例只显示了今天（从00:00开始到当前时间）的应用使用统计信息
- 如果设备上没有应用使用统计信息，或者没有获取到权限，应用程序会显示相应的提示信息

## 兼容性

这个示例适用于Android 5.0（API级别21）及以上版本，因为UsageStatsManager API是在Android 5.0中引入的。
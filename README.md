# LookLog Android

衣橱笔记 — LookLog iOS 版的 Android 复刻。完全本地存储，无需注册，极简设计。

## 功能

- **拍照记录**：CameraX 拍照，AI 自动抠图（ML Kit Subject Segmentation）
- **品类识别**：ML Kit Image Labeling 自动识别衣物品类
- **衣橱管理**：按品类筛选，支持搜索
- **穿搭记录**：每日穿搭打卡，记录穿着次数
- **统计分析**：穿着次数、实际成本（价格÷穿着次数）、品类分布
- **本地隐私**：Room 数据库本地存储，图片存储在应用私有目录

## 构建

### 前置要求

- Android Studio Hedgehog（2023.1.1）或更高
- JDK 17
- Android SDK 34

### 步骤

1. 生成 Gradle Wrapper（如果没有 `gradlew` 文件）：
   ```
   gradle wrapper --gradle-version 8.6
   ```

2. 用 Android Studio 打开 `D:/Wardrobe` 目录

3. 等待 Gradle 同步完成

4. 连接 Android 设备（或启动模拟器，需 Android 8.0+）

5. 点击 Run 或执行：
   ```
   ./gradlew installDebug
   ```

## 项目结构

```
app/src/main/java/com/looklog/wardrobe/
├── LookLogApp.kt              # Application，初始化 DB 和 Repository
├── MainActivity.kt            # 单 Activity 入口
├── data/
│   ├── entity/                # Room 实体：ClothingItem, OutfitLog, CrossRef
│   ├── dao/                   # DAO 接口
│   ├── WardrobeDatabase.kt    # Room 数据库
│   └── WardrobeRepository.kt  # 数据访问层
├── ai/
│   ├── BackgroundRemover.kt   # ML Kit 抠图
│   └── CategoryClassifier.kt  # ML Kit 品类识别
└── ui/
    ├── theme/                 # Material3 主题（iOS 风格极简配色）
    ├── navigation/            # Compose Navigation 路由
    └── screens/
        ├── wardrobe/          # 衣橱主页
        ├── add/               # 拍照 + 添加衣物流程
        ├── detail/            # 单品详情
        ├── outfit/            # 每日穿搭记录
        └── stats/             # 统计页
```

## 技术栈

| 层 | 技术 |
|---|---|
| UI | Jetpack Compose + Material3 |
| 导航 | Navigation Compose |
| 状态管理 | ViewModel + StateFlow |
| 本地存储 | Room 2.6 |
| 相机 | CameraX 1.3 |
| AI 抠图 | ML Kit Selfie Segmentation |
| AI 品类 | ML Kit Image Labeling |
| 图片加载 | Coil 2.6 |

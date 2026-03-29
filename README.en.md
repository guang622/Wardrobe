# Wardrobe

A fully local Android wardrobe management app. No registration required, privacy-first, minimal design.

---

## Features

### Wardrobe
- **Add clothes**: Take a photo, AI auto-detects category and removes background; set name, category, brand, color, price, purchase date, wear count, and notes
- **Grid view**: 2-column grid showing price, wear count, and cost-per-wear
- **Category filter**: Horizontal tab bar to filter by clothing category
- **Search**: Real-time search by name, brand, or color
- **Sort**: Sort by newest, name, price (high/low), most worn, or best value
- **Quick wear logging**: Green + button on each card to instantly record a wear

### Item Detail
- View full info: photo, name, category, brand, color, price, purchase date, wear count, cost-per-wear, notes
- **Edit**: Tap the edit icon to modify any field (includes date picker for purchase date)
- **Wear count adjuster**: − count + control directly on the detail page
- **Wear today**: Jump to outfit diary to log today's outfit
- **Declutter**: Mark items you no longer need
- **Delete**: Confirm and permanently delete item and image files

### Outfit Diary (Timeline)
- Timeline layout sorted by date descending
- Tap calendar icon to select a date
- Add an **outfit photo** (camera or gallery) per entry
- Photo shows full date overlay (e.g. Thursday, March 28, 2024)
- Entries without photos show the date at the top of the card
- Select multiple clothing items per entry
- Tap any photo or thumbnail for **fullscreen preview**
- Delete outfit entries

### Stats
- Total item count and total wardrobe value
- Category distribution
- Wear frequency ranking

### Settings
- Fully local storage — no data ever leaves your device

---

## Usage Guide

### Add your first item
1. Go to **Wardrobe**, tap the green **+** button
2. Take a photo of the item (or choose from gallery)
3. AI processes the image and suggests a category
4. Fill in details — purchase date and wear count are at the top
5. Tap **Save to Wardrobe**

### Log today's outfit
1. Go to **Timeline**, tap the **+** button
2. Optionally add an outfit photo (camera or gallery)
3. Select the items you wore today
4. Tap **Save**

### Edit an item
- Open item detail, tap the edit icon (top right)
- Modify any field and tap **Save**

### Update wear count
- Wardrobe list: tap the green **+** on any card
- Item detail: use the − count + adjuster

---

## Build

### Requirements
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34 (minSdk 26 / Android 8.0+)

### Steps
1. Open the project root in Android Studio
2. Wait for Gradle sync
3. Connect a device or start an emulator
4. Click Run, or:
   ```bash
   ./gradlew installDebug
   ```

---

## Project Structure

```
app/src/main/java/com/looklog/wardrobe/
├── WardrobeApp.kt             # Application class, initializes DB and Repository
├── MainActivity.kt            # Single Activity entry point
├── data/
│   ├── entity/                # Room entities: ClothingItem, OutfitLog, CrossRef
│   ├── dao/                   # DAO interfaces
│   ├── WardrobeDatabase.kt    # Room database (v2, with migration)
│   └── WardrobeRepository.kt  # Data access layer
├── ai/
│   ├── BackgroundRemover.kt   # ML Kit background removal
│   └── CategoryClassifier.kt  # ML Kit category detection
└── ui/
    ├── theme/                 # Material3 theme (iOS-inspired minimal palette)
    ├── navigation/            # Compose Navigation graph
    └── screens/
        ├── wardrobe/          # Wardrobe home + search + sort
        ├── add/               # Camera + add item flow
        ├── detail/            # Item detail + edit dialog
        ├── outfit/            # Outfit diary timeline
        ├── stats/             # Statistics
        └── settings/          # Settings
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material3 |
| Navigation | Navigation Compose |
| State | ViewModel + StateFlow |
| Storage | Room 2.6 |
| Camera | CameraX 1.3 |
| AI Background | ML Kit Selfie Segmentation |
| AI Category | ML Kit Image Labeling |
| Image Loading | Coil 2.6 |
| Image Picking | ActivityResultContracts |

---

## Privacy

All data (clothing info, images, outfit logs) is stored locally on your device. The app never connects to any server.

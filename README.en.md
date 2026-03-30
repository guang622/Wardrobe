# Wardrobe

A fully local Android wardrobe management app. No registration required, privacy-first, minimal design.

---

## Features

### Wardrobe
- **Add clothes**: Take a photo or pick from gallery; AI auto-detects category (no background removal); set name, category, season, color, price, purchase date, wear count, and notes
- **Batch import**: Select multiple photos at once — AI classifies each in parallel (up to 3 concurrent)
- **Quick save**: Lightning bolt button in the top-right of the add screen saves immediately with AI defaults
- **Grid view**: 2-column grid showing category, price, wear count, and cost-per-wear
- **Season filter**: Tab bar to filter by All / Spring / Summer / Autumn / Winter
- **Category filter**: Horizontal tab bar to filter by clothing category
- **Search**: Real-time search by name or color
- **Sort**: Sort by newest, name, price (high/low), most worn, or best value
- **Quick wear logging**: Green + button on each card to instantly record a wear
- **Multi-select**: Long-press a card to enter selection mode; select multiple items for batch delete (with confirmation dialog)

### Item Detail
- View full info: photo, name, category, season, color, price, purchase date, wear count, cost-per-wear, notes
- **Full-screen preview**: Tap the main photo to view it full-screen
- **Edit**: Tap the edit icon to modify any field (includes date picker and season selector)
- **Wear count adjuster**: − count + control directly on the detail page
- **Wear today**: Jump to outfit diary to log today's outfit
- **Delete**: Confirm and permanently delete item and image files

### Outfit Diary
- **Timeline view**: Sorted oldest-on-top, newest-on-bottom with reverse scroll
- **Calendar view**: Month grid — days with outfits show a thumbnail; tap to preview full-screen
- Tap the calendar icon to jump to a specific date in the timeline
- Add an **outfit photo** (camera or gallery) per entry
- Select multiple clothing items per entry
- **Edit outfit**: Tap the edit icon on any entry to modify items or photo
- **Delete outfit**: Tap the delete icon — confirmation dialog before removing
- Tap any photo or thumbnail for fullscreen preview
- FAB always records today's outfit; selecting a historical date lets you log for that day

### Stats
- Total item count, total wardrobe value, total outfit days, avg cost-per-wear
- **Category donut chart**: Visual breakdown of clothing types
- **Monthly bar chart**: Outfit frequency for the last 6 months
- Wear frequency ranking (most worn / least worn)
- **Dormant list**: Items not worn in the last 90 days — helps declutter

### Settings
- **Export**: Choose a save location — exports all clothing data + photos as a ZIP file (with `data.json`)
- **Import**: Select a ZIP backup to restore data (append mode — does not overwrite existing items)
- Fully local storage — no data ever leaves your device

---

## Usage Guide

### Add your first item
1. Go to **Wardrobe**, tap the green **+** button
2. Take a photo or choose from gallery
3. AI suggests a category automatically
4. Fill in details and tap **Save to Wardrobe** (or tap ⚡ to quick-save)

### Batch import
1. Tap **+** → **Batch Import** in the Wardrobe screen
2. Select multiple photos from gallery
3. AI classifies each photo in parallel — items are added automatically

### Log today's outfit
1. Go to **Timeline**, tap the **+** FAB
2. Optionally add an outfit photo
3. Select the items you wore
4. Tap **Save**

### Edit an outfit record
- Tap the pencil icon on any timeline entry
- Change items or photo, then save

### Export / Import data
- **Settings** → tap the download icon → choose a save location
- To restore: **Settings** → tap the upload icon → select a `.zip` backup file

---

## Project Structure

```
app/src/main/java/com/looklog/wardrobe/
├── WardrobeApp.kt             # Application, initializes DB and Repository
├── MainActivity.kt            # Single-Activity entry point
├── data/
│   ├── entity/                # Room entities: ClothingItem, OutfitLog, CrossRef
│   ├── dao/                   # DAO interfaces
│   ├── WardrobeDatabase.kt    # Room DB (v4, with migrations 1→2→3→4)
│   └── WardrobeRepository.kt  # Data access layer
├── ai/
│   ├── BackgroundRemover.kt   # ML Kit (unused in batch import)
│   └── CategoryClassifier.kt  # ML Kit image labeling
└── ui/
    ├── theme/                 # Material3 theme (iOS-inspired minimal palette)
    ├── navigation/            # Compose Navigation graph
    └── screens/
        ├── wardrobe/          # Wardrobe home + search + sort + batch
        ├── add/               # Camera + add item flow
        ├── detail/            # Item detail + edit dialog
        ├── outfit/            # Timeline + Calendar view
        ├── stats/             # Statistics + charts
        └── settings/          # Export / Import
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material3 |
| Navigation | Navigation Compose |
| State | ViewModel + StateFlow |
| Storage | Room 2.6 (DB v4) |
| Camera | CameraX 1.3 |
| AI Category | ML Kit Image Labeling |
| Image Loading | Coil 2.6 |
| Image Picking | ActivityResultContracts |
| Concurrency | Kotlin Coroutines + Semaphore |

---

## Privacy

All data (clothing info, images, outfit logs) is stored locally on your device. The app never connects to any server.

package com.looklog.wardrobe.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.looklog.wardrobe.data.dao.ClothingDao;
import com.looklog.wardrobe.data.dao.ClothingDao_Impl;
import com.looklog.wardrobe.data.dao.OutfitDao;
import com.looklog.wardrobe.data.dao.OutfitDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class WardrobeDatabase_Impl extends WardrobeDatabase {
  private volatile ClothingDao _clothingDao;

  private volatile OutfitDao _outfitDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(4) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `clothing_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `color` TEXT NOT NULL, `price` REAL NOT NULL, `purchaseDate` INTEGER NOT NULL, `imagePath` TEXT NOT NULL, `originalImagePath` TEXT NOT NULL, `wearCount` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `notes` TEXT NOT NULL, `season` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `outfit_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` INTEGER NOT NULL, `notes` TEXT NOT NULL, `photoPath` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `outfit_clothing` (`outfitId` INTEGER NOT NULL, `clothingId` INTEGER NOT NULL, PRIMARY KEY(`outfitId`, `clothingId`), FOREIGN KEY(`outfitId`) REFERENCES `outfit_logs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`clothingId`) REFERENCES `clothing_items`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_outfit_clothing_clothingId` ON `outfit_clothing` (`clothingId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8fbf861086a2a7a10e2b4454a0ce08b3')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `clothing_items`");
        db.execSQL("DROP TABLE IF EXISTS `outfit_logs`");
        db.execSQL("DROP TABLE IF EXISTS `outfit_clothing`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsClothingItems = new HashMap<String, TableInfo.Column>(12);
        _columnsClothingItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("color", new TableInfo.Column("color", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("price", new TableInfo.Column("price", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("purchaseDate", new TableInfo.Column("purchaseDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("imagePath", new TableInfo.Column("imagePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("originalImagePath", new TableInfo.Column("originalImagePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("wearCount", new TableInfo.Column("wearCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClothingItems.put("season", new TableInfo.Column("season", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysClothingItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesClothingItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoClothingItems = new TableInfo("clothing_items", _columnsClothingItems, _foreignKeysClothingItems, _indicesClothingItems);
        final TableInfo _existingClothingItems = TableInfo.read(db, "clothing_items");
        if (!_infoClothingItems.equals(_existingClothingItems)) {
          return new RoomOpenHelper.ValidationResult(false, "clothing_items(com.looklog.wardrobe.data.entity.ClothingItem).\n"
                  + " Expected:\n" + _infoClothingItems + "\n"
                  + " Found:\n" + _existingClothingItems);
        }
        final HashMap<String, TableInfo.Column> _columnsOutfitLogs = new HashMap<String, TableInfo.Column>(5);
        _columnsOutfitLogs.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOutfitLogs.put("date", new TableInfo.Column("date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOutfitLogs.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOutfitLogs.put("photoPath", new TableInfo.Column("photoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOutfitLogs.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysOutfitLogs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesOutfitLogs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoOutfitLogs = new TableInfo("outfit_logs", _columnsOutfitLogs, _foreignKeysOutfitLogs, _indicesOutfitLogs);
        final TableInfo _existingOutfitLogs = TableInfo.read(db, "outfit_logs");
        if (!_infoOutfitLogs.equals(_existingOutfitLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "outfit_logs(com.looklog.wardrobe.data.entity.OutfitLog).\n"
                  + " Expected:\n" + _infoOutfitLogs + "\n"
                  + " Found:\n" + _existingOutfitLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsOutfitClothing = new HashMap<String, TableInfo.Column>(2);
        _columnsOutfitClothing.put("outfitId", new TableInfo.Column("outfitId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsOutfitClothing.put("clothingId", new TableInfo.Column("clothingId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysOutfitClothing = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysOutfitClothing.add(new TableInfo.ForeignKey("outfit_logs", "CASCADE", "NO ACTION", Arrays.asList("outfitId"), Arrays.asList("id")));
        _foreignKeysOutfitClothing.add(new TableInfo.ForeignKey("clothing_items", "CASCADE", "NO ACTION", Arrays.asList("clothingId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesOutfitClothing = new HashSet<TableInfo.Index>(1);
        _indicesOutfitClothing.add(new TableInfo.Index("index_outfit_clothing_clothingId", false, Arrays.asList("clothingId"), Arrays.asList("ASC")));
        final TableInfo _infoOutfitClothing = new TableInfo("outfit_clothing", _columnsOutfitClothing, _foreignKeysOutfitClothing, _indicesOutfitClothing);
        final TableInfo _existingOutfitClothing = TableInfo.read(db, "outfit_clothing");
        if (!_infoOutfitClothing.equals(_existingOutfitClothing)) {
          return new RoomOpenHelper.ValidationResult(false, "outfit_clothing(com.looklog.wardrobe.data.entity.OutfitClothingCrossRef).\n"
                  + " Expected:\n" + _infoOutfitClothing + "\n"
                  + " Found:\n" + _existingOutfitClothing);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "8fbf861086a2a7a10e2b4454a0ce08b3", "df17f7f3b8fb4b660f8dde2406e65db6");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "clothing_items","outfit_logs","outfit_clothing");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `clothing_items`");
      _db.execSQL("DELETE FROM `outfit_logs`");
      _db.execSQL("DELETE FROM `outfit_clothing`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(ClothingDao.class, ClothingDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(OutfitDao.class, OutfitDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public ClothingDao clothingDao() {
    if (_clothingDao != null) {
      return _clothingDao;
    } else {
      synchronized(this) {
        if(_clothingDao == null) {
          _clothingDao = new ClothingDao_Impl(this);
        }
        return _clothingDao;
      }
    }
  }

  @Override
  public OutfitDao outfitDao() {
    if (_outfitDao != null) {
      return _outfitDao;
    } else {
      synchronized(this) {
        if(_outfitDao == null) {
          _outfitDao = new OutfitDao_Impl(this);
        }
        return _outfitDao;
      }
    }
  }
}

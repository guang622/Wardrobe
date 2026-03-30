package com.looklog.wardrobe.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.looklog.wardrobe.data.Converters;
import com.looklog.wardrobe.data.entity.ClothingCategory;
import com.looklog.wardrobe.data.entity.ClothingItem;
import com.looklog.wardrobe.data.entity.Season;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ClothingDao_Impl implements ClothingDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ClothingItem> __insertionAdapterOfClothingItem;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<ClothingItem> __deletionAdapterOfClothingItem;

  private final EntityDeletionOrUpdateAdapter<ClothingItem> __updateAdapterOfClothingItem;

  private final SharedSQLiteStatement __preparedStmtOfIncrementWearCount;

  private final SharedSQLiteStatement __preparedStmtOfDecrementWearCount;

  public ClothingDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfClothingItem = new EntityInsertionAdapter<ClothingItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `clothing_items` (`id`,`name`,`category`,`color`,`price`,`purchaseDate`,`imagePath`,`originalImagePath`,`wearCount`,`createdAt`,`notes`,`season`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ClothingItem entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        final String _tmp = __converters.fromCategory(entity.getCategory());
        statement.bindString(3, _tmp);
        statement.bindString(4, entity.getColor());
        statement.bindDouble(5, entity.getPrice());
        statement.bindLong(6, entity.getPurchaseDate());
        statement.bindString(7, entity.getImagePath());
        statement.bindString(8, entity.getOriginalImagePath());
        statement.bindLong(9, entity.getWearCount());
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindString(11, entity.getNotes());
        final String _tmp_1 = __converters.fromSeason(entity.getSeason());
        statement.bindString(12, _tmp_1);
      }
    };
    this.__deletionAdapterOfClothingItem = new EntityDeletionOrUpdateAdapter<ClothingItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `clothing_items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ClothingItem entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfClothingItem = new EntityDeletionOrUpdateAdapter<ClothingItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `clothing_items` SET `id` = ?,`name` = ?,`category` = ?,`color` = ?,`price` = ?,`purchaseDate` = ?,`imagePath` = ?,`originalImagePath` = ?,`wearCount` = ?,`createdAt` = ?,`notes` = ?,`season` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ClothingItem entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        final String _tmp = __converters.fromCategory(entity.getCategory());
        statement.bindString(3, _tmp);
        statement.bindString(4, entity.getColor());
        statement.bindDouble(5, entity.getPrice());
        statement.bindLong(6, entity.getPurchaseDate());
        statement.bindString(7, entity.getImagePath());
        statement.bindString(8, entity.getOriginalImagePath());
        statement.bindLong(9, entity.getWearCount());
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindString(11, entity.getNotes());
        final String _tmp_1 = __converters.fromSeason(entity.getSeason());
        statement.bindString(12, _tmp_1);
        statement.bindLong(13, entity.getId());
      }
    };
    this.__preparedStmtOfIncrementWearCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE clothing_items SET wearCount = wearCount + 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDecrementWearCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE clothing_items SET wearCount = MAX(0, wearCount - 1) WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertItem(final ClothingItem item, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfClothingItem.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteItem(final ClothingItem item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfClothingItem.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateItem(final ClothingItem item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfClothingItem.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementWearCount(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementWearCount.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfIncrementWearCount.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object decrementWearCount(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDecrementWearCount.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDecrementWearCount.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ClothingItem>> getAllItems() {
    final String _sql = "SELECT * FROM clothing_items ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<List<ClothingItem>>() {
      @Override
      @NonNull
      public List<ClothingItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfColor = CursorUtil.getColumnIndexOrThrow(_cursor, "color");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfOriginalImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "originalImagePath");
          final int _cursorIndexOfWearCount = CursorUtil.getColumnIndexOrThrow(_cursor, "wearCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfSeason = CursorUtil.getColumnIndexOrThrow(_cursor, "season");
          final List<ClothingItem> _result = new ArrayList<ClothingItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ClothingItem _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final ClothingCategory _tmpCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toCategory(_tmp);
            final String _tmpColor;
            _tmpColor = _cursor.getString(_cursorIndexOfColor);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final long _tmpPurchaseDate;
            _tmpPurchaseDate = _cursor.getLong(_cursorIndexOfPurchaseDate);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpOriginalImagePath;
            _tmpOriginalImagePath = _cursor.getString(_cursorIndexOfOriginalImagePath);
            final int _tmpWearCount;
            _tmpWearCount = _cursor.getInt(_cursorIndexOfWearCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Season _tmpSeason;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSeason);
            _tmpSeason = __converters.toSeason(_tmp_1);
            _item = new ClothingItem(_tmpId,_tmpName,_tmpCategory,_tmpColor,_tmpPrice,_tmpPurchaseDate,_tmpImagePath,_tmpOriginalImagePath,_tmpWearCount,_tmpCreatedAt,_tmpNotes,_tmpSeason);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ClothingItem>> getItemsByCategory(final ClothingCategory category) {
    final String _sql = "SELECT * FROM clothing_items WHERE category = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromCategory(category);
    _statement.bindString(_argIndex, _tmp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<List<ClothingItem>>() {
      @Override
      @NonNull
      public List<ClothingItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfColor = CursorUtil.getColumnIndexOrThrow(_cursor, "color");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfOriginalImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "originalImagePath");
          final int _cursorIndexOfWearCount = CursorUtil.getColumnIndexOrThrow(_cursor, "wearCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfSeason = CursorUtil.getColumnIndexOrThrow(_cursor, "season");
          final List<ClothingItem> _result = new ArrayList<ClothingItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ClothingItem _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final ClothingCategory _tmpCategory;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toCategory(_tmp_1);
            final String _tmpColor;
            _tmpColor = _cursor.getString(_cursorIndexOfColor);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final long _tmpPurchaseDate;
            _tmpPurchaseDate = _cursor.getLong(_cursorIndexOfPurchaseDate);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpOriginalImagePath;
            _tmpOriginalImagePath = _cursor.getString(_cursorIndexOfOriginalImagePath);
            final int _tmpWearCount;
            _tmpWearCount = _cursor.getInt(_cursorIndexOfWearCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Season _tmpSeason;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfSeason);
            _tmpSeason = __converters.toSeason(_tmp_2);
            _item = new ClothingItem(_tmpId,_tmpName,_tmpCategory,_tmpColor,_tmpPrice,_tmpPurchaseDate,_tmpImagePath,_tmpOriginalImagePath,_tmpWearCount,_tmpCreatedAt,_tmpNotes,_tmpSeason);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<ClothingItem> getItemById(final long id) {
    final String _sql = "SELECT * FROM clothing_items WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<ClothingItem>() {
      @Override
      @Nullable
      public ClothingItem call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfColor = CursorUtil.getColumnIndexOrThrow(_cursor, "color");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfOriginalImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "originalImagePath");
          final int _cursorIndexOfWearCount = CursorUtil.getColumnIndexOrThrow(_cursor, "wearCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfSeason = CursorUtil.getColumnIndexOrThrow(_cursor, "season");
          final ClothingItem _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final ClothingCategory _tmpCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toCategory(_tmp);
            final String _tmpColor;
            _tmpColor = _cursor.getString(_cursorIndexOfColor);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final long _tmpPurchaseDate;
            _tmpPurchaseDate = _cursor.getLong(_cursorIndexOfPurchaseDate);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpOriginalImagePath;
            _tmpOriginalImagePath = _cursor.getString(_cursorIndexOfOriginalImagePath);
            final int _tmpWearCount;
            _tmpWearCount = _cursor.getInt(_cursorIndexOfWearCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Season _tmpSeason;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSeason);
            _tmpSeason = __converters.toSeason(_tmp_1);
            _result = new ClothingItem(_tmpId,_tmpName,_tmpCategory,_tmpColor,_tmpPrice,_tmpPurchaseDate,_tmpImagePath,_tmpOriginalImagePath,_tmpWearCount,_tmpCreatedAt,_tmpNotes,_tmpSeason);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object countByCreatedAt(final long createdAt,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM clothing_items WHERE createdAt = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, createdAt);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> getTotalCount() {
    final String _sql = "SELECT COUNT(*) FROM clothing_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Double> getTotalValue() {
    final String _sql = "SELECT SUM(price) FROM clothing_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> getTotalWears() {
    final String _sql = "SELECT SUM(wearCount) FROM clothing_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ClothingItem>> getMostWorn() {
    final String _sql = "SELECT * FROM clothing_items ORDER BY wearCount DESC LIMIT 5";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<List<ClothingItem>>() {
      @Override
      @NonNull
      public List<ClothingItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfColor = CursorUtil.getColumnIndexOrThrow(_cursor, "color");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfOriginalImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "originalImagePath");
          final int _cursorIndexOfWearCount = CursorUtil.getColumnIndexOrThrow(_cursor, "wearCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfSeason = CursorUtil.getColumnIndexOrThrow(_cursor, "season");
          final List<ClothingItem> _result = new ArrayList<ClothingItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ClothingItem _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final ClothingCategory _tmpCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toCategory(_tmp);
            final String _tmpColor;
            _tmpColor = _cursor.getString(_cursorIndexOfColor);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final long _tmpPurchaseDate;
            _tmpPurchaseDate = _cursor.getLong(_cursorIndexOfPurchaseDate);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpOriginalImagePath;
            _tmpOriginalImagePath = _cursor.getString(_cursorIndexOfOriginalImagePath);
            final int _tmpWearCount;
            _tmpWearCount = _cursor.getInt(_cursorIndexOfWearCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Season _tmpSeason;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSeason);
            _tmpSeason = __converters.toSeason(_tmp_1);
            _item = new ClothingItem(_tmpId,_tmpName,_tmpCategory,_tmpColor,_tmpPrice,_tmpPurchaseDate,_tmpImagePath,_tmpOriginalImagePath,_tmpWearCount,_tmpCreatedAt,_tmpNotes,_tmpSeason);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ClothingItem>> getLeastWorn() {
    final String _sql = "SELECT * FROM clothing_items ORDER BY wearCount ASC LIMIT 5";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"clothing_items"}, new Callable<List<ClothingItem>>() {
      @Override
      @NonNull
      public List<ClothingItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfColor = CursorUtil.getColumnIndexOrThrow(_cursor, "color");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "imagePath");
          final int _cursorIndexOfOriginalImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "originalImagePath");
          final int _cursorIndexOfWearCount = CursorUtil.getColumnIndexOrThrow(_cursor, "wearCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfSeason = CursorUtil.getColumnIndexOrThrow(_cursor, "season");
          final List<ClothingItem> _result = new ArrayList<ClothingItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ClothingItem _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final ClothingCategory _tmpCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toCategory(_tmp);
            final String _tmpColor;
            _tmpColor = _cursor.getString(_cursorIndexOfColor);
            final double _tmpPrice;
            _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
            final long _tmpPurchaseDate;
            _tmpPurchaseDate = _cursor.getLong(_cursorIndexOfPurchaseDate);
            final String _tmpImagePath;
            _tmpImagePath = _cursor.getString(_cursorIndexOfImagePath);
            final String _tmpOriginalImagePath;
            _tmpOriginalImagePath = _cursor.getString(_cursorIndexOfOriginalImagePath);
            final int _tmpWearCount;
            _tmpWearCount = _cursor.getInt(_cursorIndexOfWearCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Season _tmpSeason;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSeason);
            _tmpSeason = __converters.toSeason(_tmp_1);
            _item = new ClothingItem(_tmpId,_tmpName,_tmpCategory,_tmpColor,_tmpPrice,_tmpPurchaseDate,_tmpImagePath,_tmpOriginalImagePath,_tmpWearCount,_tmpCreatedAt,_tmpNotes,_tmpSeason);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

package com.looklog.wardrobe.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.looklog.wardrobe.data.Converters;
import com.looklog.wardrobe.data.entity.ClothingCategory;
import com.looklog.wardrobe.data.entity.ClothingItem;
import com.looklog.wardrobe.data.entity.OutfitClothingCrossRef;
import com.looklog.wardrobe.data.entity.OutfitLog;
import com.looklog.wardrobe.data.entity.OutfitWithItems;
import com.looklog.wardrobe.data.entity.Season;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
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
public final class OutfitDao_Impl implements OutfitDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<OutfitLog> __insertionAdapterOfOutfitLog;

  private final EntityInsertionAdapter<OutfitClothingCrossRef> __insertionAdapterOfOutfitClothingCrossRef;

  private final EntityDeletionOrUpdateAdapter<OutfitClothingCrossRef> __deletionAdapterOfOutfitClothingCrossRef;

  private final EntityDeletionOrUpdateAdapter<OutfitLog> __updateAdapterOfOutfitLog;

  private final SharedSQLiteStatement __preparedStmtOfClearOutfitItems;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOutfit;

  private final Converters __converters = new Converters();

  public OutfitDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfOutfitLog = new EntityInsertionAdapter<OutfitLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `outfit_logs` (`id`,`date`,`notes`,`photoPath`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final OutfitLog entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getDate());
        statement.bindString(3, entity.getNotes());
        statement.bindString(4, entity.getPhotoPath());
        statement.bindLong(5, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfOutfitClothingCrossRef = new EntityInsertionAdapter<OutfitClothingCrossRef>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `outfit_clothing` (`outfitId`,`clothingId`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final OutfitClothingCrossRef entity) {
        statement.bindLong(1, entity.getOutfitId());
        statement.bindLong(2, entity.getClothingId());
      }
    };
    this.__deletionAdapterOfOutfitClothingCrossRef = new EntityDeletionOrUpdateAdapter<OutfitClothingCrossRef>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `outfit_clothing` WHERE `outfitId` = ? AND `clothingId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final OutfitClothingCrossRef entity) {
        statement.bindLong(1, entity.getOutfitId());
        statement.bindLong(2, entity.getClothingId());
      }
    };
    this.__updateAdapterOfOutfitLog = new EntityDeletionOrUpdateAdapter<OutfitLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `outfit_logs` SET `id` = ?,`date` = ?,`notes` = ?,`photoPath` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final OutfitLog entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getDate());
        statement.bindString(3, entity.getNotes());
        statement.bindString(4, entity.getPhotoPath());
        statement.bindLong(5, entity.getCreatedAt());
        statement.bindLong(6, entity.getId());
      }
    };
    this.__preparedStmtOfClearOutfitItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM outfit_clothing WHERE outfitId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteOutfit = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM outfit_logs WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertOutfit(final OutfitLog outfit, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfOutfitLog.insertAndReturnId(outfit);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertCrossRef(final OutfitClothingCrossRef crossRef,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfOutfitClothingCrossRef.insert(crossRef);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCrossRef(final OutfitClothingCrossRef crossRef,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfOutfitClothingCrossRef.handle(crossRef);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateOutfitLog(final OutfitLog outfit,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfOutfitLog.handle(outfit);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearOutfitItems(final long outfitId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearOutfitItems.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, outfitId);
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
          __preparedStmtOfClearOutfitItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteOutfit(final long outfitId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOutfit.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, outfitId);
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
          __preparedStmtOfDeleteOutfit.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<OutfitWithItems>> getAllOutfitsWithItems() {
    final String _sql = "SELECT * FROM outfit_logs ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"outfit_clothing", "clothing_items",
        "outfit_logs"}, new Callable<List<OutfitWithItems>>() {
      @Override
      @NonNull
      public List<OutfitWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<ClothingItem>> _collectionItems = new LongSparseArray<ArrayList<ClothingItem>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<ClothingItem>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipclothingItemsAscomLooklogWardrobeDataEntityClothingItem(_collectionItems);
            final List<OutfitWithItems> _result = new ArrayList<OutfitWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final OutfitWithItems _item;
              final OutfitLog _tmpOutfit;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpDate;
              _tmpDate = _cursor.getLong(_cursorIndexOfDate);
              final String _tmpNotes;
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              final String _tmpPhotoPath;
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpOutfit = new OutfitLog(_tmpId,_tmpDate,_tmpNotes,_tmpPhotoPath,_tmpCreatedAt);
              final ArrayList<ClothingItem> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new OutfitWithItems(_tmpOutfit,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<OutfitWithItems> getOutfitByDate(final long date) {
    final String _sql = "SELECT * FROM outfit_logs WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, date);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"outfit_clothing", "clothing_items",
        "outfit_logs"}, new Callable<OutfitWithItems>() {
      @Override
      @Nullable
      public OutfitWithItems call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<ClothingItem>> _collectionItems = new LongSparseArray<ArrayList<ClothingItem>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<ClothingItem>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipclothingItemsAscomLooklogWardrobeDataEntityClothingItem(_collectionItems);
            final OutfitWithItems _result;
            if (_cursor.moveToFirst()) {
              final OutfitLog _tmpOutfit;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpDate;
              _tmpDate = _cursor.getLong(_cursorIndexOfDate);
              final String _tmpNotes;
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              final String _tmpPhotoPath;
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpOutfit = new OutfitLog(_tmpId,_tmpDate,_tmpNotes,_tmpPhotoPath,_tmpCreatedAt);
              final ArrayList<ClothingItem> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _result = new OutfitWithItems(_tmpOutfit,_tmpItemsCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<OutfitWithItems>> getRecentOutfits() {
    final String _sql = "SELECT * FROM outfit_logs ORDER BY date DESC LIMIT 30";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"outfit_clothing", "clothing_items",
        "outfit_logs"}, new Callable<List<OutfitWithItems>>() {
      @Override
      @NonNull
      public List<OutfitWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<ClothingItem>> _collectionItems = new LongSparseArray<ArrayList<ClothingItem>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<ClothingItem>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipclothingItemsAscomLooklogWardrobeDataEntityClothingItem(_collectionItems);
            final List<OutfitWithItems> _result = new ArrayList<OutfitWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final OutfitWithItems _item;
              final OutfitLog _tmpOutfit;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpDate;
              _tmpDate = _cursor.getLong(_cursorIndexOfDate);
              final String _tmpNotes;
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              final String _tmpPhotoPath;
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpOutfit = new OutfitLog(_tmpId,_tmpDate,_tmpNotes,_tmpPhotoPath,_tmpCreatedAt);
              final ArrayList<ClothingItem> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new OutfitWithItems(_tmpOutfit,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> getTotalOutfitDays() {
    final String _sql = "SELECT COUNT(*) FROM outfit_logs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"outfit_logs"}, new Callable<Integer>() {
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipclothingItemsAscomLooklogWardrobeDataEntityClothingItem(
      @NonNull final LongSparseArray<ArrayList<ClothingItem>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipclothingItemsAscomLooklogWardrobeDataEntityClothingItem(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `clothing_items`.`id` AS `id`,`clothing_items`.`name` AS `name`,`clothing_items`.`category` AS `category`,`clothing_items`.`color` AS `color`,`clothing_items`.`price` AS `price`,`clothing_items`.`purchaseDate` AS `purchaseDate`,`clothing_items`.`imagePath` AS `imagePath`,`clothing_items`.`originalImagePath` AS `originalImagePath`,`clothing_items`.`wearCount` AS `wearCount`,`clothing_items`.`createdAt` AS `createdAt`,`clothing_items`.`notes` AS `notes`,`clothing_items`.`season` AS `season`,_junction.`outfitId` FROM `outfit_clothing` AS _junction INNER JOIN `clothing_items` ON (_junction.`clothingId` = `clothing_items`.`id`) WHERE _junction.`outfitId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      // _junction.outfitId;
      final int _itemKeyIndex = 12;
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfName = 1;
      final int _cursorIndexOfCategory = 2;
      final int _cursorIndexOfColor = 3;
      final int _cursorIndexOfPrice = 4;
      final int _cursorIndexOfPurchaseDate = 5;
      final int _cursorIndexOfImagePath = 6;
      final int _cursorIndexOfOriginalImagePath = 7;
      final int _cursorIndexOfWearCount = 8;
      final int _cursorIndexOfCreatedAt = 9;
      final int _cursorIndexOfNotes = 10;
      final int _cursorIndexOfSeason = 11;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<ClothingItem> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final ClothingItem _item_1;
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
          _item_1 = new ClothingItem(_tmpId,_tmpName,_tmpCategory,_tmpColor,_tmpPrice,_tmpPurchaseDate,_tmpImagePath,_tmpOriginalImagePath,_tmpWearCount,_tmpCreatedAt,_tmpNotes,_tmpSeason);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}

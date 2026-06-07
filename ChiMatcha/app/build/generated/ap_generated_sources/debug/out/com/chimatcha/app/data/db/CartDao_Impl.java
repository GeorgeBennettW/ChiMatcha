package com.chimatcha.app.data.db;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.chimatcha.app.data.entity.CartItem;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class CartDao_Impl implements CartDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CartItem> __insertionAdapterOfCartItem;

  private final EntityDeletionOrUpdateAdapter<CartItem> __deletionAdapterOfCartItem;

  private final EntityDeletionOrUpdateAdapter<CartItem> __updateAdapterOfCartItem;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  private final SharedSQLiteStatement __preparedStmtOfUpdateQtyAndPrice;

  public CartDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCartItem = new EntityInsertionAdapter<CartItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `cart_items` (`id`,`productId`,`productName`,`productImageResName`,`qty`,`size`,`iceLevel`,`sugarLevel`,`milkOption`,`addonsCsv`,`specialRequest`,`priceTotalIdr`,`addedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final CartItem entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.productId);
        if (entity.productName == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.productName);
        }
        if (entity.productImageResName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.productImageResName);
        }
        statement.bindLong(5, entity.qty);
        if (entity.size == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.size);
        }
        if (entity.iceLevel == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.iceLevel);
        }
        if (entity.sugarLevel == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.sugarLevel);
        }
        if (entity.milkOption == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.milkOption);
        }
        if (entity.addonsCsv == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.addonsCsv);
        }
        if (entity.specialRequest == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.specialRequest);
        }
        statement.bindLong(12, entity.priceTotalIdr);
        statement.bindLong(13, entity.addedAt);
      }
    };
    this.__deletionAdapterOfCartItem = new EntityDeletionOrUpdateAdapter<CartItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `cart_items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final CartItem entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfCartItem = new EntityDeletionOrUpdateAdapter<CartItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `cart_items` SET `id` = ?,`productId` = ?,`productName` = ?,`productImageResName` = ?,`qty` = ?,`size` = ?,`iceLevel` = ?,`sugarLevel` = ?,`milkOption` = ?,`addonsCsv` = ?,`specialRequest` = ?,`priceTotalIdr` = ?,`addedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final CartItem entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.productId);
        if (entity.productName == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.productName);
        }
        if (entity.productImageResName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.productImageResName);
        }
        statement.bindLong(5, entity.qty);
        if (entity.size == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.size);
        }
        if (entity.iceLevel == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.iceLevel);
        }
        if (entity.sugarLevel == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.sugarLevel);
        }
        if (entity.milkOption == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.milkOption);
        }
        if (entity.addonsCsv == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.addonsCsv);
        }
        if (entity.specialRequest == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.specialRequest);
        }
        statement.bindLong(12, entity.priceTotalIdr);
        statement.bindLong(13, entity.addedAt);
        statement.bindLong(14, entity.id);
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM cart_items";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateQtyAndPrice = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE cart_items SET qty = ?, priceTotalIdr = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public void insert(final CartItem item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfCartItem.insert(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertAll(final List<CartItem> items) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfCartItem.insert(items);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final CartItem item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfCartItem.handle(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final CartItem item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfCartItem.handle(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void clearAll() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfClearAll.release(_stmt);
    }
  }

  @Override
  public void updateQtyAndPrice(final int itemId, final int qty, final int price) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateQtyAndPrice.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, qty);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, price);
    _argIndex = 3;
    _stmt.bindLong(_argIndex, itemId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateQtyAndPrice.release(_stmt);
    }
  }

  @Override
  public LiveData<List<CartItem>> getAll() {
    final String _sql = "SELECT * FROM cart_items ORDER BY addedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"cart_items"}, false, new Callable<List<CartItem>>() {
      @Override
      @Nullable
      public List<CartItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "productName");
          final int _cursorIndexOfProductImageResName = CursorUtil.getColumnIndexOrThrow(_cursor, "productImageResName");
          final int _cursorIndexOfQty = CursorUtil.getColumnIndexOrThrow(_cursor, "qty");
          final int _cursorIndexOfSize = CursorUtil.getColumnIndexOrThrow(_cursor, "size");
          final int _cursorIndexOfIceLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "iceLevel");
          final int _cursorIndexOfSugarLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarLevel");
          final int _cursorIndexOfMilkOption = CursorUtil.getColumnIndexOrThrow(_cursor, "milkOption");
          final int _cursorIndexOfAddonsCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "addonsCsv");
          final int _cursorIndexOfSpecialRequest = CursorUtil.getColumnIndexOrThrow(_cursor, "specialRequest");
          final int _cursorIndexOfPriceTotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "priceTotalIdr");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
          final List<CartItem> _result = new ArrayList<CartItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CartItem _item;
            _item = new CartItem();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.productId = _cursor.getInt(_cursorIndexOfProductId);
            if (_cursor.isNull(_cursorIndexOfProductName)) {
              _item.productName = null;
            } else {
              _item.productName = _cursor.getString(_cursorIndexOfProductName);
            }
            if (_cursor.isNull(_cursorIndexOfProductImageResName)) {
              _item.productImageResName = null;
            } else {
              _item.productImageResName = _cursor.getString(_cursorIndexOfProductImageResName);
            }
            _item.qty = _cursor.getInt(_cursorIndexOfQty);
            if (_cursor.isNull(_cursorIndexOfSize)) {
              _item.size = null;
            } else {
              _item.size = _cursor.getString(_cursorIndexOfSize);
            }
            if (_cursor.isNull(_cursorIndexOfIceLevel)) {
              _item.iceLevel = null;
            } else {
              _item.iceLevel = _cursor.getString(_cursorIndexOfIceLevel);
            }
            if (_cursor.isNull(_cursorIndexOfSugarLevel)) {
              _item.sugarLevel = null;
            } else {
              _item.sugarLevel = _cursor.getString(_cursorIndexOfSugarLevel);
            }
            if (_cursor.isNull(_cursorIndexOfMilkOption)) {
              _item.milkOption = null;
            } else {
              _item.milkOption = _cursor.getString(_cursorIndexOfMilkOption);
            }
            if (_cursor.isNull(_cursorIndexOfAddonsCsv)) {
              _item.addonsCsv = null;
            } else {
              _item.addonsCsv = _cursor.getString(_cursorIndexOfAddonsCsv);
            }
            if (_cursor.isNull(_cursorIndexOfSpecialRequest)) {
              _item.specialRequest = null;
            } else {
              _item.specialRequest = _cursor.getString(_cursorIndexOfSpecialRequest);
            }
            _item.priceTotalIdr = _cursor.getInt(_cursorIndexOfPriceTotalIdr);
            _item.addedAt = _cursor.getLong(_cursorIndexOfAddedAt);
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
  public CartItem fetchById(final int id) {
    final String _sql = "SELECT * FROM cart_items WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
      final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "productName");
      final int _cursorIndexOfProductImageResName = CursorUtil.getColumnIndexOrThrow(_cursor, "productImageResName");
      final int _cursorIndexOfQty = CursorUtil.getColumnIndexOrThrow(_cursor, "qty");
      final int _cursorIndexOfSize = CursorUtil.getColumnIndexOrThrow(_cursor, "size");
      final int _cursorIndexOfIceLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "iceLevel");
      final int _cursorIndexOfSugarLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarLevel");
      final int _cursorIndexOfMilkOption = CursorUtil.getColumnIndexOrThrow(_cursor, "milkOption");
      final int _cursorIndexOfAddonsCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "addonsCsv");
      final int _cursorIndexOfSpecialRequest = CursorUtil.getColumnIndexOrThrow(_cursor, "specialRequest");
      final int _cursorIndexOfPriceTotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "priceTotalIdr");
      final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
      final CartItem _result;
      if (_cursor.moveToFirst()) {
        _result = new CartItem();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        _result.productId = _cursor.getInt(_cursorIndexOfProductId);
        if (_cursor.isNull(_cursorIndexOfProductName)) {
          _result.productName = null;
        } else {
          _result.productName = _cursor.getString(_cursorIndexOfProductName);
        }
        if (_cursor.isNull(_cursorIndexOfProductImageResName)) {
          _result.productImageResName = null;
        } else {
          _result.productImageResName = _cursor.getString(_cursorIndexOfProductImageResName);
        }
        _result.qty = _cursor.getInt(_cursorIndexOfQty);
        if (_cursor.isNull(_cursorIndexOfSize)) {
          _result.size = null;
        } else {
          _result.size = _cursor.getString(_cursorIndexOfSize);
        }
        if (_cursor.isNull(_cursorIndexOfIceLevel)) {
          _result.iceLevel = null;
        } else {
          _result.iceLevel = _cursor.getString(_cursorIndexOfIceLevel);
        }
        if (_cursor.isNull(_cursorIndexOfSugarLevel)) {
          _result.sugarLevel = null;
        } else {
          _result.sugarLevel = _cursor.getString(_cursorIndexOfSugarLevel);
        }
        if (_cursor.isNull(_cursorIndexOfMilkOption)) {
          _result.milkOption = null;
        } else {
          _result.milkOption = _cursor.getString(_cursorIndexOfMilkOption);
        }
        if (_cursor.isNull(_cursorIndexOfAddonsCsv)) {
          _result.addonsCsv = null;
        } else {
          _result.addonsCsv = _cursor.getString(_cursorIndexOfAddonsCsv);
        }
        if (_cursor.isNull(_cursorIndexOfSpecialRequest)) {
          _result.specialRequest = null;
        } else {
          _result.specialRequest = _cursor.getString(_cursorIndexOfSpecialRequest);
        }
        _result.priceTotalIdr = _cursor.getInt(_cursorIndexOfPriceTotalIdr);
        _result.addedAt = _cursor.getLong(_cursorIndexOfAddedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<Integer> getSubtotal() {
    final String _sql = "SELECT SUM(priceTotalIdr) FROM cart_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"cart_items"}, false, new Callable<Integer>() {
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
  public LiveData<Integer> getCount() {
    final String _sql = "SELECT COUNT(*) FROM cart_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"cart_items"}, false, new Callable<Integer>() {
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

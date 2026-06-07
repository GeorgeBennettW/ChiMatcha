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
import com.chimatcha.app.data.entity.Order;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class OrderDao_Impl implements OrderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Order> __insertionAdapterOfOrder;

  private final EntityDeletionOrUpdateAdapter<Order> __updateAdapterOfOrder;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByStatus;

  public OrderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfOrder = new EntityInsertionAdapter<Order>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `orders` (`id`,`orderNumber`,`branchId`,`branchName`,`status`,`currentStep`,`pickupType`,`pickupTimeMillis`,`paymentMethod`,`subtotalIdr`,`discountIdr`,`taxIdr`,`totalIdr`,`itemsJson`,`primaryProductName`,`primaryProductImageResName`,`primaryItemCustomization`,`primaryItemPriceIdr`,`itemCount`,`etaText`,`itemsDetailJson`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Order entity) {
        statement.bindLong(1, entity.id);
        if (entity.orderNumber == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.orderNumber);
        }
        statement.bindLong(3, entity.branchId);
        if (entity.branchName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.branchName);
        }
        if (entity.status == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.status);
        }
        statement.bindLong(6, entity.currentStep);
        if (entity.pickupType == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.pickupType);
        }
        statement.bindLong(8, entity.pickupTimeMillis);
        if (entity.paymentMethod == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.paymentMethod);
        }
        statement.bindLong(10, entity.subtotalIdr);
        statement.bindLong(11, entity.discountIdr);
        statement.bindLong(12, entity.taxIdr);
        statement.bindLong(13, entity.totalIdr);
        if (entity.itemsJson == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.itemsJson);
        }
        if (entity.primaryProductName == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.primaryProductName);
        }
        if (entity.primaryProductImageResName == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.primaryProductImageResName);
        }
        if (entity.primaryItemCustomization == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.primaryItemCustomization);
        }
        statement.bindLong(18, entity.primaryItemPriceIdr);
        statement.bindLong(19, entity.itemCount);
        if (entity.etaText == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, entity.etaText);
        }
        if (entity.itemsDetailJson == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.itemsDetailJson);
        }
        statement.bindLong(22, entity.createdAt);
      }
    };
    this.__updateAdapterOfOrder = new EntityDeletionOrUpdateAdapter<Order>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `orders` SET `id` = ?,`orderNumber` = ?,`branchId` = ?,`branchName` = ?,`status` = ?,`currentStep` = ?,`pickupType` = ?,`pickupTimeMillis` = ?,`paymentMethod` = ?,`subtotalIdr` = ?,`discountIdr` = ?,`taxIdr` = ?,`totalIdr` = ?,`itemsJson` = ?,`primaryProductName` = ?,`primaryProductImageResName` = ?,`primaryItemCustomization` = ?,`primaryItemPriceIdr` = ?,`itemCount` = ?,`etaText` = ?,`itemsDetailJson` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Order entity) {
        statement.bindLong(1, entity.id);
        if (entity.orderNumber == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.orderNumber);
        }
        statement.bindLong(3, entity.branchId);
        if (entity.branchName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.branchName);
        }
        if (entity.status == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.status);
        }
        statement.bindLong(6, entity.currentStep);
        if (entity.pickupType == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.pickupType);
        }
        statement.bindLong(8, entity.pickupTimeMillis);
        if (entity.paymentMethod == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.paymentMethod);
        }
        statement.bindLong(10, entity.subtotalIdr);
        statement.bindLong(11, entity.discountIdr);
        statement.bindLong(12, entity.taxIdr);
        statement.bindLong(13, entity.totalIdr);
        if (entity.itemsJson == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.itemsJson);
        }
        if (entity.primaryProductName == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.primaryProductName);
        }
        if (entity.primaryProductImageResName == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.primaryProductImageResName);
        }
        if (entity.primaryItemCustomization == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.primaryItemCustomization);
        }
        statement.bindLong(18, entity.primaryItemPriceIdr);
        statement.bindLong(19, entity.itemCount);
        if (entity.etaText == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, entity.etaText);
        }
        if (entity.itemsDetailJson == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.itemsDetailJson);
        }
        statement.bindLong(22, entity.createdAt);
        statement.bindLong(23, entity.id);
      }
    };
    this.__preparedStmtOfDeleteByStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM orders WHERE status = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final Order order) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfOrder.insertAndReturnId(order);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Order order) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfOrder.handle(order);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteByStatus(final String status) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByStatus.acquire();
    int _argIndex = 1;
    if (status == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, status);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteByStatus.release(_stmt);
    }
  }

  @Override
  public LiveData<List<Order>> getByStatus(final String status) {
    final String _sql = "SELECT * FROM orders WHERE status = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (status == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, status);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"orders"}, false, new Callable<List<Order>>() {
      @Override
      @Nullable
      public List<Order> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
          final int _cursorIndexOfBranchId = CursorUtil.getColumnIndexOrThrow(_cursor, "branchId");
          final int _cursorIndexOfBranchName = CursorUtil.getColumnIndexOrThrow(_cursor, "branchName");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCurrentStep = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStep");
          final int _cursorIndexOfPickupType = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupType");
          final int _cursorIndexOfPickupTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupTimeMillis");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfSubtotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotalIdr");
          final int _cursorIndexOfDiscountIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "discountIdr");
          final int _cursorIndexOfTaxIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "taxIdr");
          final int _cursorIndexOfTotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "totalIdr");
          final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
          final int _cursorIndexOfPrimaryProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryProductName");
          final int _cursorIndexOfPrimaryProductImageResName = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryProductImageResName");
          final int _cursorIndexOfPrimaryItemCustomization = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryItemCustomization");
          final int _cursorIndexOfPrimaryItemPriceIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryItemPriceIdr");
          final int _cursorIndexOfItemCount = CursorUtil.getColumnIndexOrThrow(_cursor, "itemCount");
          final int _cursorIndexOfEtaText = CursorUtil.getColumnIndexOrThrow(_cursor, "etaText");
          final int _cursorIndexOfItemsDetailJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsDetailJson");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Order> _result = new ArrayList<Order>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Order _item;
            _item = new Order();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfOrderNumber)) {
              _item.orderNumber = null;
            } else {
              _item.orderNumber = _cursor.getString(_cursorIndexOfOrderNumber);
            }
            _item.branchId = _cursor.getInt(_cursorIndexOfBranchId);
            if (_cursor.isNull(_cursorIndexOfBranchName)) {
              _item.branchName = null;
            } else {
              _item.branchName = _cursor.getString(_cursorIndexOfBranchName);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            _item.currentStep = _cursor.getInt(_cursorIndexOfCurrentStep);
            if (_cursor.isNull(_cursorIndexOfPickupType)) {
              _item.pickupType = null;
            } else {
              _item.pickupType = _cursor.getString(_cursorIndexOfPickupType);
            }
            _item.pickupTimeMillis = _cursor.getLong(_cursorIndexOfPickupTimeMillis);
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _item.paymentMethod = null;
            } else {
              _item.paymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            _item.subtotalIdr = _cursor.getInt(_cursorIndexOfSubtotalIdr);
            _item.discountIdr = _cursor.getInt(_cursorIndexOfDiscountIdr);
            _item.taxIdr = _cursor.getInt(_cursorIndexOfTaxIdr);
            _item.totalIdr = _cursor.getInt(_cursorIndexOfTotalIdr);
            if (_cursor.isNull(_cursorIndexOfItemsJson)) {
              _item.itemsJson = null;
            } else {
              _item.itemsJson = _cursor.getString(_cursorIndexOfItemsJson);
            }
            if (_cursor.isNull(_cursorIndexOfPrimaryProductName)) {
              _item.primaryProductName = null;
            } else {
              _item.primaryProductName = _cursor.getString(_cursorIndexOfPrimaryProductName);
            }
            if (_cursor.isNull(_cursorIndexOfPrimaryProductImageResName)) {
              _item.primaryProductImageResName = null;
            } else {
              _item.primaryProductImageResName = _cursor.getString(_cursorIndexOfPrimaryProductImageResName);
            }
            if (_cursor.isNull(_cursorIndexOfPrimaryItemCustomization)) {
              _item.primaryItemCustomization = null;
            } else {
              _item.primaryItemCustomization = _cursor.getString(_cursorIndexOfPrimaryItemCustomization);
            }
            _item.primaryItemPriceIdr = _cursor.getInt(_cursorIndexOfPrimaryItemPriceIdr);
            _item.itemCount = _cursor.getInt(_cursorIndexOfItemCount);
            if (_cursor.isNull(_cursorIndexOfEtaText)) {
              _item.etaText = null;
            } else {
              _item.etaText = _cursor.getString(_cursorIndexOfEtaText);
            }
            if (_cursor.isNull(_cursorIndexOfItemsDetailJson)) {
              _item.itemsDetailJson = null;
            } else {
              _item.itemsDetailJson = _cursor.getString(_cursorIndexOfItemsDetailJson);
            }
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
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
  public LiveData<List<Order>> getAll() {
    final String _sql = "SELECT * FROM orders ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"orders"}, false, new Callable<List<Order>>() {
      @Override
      @Nullable
      public List<Order> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
          final int _cursorIndexOfBranchId = CursorUtil.getColumnIndexOrThrow(_cursor, "branchId");
          final int _cursorIndexOfBranchName = CursorUtil.getColumnIndexOrThrow(_cursor, "branchName");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCurrentStep = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStep");
          final int _cursorIndexOfPickupType = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupType");
          final int _cursorIndexOfPickupTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupTimeMillis");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfSubtotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotalIdr");
          final int _cursorIndexOfDiscountIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "discountIdr");
          final int _cursorIndexOfTaxIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "taxIdr");
          final int _cursorIndexOfTotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "totalIdr");
          final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
          final int _cursorIndexOfPrimaryProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryProductName");
          final int _cursorIndexOfPrimaryProductImageResName = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryProductImageResName");
          final int _cursorIndexOfPrimaryItemCustomization = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryItemCustomization");
          final int _cursorIndexOfPrimaryItemPriceIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryItemPriceIdr");
          final int _cursorIndexOfItemCount = CursorUtil.getColumnIndexOrThrow(_cursor, "itemCount");
          final int _cursorIndexOfEtaText = CursorUtil.getColumnIndexOrThrow(_cursor, "etaText");
          final int _cursorIndexOfItemsDetailJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsDetailJson");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Order> _result = new ArrayList<Order>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Order _item;
            _item = new Order();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfOrderNumber)) {
              _item.orderNumber = null;
            } else {
              _item.orderNumber = _cursor.getString(_cursorIndexOfOrderNumber);
            }
            _item.branchId = _cursor.getInt(_cursorIndexOfBranchId);
            if (_cursor.isNull(_cursorIndexOfBranchName)) {
              _item.branchName = null;
            } else {
              _item.branchName = _cursor.getString(_cursorIndexOfBranchName);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            _item.currentStep = _cursor.getInt(_cursorIndexOfCurrentStep);
            if (_cursor.isNull(_cursorIndexOfPickupType)) {
              _item.pickupType = null;
            } else {
              _item.pickupType = _cursor.getString(_cursorIndexOfPickupType);
            }
            _item.pickupTimeMillis = _cursor.getLong(_cursorIndexOfPickupTimeMillis);
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _item.paymentMethod = null;
            } else {
              _item.paymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            _item.subtotalIdr = _cursor.getInt(_cursorIndexOfSubtotalIdr);
            _item.discountIdr = _cursor.getInt(_cursorIndexOfDiscountIdr);
            _item.taxIdr = _cursor.getInt(_cursorIndexOfTaxIdr);
            _item.totalIdr = _cursor.getInt(_cursorIndexOfTotalIdr);
            if (_cursor.isNull(_cursorIndexOfItemsJson)) {
              _item.itemsJson = null;
            } else {
              _item.itemsJson = _cursor.getString(_cursorIndexOfItemsJson);
            }
            if (_cursor.isNull(_cursorIndexOfPrimaryProductName)) {
              _item.primaryProductName = null;
            } else {
              _item.primaryProductName = _cursor.getString(_cursorIndexOfPrimaryProductName);
            }
            if (_cursor.isNull(_cursorIndexOfPrimaryProductImageResName)) {
              _item.primaryProductImageResName = null;
            } else {
              _item.primaryProductImageResName = _cursor.getString(_cursorIndexOfPrimaryProductImageResName);
            }
            if (_cursor.isNull(_cursorIndexOfPrimaryItemCustomization)) {
              _item.primaryItemCustomization = null;
            } else {
              _item.primaryItemCustomization = _cursor.getString(_cursorIndexOfPrimaryItemCustomization);
            }
            _item.primaryItemPriceIdr = _cursor.getInt(_cursorIndexOfPrimaryItemPriceIdr);
            _item.itemCount = _cursor.getInt(_cursorIndexOfItemCount);
            if (_cursor.isNull(_cursorIndexOfEtaText)) {
              _item.etaText = null;
            } else {
              _item.etaText = _cursor.getString(_cursorIndexOfEtaText);
            }
            if (_cursor.isNull(_cursorIndexOfItemsDetailJson)) {
              _item.itemsDetailJson = null;
            } else {
              _item.itemsDetailJson = _cursor.getString(_cursorIndexOfItemsDetailJson);
            }
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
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
  public Order getById(final int id) {
    final String _sql = "SELECT * FROM orders WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
      final int _cursorIndexOfBranchId = CursorUtil.getColumnIndexOrThrow(_cursor, "branchId");
      final int _cursorIndexOfBranchName = CursorUtil.getColumnIndexOrThrow(_cursor, "branchName");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCurrentStep = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStep");
      final int _cursorIndexOfPickupType = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupType");
      final int _cursorIndexOfPickupTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "pickupTimeMillis");
      final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
      final int _cursorIndexOfSubtotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotalIdr");
      final int _cursorIndexOfDiscountIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "discountIdr");
      final int _cursorIndexOfTaxIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "taxIdr");
      final int _cursorIndexOfTotalIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "totalIdr");
      final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
      final int _cursorIndexOfPrimaryProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryProductName");
      final int _cursorIndexOfPrimaryProductImageResName = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryProductImageResName");
      final int _cursorIndexOfPrimaryItemCustomization = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryItemCustomization");
      final int _cursorIndexOfPrimaryItemPriceIdr = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryItemPriceIdr");
      final int _cursorIndexOfItemCount = CursorUtil.getColumnIndexOrThrow(_cursor, "itemCount");
      final int _cursorIndexOfEtaText = CursorUtil.getColumnIndexOrThrow(_cursor, "etaText");
      final int _cursorIndexOfItemsDetailJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsDetailJson");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final Order _result;
      if (_cursor.moveToFirst()) {
        _result = new Order();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfOrderNumber)) {
          _result.orderNumber = null;
        } else {
          _result.orderNumber = _cursor.getString(_cursorIndexOfOrderNumber);
        }
        _result.branchId = _cursor.getInt(_cursorIndexOfBranchId);
        if (_cursor.isNull(_cursorIndexOfBranchName)) {
          _result.branchName = null;
        } else {
          _result.branchName = _cursor.getString(_cursorIndexOfBranchName);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.currentStep = _cursor.getInt(_cursorIndexOfCurrentStep);
        if (_cursor.isNull(_cursorIndexOfPickupType)) {
          _result.pickupType = null;
        } else {
          _result.pickupType = _cursor.getString(_cursorIndexOfPickupType);
        }
        _result.pickupTimeMillis = _cursor.getLong(_cursorIndexOfPickupTimeMillis);
        if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
          _result.paymentMethod = null;
        } else {
          _result.paymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
        }
        _result.subtotalIdr = _cursor.getInt(_cursorIndexOfSubtotalIdr);
        _result.discountIdr = _cursor.getInt(_cursorIndexOfDiscountIdr);
        _result.taxIdr = _cursor.getInt(_cursorIndexOfTaxIdr);
        _result.totalIdr = _cursor.getInt(_cursorIndexOfTotalIdr);
        if (_cursor.isNull(_cursorIndexOfItemsJson)) {
          _result.itemsJson = null;
        } else {
          _result.itemsJson = _cursor.getString(_cursorIndexOfItemsJson);
        }
        if (_cursor.isNull(_cursorIndexOfPrimaryProductName)) {
          _result.primaryProductName = null;
        } else {
          _result.primaryProductName = _cursor.getString(_cursorIndexOfPrimaryProductName);
        }
        if (_cursor.isNull(_cursorIndexOfPrimaryProductImageResName)) {
          _result.primaryProductImageResName = null;
        } else {
          _result.primaryProductImageResName = _cursor.getString(_cursorIndexOfPrimaryProductImageResName);
        }
        if (_cursor.isNull(_cursorIndexOfPrimaryItemCustomization)) {
          _result.primaryItemCustomization = null;
        } else {
          _result.primaryItemCustomization = _cursor.getString(_cursorIndexOfPrimaryItemCustomization);
        }
        _result.primaryItemPriceIdr = _cursor.getInt(_cursorIndexOfPrimaryItemPriceIdr);
        _result.itemCount = _cursor.getInt(_cursorIndexOfItemCount);
        if (_cursor.isNull(_cursorIndexOfEtaText)) {
          _result.etaText = null;
        } else {
          _result.etaText = _cursor.getString(_cursorIndexOfEtaText);
        }
        if (_cursor.isNull(_cursorIndexOfItemsDetailJson)) {
          _result.itemsDetailJson = null;
        } else {
          _result.itemsDetailJson = _cursor.getString(_cursorIndexOfItemsDetailJson);
        }
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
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
  public int countAll() {
    final String _sql = "SELECT COUNT(*) FROM orders";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

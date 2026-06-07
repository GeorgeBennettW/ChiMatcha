package com.chimatcha.app.data.db;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.chimatcha.app.data.entity.Branch;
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
public final class BranchDao_Impl implements BranchDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Branch> __insertionAdapterOfBranch;

  public BranchDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBranch = new EntityInsertionAdapter<Branch>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `branches` (`id`,`name`,`address`,`distance`,`hours`,`queueStatus`,`queueColorType`,`imageResName`,`lat`,`lng`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Branch entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.address == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.address);
        }
        if (entity.distance == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.distance);
        }
        if (entity.hours == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.hours);
        }
        if (entity.queueStatus == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.queueStatus);
        }
        if (entity.queueColorType == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.queueColorType);
        }
        if (entity.imageResName == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.imageResName);
        }
        statement.bindDouble(9, entity.lat);
        statement.bindDouble(10, entity.lng);
      }
    };
  }

  @Override
  public void insertAll(final List<Branch> branches) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfBranch.insert(branches);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<Branch>> getAll() {
    final String _sql = "SELECT * FROM branches";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"branches"}, false, new Callable<List<Branch>>() {
      @Override
      @Nullable
      public List<Branch> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "distance");
          final int _cursorIndexOfHours = CursorUtil.getColumnIndexOrThrow(_cursor, "hours");
          final int _cursorIndexOfQueueStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "queueStatus");
          final int _cursorIndexOfQueueColorType = CursorUtil.getColumnIndexOrThrow(_cursor, "queueColorType");
          final int _cursorIndexOfImageResName = CursorUtil.getColumnIndexOrThrow(_cursor, "imageResName");
          final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
          final int _cursorIndexOfLng = CursorUtil.getColumnIndexOrThrow(_cursor, "lng");
          final List<Branch> _result = new ArrayList<Branch>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Branch _item;
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final String _tmpAddress;
            if (_cursor.isNull(_cursorIndexOfAddress)) {
              _tmpAddress = null;
            } else {
              _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            }
            final String _tmpDistance;
            if (_cursor.isNull(_cursorIndexOfDistance)) {
              _tmpDistance = null;
            } else {
              _tmpDistance = _cursor.getString(_cursorIndexOfDistance);
            }
            final String _tmpHours;
            if (_cursor.isNull(_cursorIndexOfHours)) {
              _tmpHours = null;
            } else {
              _tmpHours = _cursor.getString(_cursorIndexOfHours);
            }
            final String _tmpQueueStatus;
            if (_cursor.isNull(_cursorIndexOfQueueStatus)) {
              _tmpQueueStatus = null;
            } else {
              _tmpQueueStatus = _cursor.getString(_cursorIndexOfQueueStatus);
            }
            final String _tmpQueueColorType;
            if (_cursor.isNull(_cursorIndexOfQueueColorType)) {
              _tmpQueueColorType = null;
            } else {
              _tmpQueueColorType = _cursor.getString(_cursorIndexOfQueueColorType);
            }
            final String _tmpImageResName;
            if (_cursor.isNull(_cursorIndexOfImageResName)) {
              _tmpImageResName = null;
            } else {
              _tmpImageResName = _cursor.getString(_cursorIndexOfImageResName);
            }
            final double _tmpLat;
            _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
            final double _tmpLng;
            _tmpLng = _cursor.getDouble(_cursorIndexOfLng);
            _item = new Branch(_tmpName,_tmpAddress,_tmpDistance,_tmpHours,_tmpQueueStatus,_tmpQueueColorType,_tmpImageResName,_tmpLat,_tmpLng);
            _item.id = _cursor.getInt(_cursorIndexOfId);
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
  public Branch getById(final int id) {
    final String _sql = "SELECT * FROM branches WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
      final int _cursorIndexOfDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "distance");
      final int _cursorIndexOfHours = CursorUtil.getColumnIndexOrThrow(_cursor, "hours");
      final int _cursorIndexOfQueueStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "queueStatus");
      final int _cursorIndexOfQueueColorType = CursorUtil.getColumnIndexOrThrow(_cursor, "queueColorType");
      final int _cursorIndexOfImageResName = CursorUtil.getColumnIndexOrThrow(_cursor, "imageResName");
      final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
      final int _cursorIndexOfLng = CursorUtil.getColumnIndexOrThrow(_cursor, "lng");
      final Branch _result;
      if (_cursor.moveToFirst()) {
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpAddress;
        if (_cursor.isNull(_cursorIndexOfAddress)) {
          _tmpAddress = null;
        } else {
          _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
        }
        final String _tmpDistance;
        if (_cursor.isNull(_cursorIndexOfDistance)) {
          _tmpDistance = null;
        } else {
          _tmpDistance = _cursor.getString(_cursorIndexOfDistance);
        }
        final String _tmpHours;
        if (_cursor.isNull(_cursorIndexOfHours)) {
          _tmpHours = null;
        } else {
          _tmpHours = _cursor.getString(_cursorIndexOfHours);
        }
        final String _tmpQueueStatus;
        if (_cursor.isNull(_cursorIndexOfQueueStatus)) {
          _tmpQueueStatus = null;
        } else {
          _tmpQueueStatus = _cursor.getString(_cursorIndexOfQueueStatus);
        }
        final String _tmpQueueColorType;
        if (_cursor.isNull(_cursorIndexOfQueueColorType)) {
          _tmpQueueColorType = null;
        } else {
          _tmpQueueColorType = _cursor.getString(_cursorIndexOfQueueColorType);
        }
        final String _tmpImageResName;
        if (_cursor.isNull(_cursorIndexOfImageResName)) {
          _tmpImageResName = null;
        } else {
          _tmpImageResName = _cursor.getString(_cursorIndexOfImageResName);
        }
        final double _tmpLat;
        _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
        final double _tmpLng;
        _tmpLng = _cursor.getDouble(_cursorIndexOfLng);
        _result = new Branch(_tmpName,_tmpAddress,_tmpDistance,_tmpHours,_tmpQueueStatus,_tmpQueueColorType,_tmpImageResName,_tmpLat,_tmpLng);
        _result.id = _cursor.getInt(_cursorIndexOfId);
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
  public int count() {
    final String _sql = "SELECT COUNT(*) FROM branches";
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

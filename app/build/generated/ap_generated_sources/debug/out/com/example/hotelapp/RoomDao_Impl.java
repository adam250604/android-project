package com.example.hotelapp;

import androidx.annotation.NonNull;
import androidx.room.EntityDeleteOrUpdateAdapter;
import androidx.room.EntityInsertAdapter;
import androidx.room.RoomDatabase;
import androidx.room.util.DBUtil;
import androidx.room.util.SQLiteStatementUtil;
import androidx.sqlite.SQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class RoomDao_Impl implements RoomDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<HotelRoom> __insertAdapterOfHotelRoom;

  private final EntityDeleteOrUpdateAdapter<HotelRoom> __deleteAdapterOfHotelRoom;

  private final EntityDeleteOrUpdateAdapter<HotelRoom> __updateAdapterOfHotelRoom;

  public RoomDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfHotelRoom = new EntityInsertAdapter<HotelRoom>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `rooms` (`id`,`number`,`type`,`status`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final HotelRoom entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getNumber() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getNumber());
        }
        if (entity.getType() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getType());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getStatus());
        }
      }
    };
    this.__deleteAdapterOfHotelRoom = new EntityDeleteOrUpdateAdapter<HotelRoom>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `rooms` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final HotelRoom entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfHotelRoom = new EntityDeleteOrUpdateAdapter<HotelRoom>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `rooms` SET `id` = ?,`number` = ?,`type` = ?,`status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final HotelRoom entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getNumber() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getNumber());
        }
        if (entity.getType() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getType());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getStatus());
        }
        statement.bindLong(5, entity.getId());
      }
    };
  }

  @Override
  public long insert(final HotelRoom room) {
    return DBUtil.performBlocking(__db, false, true, (_connection) -> {
      return __insertAdapterOfHotelRoom.insertAndReturnId(_connection, room);
    });
  }

  @Override
  public void delete(final HotelRoom room) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __deleteAdapterOfHotelRoom.handle(_connection, room);
      return null;
    });
  }

  @Override
  public void update(final HotelRoom room) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __updateAdapterOfHotelRoom.handle(_connection, room);
      return null;
    });
  }

  @Override
  public List<HotelRoom> getAllRooms() {
    final String _sql = "SELECT * FROM rooms";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfNumber = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "number");
        final int _columnIndexOfType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "type");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final List<HotelRoom> _result = new ArrayList<HotelRoom>();
        while (_stmt.step()) {
          final HotelRoom _item;
          final String _tmpNumber;
          if (_stmt.isNull(_columnIndexOfNumber)) {
            _tmpNumber = null;
          } else {
            _tmpNumber = _stmt.getText(_columnIndexOfNumber);
          }
          final String _tmpType;
          if (_stmt.isNull(_columnIndexOfType)) {
            _tmpType = null;
          } else {
            _tmpType = _stmt.getText(_columnIndexOfType);
          }
          final String _tmpStatus;
          if (_stmt.isNull(_columnIndexOfStatus)) {
            _tmpStatus = null;
          } else {
            _tmpStatus = _stmt.getText(_columnIndexOfStatus);
          }
          _item = new HotelRoom(_tmpNumber,_tmpType,_tmpStatus);
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _item.setId(_tmpId);
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public List<HotelRoom> getRoomsByStatus(final String status) {
    final String _sql = "SELECT * FROM rooms WHERE status = ?";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (status == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, status);
        }
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfNumber = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "number");
        final int _columnIndexOfType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "type");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final List<HotelRoom> _result = new ArrayList<HotelRoom>();
        while (_stmt.step()) {
          final HotelRoom _item;
          final String _tmpNumber;
          if (_stmt.isNull(_columnIndexOfNumber)) {
            _tmpNumber = null;
          } else {
            _tmpNumber = _stmt.getText(_columnIndexOfNumber);
          }
          final String _tmpType;
          if (_stmt.isNull(_columnIndexOfType)) {
            _tmpType = null;
          } else {
            _tmpType = _stmt.getText(_columnIndexOfType);
          }
          final String _tmpStatus;
          if (_stmt.isNull(_columnIndexOfStatus)) {
            _tmpStatus = null;
          } else {
            _tmpStatus = _stmt.getText(_columnIndexOfStatus);
          }
          _item = new HotelRoom(_tmpNumber,_tmpType,_tmpStatus);
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _item.setId(_tmpId);
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public HotelRoom getRoomById(final int id) {
    final String _sql = "SELECT * FROM rooms WHERE id = ?";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfNumber = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "number");
        final int _columnIndexOfType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "type");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final HotelRoom _result;
        if (_stmt.step()) {
          final String _tmpNumber;
          if (_stmt.isNull(_columnIndexOfNumber)) {
            _tmpNumber = null;
          } else {
            _tmpNumber = _stmt.getText(_columnIndexOfNumber);
          }
          final String _tmpType;
          if (_stmt.isNull(_columnIndexOfType)) {
            _tmpType = null;
          } else {
            _tmpType = _stmt.getText(_columnIndexOfType);
          }
          final String _tmpStatus;
          if (_stmt.isNull(_columnIndexOfStatus)) {
            _tmpStatus = null;
          } else {
            _tmpStatus = _stmt.getText(_columnIndexOfStatus);
          }
          _result = new HotelRoom(_tmpNumber,_tmpType,_tmpStatus);
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _result.setId(_tmpId);
        } else {
          _result = null;
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

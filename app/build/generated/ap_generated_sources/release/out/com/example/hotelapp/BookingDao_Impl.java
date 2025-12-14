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
public final class BookingDao_Impl implements BookingDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<Booking> __insertAdapterOfBooking;

  private final EntityDeleteOrUpdateAdapter<Booking> __deleteAdapterOfBooking;

  private final EntityDeleteOrUpdateAdapter<Booking> __updateAdapterOfBooking;

  public BookingDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfBooking = new EntityInsertAdapter<Booking>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `bookings` (`id`,`user_id`,`room_id`,`start_date`,`end_date`,`status`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final Booking entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        statement.bindLong(3, entity.getRoomId());
        if (entity.getStartDate() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getStartDate());
        }
        if (entity.getEndDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.getEndDate());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.getStatus());
        }
      }
    };
    this.__deleteAdapterOfBooking = new EntityDeleteOrUpdateAdapter<Booking>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `bookings` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final Booking entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfBooking = new EntityDeleteOrUpdateAdapter<Booking>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `bookings` SET `id` = ?,`user_id` = ?,`room_id` = ?,`start_date` = ?,`end_date` = ?,`status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final Booking entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        statement.bindLong(3, entity.getRoomId());
        if (entity.getStartDate() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getStartDate());
        }
        if (entity.getEndDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.getEndDate());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.getStatus());
        }
        statement.bindLong(7, entity.getId());
      }
    };
  }

  @Override
  public long insert(final Booking booking) {
    return DBUtil.performBlocking(__db, false, true, (_connection) -> {
      return __insertAdapterOfBooking.insertAndReturnId(_connection, booking);
    });
  }

  @Override
  public void delete(final Booking booking) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __deleteAdapterOfBooking.handle(_connection, booking);
      return null;
    });
  }

  @Override
  public void update(final Booking booking) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __updateAdapterOfBooking.handle(_connection, booking);
      return null;
    });
  }

  @Override
  public List<Booking> getBookingsByUser(final int userId) {
    final String _sql = "SELECT * FROM bookings WHERE user_id = ?";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, userId);
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfUserId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "user_id");
        final int _columnIndexOfRoomId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "room_id");
        final int _columnIndexOfStartDate = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "start_date");
        final int _columnIndexOfEndDate = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "end_date");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final List<Booking> _result = new ArrayList<Booking>();
        while (_stmt.step()) {
          final Booking _item;
          final int _tmpUserId;
          _tmpUserId = (int) (_stmt.getLong(_columnIndexOfUserId));
          final int _tmpRoomId;
          _tmpRoomId = (int) (_stmt.getLong(_columnIndexOfRoomId));
          final String _tmpStartDate;
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmpStartDate = null;
          } else {
            _tmpStartDate = _stmt.getText(_columnIndexOfStartDate);
          }
          final String _tmpEndDate;
          if (_stmt.isNull(_columnIndexOfEndDate)) {
            _tmpEndDate = null;
          } else {
            _tmpEndDate = _stmt.getText(_columnIndexOfEndDate);
          }
          final String _tmpStatus;
          if (_stmt.isNull(_columnIndexOfStatus)) {
            _tmpStatus = null;
          } else {
            _tmpStatus = _stmt.getText(_columnIndexOfStatus);
          }
          _item = new Booking(_tmpUserId,_tmpRoomId,_tmpStartDate,_tmpEndDate,_tmpStatus);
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
  public List<Booking> getAllBookings() {
    final String _sql = "SELECT * FROM bookings";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfUserId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "user_id");
        final int _columnIndexOfRoomId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "room_id");
        final int _columnIndexOfStartDate = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "start_date");
        final int _columnIndexOfEndDate = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "end_date");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final List<Booking> _result = new ArrayList<Booking>();
        while (_stmt.step()) {
          final Booking _item;
          final int _tmpUserId;
          _tmpUserId = (int) (_stmt.getLong(_columnIndexOfUserId));
          final int _tmpRoomId;
          _tmpRoomId = (int) (_stmt.getLong(_columnIndexOfRoomId));
          final String _tmpStartDate;
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmpStartDate = null;
          } else {
            _tmpStartDate = _stmt.getText(_columnIndexOfStartDate);
          }
          final String _tmpEndDate;
          if (_stmt.isNull(_columnIndexOfEndDate)) {
            _tmpEndDate = null;
          } else {
            _tmpEndDate = _stmt.getText(_columnIndexOfEndDate);
          }
          final String _tmpStatus;
          if (_stmt.isNull(_columnIndexOfStatus)) {
            _tmpStatus = null;
          } else {
            _tmpStatus = _stmt.getText(_columnIndexOfStatus);
          }
          _item = new Booking(_tmpUserId,_tmpRoomId,_tmpStartDate,_tmpEndDate,_tmpStatus);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

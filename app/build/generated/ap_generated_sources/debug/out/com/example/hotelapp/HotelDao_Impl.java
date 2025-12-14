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
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class HotelDao_Impl implements HotelDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<Hotel> __insertAdapterOfHotel;

  private final EntityDeleteOrUpdateAdapter<Hotel> __updateAdapterOfHotel;

  public HotelDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfHotel = new EntityInsertAdapter<Hotel>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `hotel` (`id`,`name`,`address`,`city`,`state`,`zip_code`,`country`,`phone`,`email`,`website`,`description`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final Hotel entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getName());
        }
        if (entity.getAddress() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getAddress());
        }
        if (entity.getCity() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getCity());
        }
        if (entity.getState() == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.getState());
        }
        if (entity.getZipCode() == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.getZipCode());
        }
        if (entity.getCountry() == null) {
          statement.bindNull(7);
        } else {
          statement.bindText(7, entity.getCountry());
        }
        if (entity.getPhone() == null) {
          statement.bindNull(8);
        } else {
          statement.bindText(8, entity.getPhone());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(9);
        } else {
          statement.bindText(9, entity.getEmail());
        }
        if (entity.getWebsite() == null) {
          statement.bindNull(10);
        } else {
          statement.bindText(10, entity.getWebsite());
        }
        if (entity.getDescription() == null) {
          statement.bindNull(11);
        } else {
          statement.bindText(11, entity.getDescription());
        }
      }
    };
    this.__updateAdapterOfHotel = new EntityDeleteOrUpdateAdapter<Hotel>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `hotel` SET `id` = ?,`name` = ?,`address` = ?,`city` = ?,`state` = ?,`zip_code` = ?,`country` = ?,`phone` = ?,`email` = ?,`website` = ?,`description` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final Hotel entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getName());
        }
        if (entity.getAddress() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getAddress());
        }
        if (entity.getCity() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getCity());
        }
        if (entity.getState() == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.getState());
        }
        if (entity.getZipCode() == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.getZipCode());
        }
        if (entity.getCountry() == null) {
          statement.bindNull(7);
        } else {
          statement.bindText(7, entity.getCountry());
        }
        if (entity.getPhone() == null) {
          statement.bindNull(8);
        } else {
          statement.bindText(8, entity.getPhone());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(9);
        } else {
          statement.bindText(9, entity.getEmail());
        }
        if (entity.getWebsite() == null) {
          statement.bindNull(10);
        } else {
          statement.bindText(10, entity.getWebsite());
        }
        if (entity.getDescription() == null) {
          statement.bindNull(11);
        } else {
          statement.bindText(11, entity.getDescription());
        }
        statement.bindLong(12, entity.getId());
      }
    };
  }

  @Override
  public void insert(final Hotel hotel) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __insertAdapterOfHotel.insert(_connection, hotel);
      return null;
    });
  }

  @Override
  public void update(final Hotel hotel) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __updateAdapterOfHotel.handle(_connection, hotel);
      return null;
    });
  }

  @Override
  public Hotel getHotel() {
    final String _sql = "SELECT * FROM hotel WHERE id = 1";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfName = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "name");
        final int _columnIndexOfAddress = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "address");
        final int _columnIndexOfCity = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "city");
        final int _columnIndexOfState = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "state");
        final int _columnIndexOfZipCode = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "zip_code");
        final int _columnIndexOfCountry = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "country");
        final int _columnIndexOfPhone = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phone");
        final int _columnIndexOfEmail = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "email");
        final int _columnIndexOfWebsite = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "website");
        final int _columnIndexOfDescription = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "description");
        final Hotel _result;
        if (_stmt.step()) {
          _result = new Hotel();
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _result.setId(_tmpId);
          final String _tmpName;
          if (_stmt.isNull(_columnIndexOfName)) {
            _tmpName = null;
          } else {
            _tmpName = _stmt.getText(_columnIndexOfName);
          }
          _result.setName(_tmpName);
          final String _tmpAddress;
          if (_stmt.isNull(_columnIndexOfAddress)) {
            _tmpAddress = null;
          } else {
            _tmpAddress = _stmt.getText(_columnIndexOfAddress);
          }
          _result.setAddress(_tmpAddress);
          final String _tmpCity;
          if (_stmt.isNull(_columnIndexOfCity)) {
            _tmpCity = null;
          } else {
            _tmpCity = _stmt.getText(_columnIndexOfCity);
          }
          _result.setCity(_tmpCity);
          final String _tmpState;
          if (_stmt.isNull(_columnIndexOfState)) {
            _tmpState = null;
          } else {
            _tmpState = _stmt.getText(_columnIndexOfState);
          }
          _result.setState(_tmpState);
          final String _tmpZipCode;
          if (_stmt.isNull(_columnIndexOfZipCode)) {
            _tmpZipCode = null;
          } else {
            _tmpZipCode = _stmt.getText(_columnIndexOfZipCode);
          }
          _result.setZipCode(_tmpZipCode);
          final String _tmpCountry;
          if (_stmt.isNull(_columnIndexOfCountry)) {
            _tmpCountry = null;
          } else {
            _tmpCountry = _stmt.getText(_columnIndexOfCountry);
          }
          _result.setCountry(_tmpCountry);
          final String _tmpPhone;
          if (_stmt.isNull(_columnIndexOfPhone)) {
            _tmpPhone = null;
          } else {
            _tmpPhone = _stmt.getText(_columnIndexOfPhone);
          }
          _result.setPhone(_tmpPhone);
          final String _tmpEmail;
          if (_stmt.isNull(_columnIndexOfEmail)) {
            _tmpEmail = null;
          } else {
            _tmpEmail = _stmt.getText(_columnIndexOfEmail);
          }
          _result.setEmail(_tmpEmail);
          final String _tmpWebsite;
          if (_stmt.isNull(_columnIndexOfWebsite)) {
            _tmpWebsite = null;
          } else {
            _tmpWebsite = _stmt.getText(_columnIndexOfWebsite);
          }
          _result.setWebsite(_tmpWebsite);
          final String _tmpDescription;
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null;
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription);
          }
          _result.setDescription(_tmpDescription);
        } else {
          _result = null;
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public int getHotelCount() {
    final String _sql = "SELECT COUNT(*) FROM hotel WHERE id = 1";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _result;
        if (_stmt.step()) {
          _result = (int) (_stmt.getLong(0));
        } else {
          _result = 0;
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

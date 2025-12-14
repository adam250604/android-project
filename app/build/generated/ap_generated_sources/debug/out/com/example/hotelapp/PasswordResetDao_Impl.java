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
public final class PasswordResetDao_Impl implements PasswordResetDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<PasswordResetRequest> __insertAdapterOfPasswordResetRequest;

  private final EntityDeleteOrUpdateAdapter<PasswordResetRequest> __deleteAdapterOfPasswordResetRequest;

  private final EntityDeleteOrUpdateAdapter<PasswordResetRequest> __updateAdapterOfPasswordResetRequest;

  public PasswordResetDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfPasswordResetRequest = new EntityInsertAdapter<PasswordResetRequest>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `password_reset_requests` (`id`,`user_id`,`email`,`name`,`role`,`status`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          final PasswordResetRequest entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        if (entity.getEmail() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getEmail());
        }
        if (entity.getName() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getName());
        }
        if (entity.getRole() == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.getRole());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.getStatus());
        }
      }
    };
    this.__deleteAdapterOfPasswordResetRequest = new EntityDeleteOrUpdateAdapter<PasswordResetRequest>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `password_reset_requests` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          final PasswordResetRequest entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfPasswordResetRequest = new EntityDeleteOrUpdateAdapter<PasswordResetRequest>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `password_reset_requests` SET `id` = ?,`user_id` = ?,`email` = ?,`name` = ?,`role` = ?,`status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          final PasswordResetRequest entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        if (entity.getEmail() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getEmail());
        }
        if (entity.getName() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getName());
        }
        if (entity.getRole() == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.getRole());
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
  public long insert(final PasswordResetRequest request) {
    return DBUtil.performBlocking(__db, false, true, (_connection) -> {
      return __insertAdapterOfPasswordResetRequest.insertAndReturnId(_connection, request);
    });
  }

  @Override
  public void delete(final PasswordResetRequest request) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __deleteAdapterOfPasswordResetRequest.handle(_connection, request);
      return null;
    });
  }

  @Override
  public void update(final PasswordResetRequest request) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __updateAdapterOfPasswordResetRequest.handle(_connection, request);
      return null;
    });
  }

  @Override
  public List<PasswordResetRequest> getRequestsByStatus(final String status) {
    final String _sql = "SELECT * FROM password_reset_requests WHERE status = ?";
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
        final int _columnIndexOfUserId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "user_id");
        final int _columnIndexOfEmail = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "email");
        final int _columnIndexOfName = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "name");
        final int _columnIndexOfRole = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "role");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final List<PasswordResetRequest> _result = new ArrayList<PasswordResetRequest>();
        while (_stmt.step()) {
          final PasswordResetRequest _item;
          final int _tmpUserId;
          _tmpUserId = (int) (_stmt.getLong(_columnIndexOfUserId));
          final String _tmpEmail;
          if (_stmt.isNull(_columnIndexOfEmail)) {
            _tmpEmail = null;
          } else {
            _tmpEmail = _stmt.getText(_columnIndexOfEmail);
          }
          final String _tmpName;
          if (_stmt.isNull(_columnIndexOfName)) {
            _tmpName = null;
          } else {
            _tmpName = _stmt.getText(_columnIndexOfName);
          }
          final String _tmpRole;
          if (_stmt.isNull(_columnIndexOfRole)) {
            _tmpRole = null;
          } else {
            _tmpRole = _stmt.getText(_columnIndexOfRole);
          }
          final String _tmpStatus;
          if (_stmt.isNull(_columnIndexOfStatus)) {
            _tmpStatus = null;
          } else {
            _tmpStatus = _stmt.getText(_columnIndexOfStatus);
          }
          _item = new PasswordResetRequest(_tmpUserId,_tmpEmail,_tmpName,_tmpRole,_tmpStatus);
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
  public List<PasswordResetRequest> getAllRequests() {
    final String _sql = "SELECT * FROM password_reset_requests";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfUserId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "user_id");
        final int _columnIndexOfEmail = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "email");
        final int _columnIndexOfName = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "name");
        final int _columnIndexOfRole = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "role");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final List<PasswordResetRequest> _result = new ArrayList<PasswordResetRequest>();
        while (_stmt.step()) {
          final PasswordResetRequest _item;
          final int _tmpUserId;
          _tmpUserId = (int) (_stmt.getLong(_columnIndexOfUserId));
          final String _tmpEmail;
          if (_stmt.isNull(_columnIndexOfEmail)) {
            _tmpEmail = null;
          } else {
            _tmpEmail = _stmt.getText(_columnIndexOfEmail);
          }
          final String _tmpName;
          if (_stmt.isNull(_columnIndexOfName)) {
            _tmpName = null;
          } else {
            _tmpName = _stmt.getText(_columnIndexOfName);
          }
          final String _tmpRole;
          if (_stmt.isNull(_columnIndexOfRole)) {
            _tmpRole = null;
          } else {
            _tmpRole = _stmt.getText(_columnIndexOfRole);
          }
          final String _tmpStatus;
          if (_stmt.isNull(_columnIndexOfStatus)) {
            _tmpStatus = null;
          } else {
            _tmpStatus = _stmt.getText(_columnIndexOfStatus);
          }
          _item = new PasswordResetRequest(_tmpUserId,_tmpEmail,_tmpName,_tmpRole,_tmpStatus);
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

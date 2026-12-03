package com.homecon.app.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.homecon.app.model.SyncStatus;
import com.homecon.app.model.TaskPriority;
import java.lang.Class;
import java.lang.Exception;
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
public final class HouseholdTaskDao_Impl implements HouseholdTaskDao {
  private final RoomDatabase __db;

  private final SharedSQLiteStatement __preparedStmtOfUpdateCompleted;

  private final HomEconTypeConverters __homEconTypeConverters = new HomEconTypeConverters();

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfUpdateSyncStatus;

  private final EntityUpsertionAdapter<HouseholdTaskEntity> __upsertionAdapterOfHouseholdTaskEntity;

  public HouseholdTaskDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__preparedStmtOfUpdateCompleted = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE household_tasks SET is_completed = ?, updated_at_epoch_millis = ?, sync_status = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE household_tasks SET is_deleted = 1, updated_at_epoch_millis = ?, sync_status = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateSyncStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE household_tasks SET sync_status = ? WHERE id = ?";
        return _query;
      }
    };
    this.__upsertionAdapterOfHouseholdTaskEntity = new EntityUpsertionAdapter<HouseholdTaskEntity>(new EntityInsertionAdapter<HouseholdTaskEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `household_tasks` (`id`,`title`,`description`,`due_epoch_millis`,`reminder_epoch_millis`,`priority`,`is_completed`,`updated_at_epoch_millis`,`sync_status`,`is_deleted`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HouseholdTaskEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        statement.bindLong(4, entity.getDueEpochMillis());
        if (entity.getReminderEpochMillis() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getReminderEpochMillis());
        }
        final String _tmp = __homEconTypeConverters.fromTaskPriority(entity.getPriority());
        statement.bindString(6, _tmp);
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getUpdatedAtEpochMillis());
        final String _tmp_2 = __homEconTypeConverters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(9, _tmp_2);
        final int _tmp_3 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(10, _tmp_3);
      }
    }, new EntityDeletionOrUpdateAdapter<HouseholdTaskEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `household_tasks` SET `id` = ?,`title` = ?,`description` = ?,`due_epoch_millis` = ?,`reminder_epoch_millis` = ?,`priority` = ?,`is_completed` = ?,`updated_at_epoch_millis` = ?,`sync_status` = ?,`is_deleted` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HouseholdTaskEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        statement.bindLong(4, entity.getDueEpochMillis());
        if (entity.getReminderEpochMillis() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getReminderEpochMillis());
        }
        final String _tmp = __homEconTypeConverters.fromTaskPriority(entity.getPriority());
        statement.bindString(6, _tmp);
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getUpdatedAtEpochMillis());
        final String _tmp_2 = __homEconTypeConverters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(9, _tmp_2);
        final int _tmp_3 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(10, _tmp_3);
        statement.bindString(11, entity.getId());
      }
    });
  }

  @Override
  public Object updateCompleted(final String id, final boolean completed, final long updatedAt,
      final SyncStatus syncStatus, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateCompleted.acquire();
        int _argIndex = 1;
        final int _tmp = completed ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 3;
        final String _tmp_1 = __homEconTypeConverters.fromSyncStatus(syncStatus);
        _stmt.bindString(_argIndex, _tmp_1);
        _argIndex = 4;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfUpdateCompleted.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object softDelete(final String id, final long updatedAt, final SyncStatus syncStatus,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDelete.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 2;
        final String _tmp = __homEconTypeConverters.fromSyncStatus(syncStatus);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 3;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfSoftDelete.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSyncStatus(final String id, final SyncStatus syncStatus,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateSyncStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __homEconTypeConverters.fromSyncStatus(syncStatus);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfUpdateSyncStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object upsert(final HouseholdTaskEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfHouseholdTaskEntity.upsert(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<HouseholdTaskEntity>> observeActive() {
    final String _sql = "SELECT * FROM household_tasks WHERE is_deleted = 0 ORDER BY due_epoch_millis ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"household_tasks"}, new Callable<List<HouseholdTaskEntity>>() {
      @Override
      @NonNull
      public List<HouseholdTaskEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "due_epoch_millis");
          final int _cursorIndexOfReminderEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_epoch_millis");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfUpdatedAtEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at_epoch_millis");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_status");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_deleted");
          final List<HouseholdTaskEntity> _result = new ArrayList<HouseholdTaskEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HouseholdTaskEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final long _tmpDueEpochMillis;
            _tmpDueEpochMillis = _cursor.getLong(_cursorIndexOfDueEpochMillis);
            final Long _tmpReminderEpochMillis;
            if (_cursor.isNull(_cursorIndexOfReminderEpochMillis)) {
              _tmpReminderEpochMillis = null;
            } else {
              _tmpReminderEpochMillis = _cursor.getLong(_cursorIndexOfReminderEpochMillis);
            }
            final TaskPriority _tmpPriority;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __homEconTypeConverters.toTaskPriority(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final long _tmpUpdatedAtEpochMillis;
            _tmpUpdatedAtEpochMillis = _cursor.getLong(_cursorIndexOfUpdatedAtEpochMillis);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __homEconTypeConverters.toSyncStatus(_tmp_2);
            final boolean _tmpIsDeleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_3 != 0;
            _item = new HouseholdTaskEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDueEpochMillis,_tmpReminderEpochMillis,_tmpPriority,_tmpIsCompleted,_tmpUpdatedAtEpochMillis,_tmpSyncStatus,_tmpIsDeleted);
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
  public Object getPendingReminders(final long fromMillis,
      final Continuation<? super List<HouseholdTaskEntity>> $completion) {
    final String _sql = "SELECT * FROM household_tasks WHERE is_deleted = 0 AND is_completed = 0 AND reminder_epoch_millis IS NOT NULL AND reminder_epoch_millis >= ? ORDER BY reminder_epoch_millis ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromMillis);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<HouseholdTaskEntity>>() {
      @Override
      @NonNull
      public List<HouseholdTaskEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "due_epoch_millis");
          final int _cursorIndexOfReminderEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_epoch_millis");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfUpdatedAtEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at_epoch_millis");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_status");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_deleted");
          final List<HouseholdTaskEntity> _result = new ArrayList<HouseholdTaskEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HouseholdTaskEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final long _tmpDueEpochMillis;
            _tmpDueEpochMillis = _cursor.getLong(_cursorIndexOfDueEpochMillis);
            final Long _tmpReminderEpochMillis;
            if (_cursor.isNull(_cursorIndexOfReminderEpochMillis)) {
              _tmpReminderEpochMillis = null;
            } else {
              _tmpReminderEpochMillis = _cursor.getLong(_cursorIndexOfReminderEpochMillis);
            }
            final TaskPriority _tmpPriority;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __homEconTypeConverters.toTaskPriority(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final long _tmpUpdatedAtEpochMillis;
            _tmpUpdatedAtEpochMillis = _cursor.getLong(_cursorIndexOfUpdatedAtEpochMillis);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __homEconTypeConverters.toSyncStatus(_tmp_2);
            final boolean _tmpIsDeleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_3 != 0;
            _item = new HouseholdTaskEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDueEpochMillis,_tmpReminderEpochMillis,_tmpPriority,_tmpIsCompleted,_tmpUpdatedAtEpochMillis,_tmpSyncStatus,_tmpIsDeleted);
            _result.add(_item);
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
  public Object getById(final String id,
      final Continuation<? super HouseholdTaskEntity> $completion) {
    final String _sql = "SELECT * FROM household_tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<HouseholdTaskEntity>() {
      @Override
      @Nullable
      public HouseholdTaskEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "due_epoch_millis");
          final int _cursorIndexOfReminderEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_epoch_millis");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfUpdatedAtEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at_epoch_millis");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_status");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_deleted");
          final HouseholdTaskEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final long _tmpDueEpochMillis;
            _tmpDueEpochMillis = _cursor.getLong(_cursorIndexOfDueEpochMillis);
            final Long _tmpReminderEpochMillis;
            if (_cursor.isNull(_cursorIndexOfReminderEpochMillis)) {
              _tmpReminderEpochMillis = null;
            } else {
              _tmpReminderEpochMillis = _cursor.getLong(_cursorIndexOfReminderEpochMillis);
            }
            final TaskPriority _tmpPriority;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __homEconTypeConverters.toTaskPriority(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final long _tmpUpdatedAtEpochMillis;
            _tmpUpdatedAtEpochMillis = _cursor.getLong(_cursorIndexOfUpdatedAtEpochMillis);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __homEconTypeConverters.toSyncStatus(_tmp_2);
            final boolean _tmpIsDeleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_3 != 0;
            _result = new HouseholdTaskEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDueEpochMillis,_tmpReminderEpochMillis,_tmpPriority,_tmpIsCompleted,_tmpUpdatedAtEpochMillis,_tmpSyncStatus,_tmpIsDeleted);
          } else {
            _result = null;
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
  public Object getBySyncStatus(final SyncStatus status,
      final Continuation<? super List<HouseholdTaskEntity>> $completion) {
    final String _sql = "SELECT * FROM household_tasks WHERE sync_status = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __homEconTypeConverters.fromSyncStatus(status);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<HouseholdTaskEntity>>() {
      @Override
      @NonNull
      public List<HouseholdTaskEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "due_epoch_millis");
          final int _cursorIndexOfReminderEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "reminder_epoch_millis");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfUpdatedAtEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at_epoch_millis");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_status");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_deleted");
          final List<HouseholdTaskEntity> _result = new ArrayList<HouseholdTaskEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HouseholdTaskEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final long _tmpDueEpochMillis;
            _tmpDueEpochMillis = _cursor.getLong(_cursorIndexOfDueEpochMillis);
            final Long _tmpReminderEpochMillis;
            if (_cursor.isNull(_cursorIndexOfReminderEpochMillis)) {
              _tmpReminderEpochMillis = null;
            } else {
              _tmpReminderEpochMillis = _cursor.getLong(_cursorIndexOfReminderEpochMillis);
            }
            final TaskPriority _tmpPriority;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __homEconTypeConverters.toTaskPriority(_tmp_1);
            final boolean _tmpIsCompleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_2 != 0;
            final long _tmpUpdatedAtEpochMillis;
            _tmpUpdatedAtEpochMillis = _cursor.getLong(_cursorIndexOfUpdatedAtEpochMillis);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __homEconTypeConverters.toSyncStatus(_tmp_3);
            final boolean _tmpIsDeleted;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_4 != 0;
            _item = new HouseholdTaskEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDueEpochMillis,_tmpReminderEpochMillis,_tmpPriority,_tmpIsCompleted,_tmpUpdatedAtEpochMillis,_tmpSyncStatus,_tmpIsDeleted);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

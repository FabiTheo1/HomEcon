package com.homecon.app.data.local;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.homecon.app.model.SyncStatus;
import java.lang.Class;
import java.lang.Exception;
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
public final class AccountTransferDao_Impl implements AccountTransferDao {
  private final RoomDatabase __db;

  private final EntityUpsertionAdapter<AccountTransferEntity> __upsertionAdapterOfAccountTransferEntity;

  private final HomEconTypeConverters __homEconTypeConverters = new HomEconTypeConverters();

  public AccountTransferDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__upsertionAdapterOfAccountTransferEntity = new EntityUpsertionAdapter<AccountTransferEntity>(new EntityInsertionAdapter<AccountTransferEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `account_transfers` (`id`,`source_label`,`target_label`,`amount`,`date_epoch_millis`,`is_external_income`,`sync_status`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AccountTransferEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getSourceLabel());
        statement.bindString(3, entity.getTargetLabel());
        statement.bindDouble(4, entity.getAmount());
        statement.bindLong(5, entity.getDateEpochMillis());
        final int _tmp = entity.isExternalIncome() ? 1 : 0;
        statement.bindLong(6, _tmp);
        final String _tmp_1 = __homEconTypeConverters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(7, _tmp_1);
      }
    }, new EntityDeletionOrUpdateAdapter<AccountTransferEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `account_transfers` SET `id` = ?,`source_label` = ?,`target_label` = ?,`amount` = ?,`date_epoch_millis` = ?,`is_external_income` = ?,`sync_status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AccountTransferEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getSourceLabel());
        statement.bindString(3, entity.getTargetLabel());
        statement.bindDouble(4, entity.getAmount());
        statement.bindLong(5, entity.getDateEpochMillis());
        final int _tmp = entity.isExternalIncome() ? 1 : 0;
        statement.bindLong(6, _tmp);
        final String _tmp_1 = __homEconTypeConverters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(7, _tmp_1);
        statement.bindString(8, entity.getId());
      }
    });
  }

  @Override
  public Object upsert(final AccountTransferEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfAccountTransferEntity.upsert(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<AccountTransferEntity>> observeAll() {
    final String _sql = "SELECT * FROM account_transfers ORDER BY date_epoch_millis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"account_transfers"}, new Callable<List<AccountTransferEntity>>() {
      @Override
      @NonNull
      public List<AccountTransferEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSourceLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "source_label");
          final int _cursorIndexOfTargetLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "target_label");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDateEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "date_epoch_millis");
          final int _cursorIndexOfIsExternalIncome = CursorUtil.getColumnIndexOrThrow(_cursor, "is_external_income");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "sync_status");
          final List<AccountTransferEntity> _result = new ArrayList<AccountTransferEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AccountTransferEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSourceLabel;
            _tmpSourceLabel = _cursor.getString(_cursorIndexOfSourceLabel);
            final String _tmpTargetLabel;
            _tmpTargetLabel = _cursor.getString(_cursorIndexOfTargetLabel);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDateEpochMillis;
            _tmpDateEpochMillis = _cursor.getLong(_cursorIndexOfDateEpochMillis);
            final boolean _tmpIsExternalIncome;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExternalIncome);
            _tmpIsExternalIncome = _tmp != 0;
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __homEconTypeConverters.toSyncStatus(_tmp_1);
            _item = new AccountTransferEntity(_tmpId,_tmpSourceLabel,_tmpTargetLabel,_tmpAmount,_tmpDateEpochMillis,_tmpIsExternalIncome,_tmpSyncStatus);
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

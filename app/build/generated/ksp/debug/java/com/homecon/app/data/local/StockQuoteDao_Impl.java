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
public final class StockQuoteDao_Impl implements StockQuoteDao {
  private final RoomDatabase __db;

  private final EntityUpsertionAdapter<StockQuoteEntity> __upsertionAdapterOfStockQuoteEntity;

  public StockQuoteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__upsertionAdapterOfStockQuoteEntity = new EntityUpsertionAdapter<StockQuoteEntity>(new EntityInsertionAdapter<StockQuoteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `stock_quotes` (`symbol`,`company_name`,`current_price`,`change_amount`,`change_percent`,`last_updated_epoch_millis`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StockQuoteEntity entity) {
        statement.bindString(1, entity.getSymbol());
        statement.bindString(2, entity.getCompanyName());
        statement.bindDouble(3, entity.getCurrentPrice());
        statement.bindDouble(4, entity.getChangeAmount());
        statement.bindDouble(5, entity.getChangePercent());
        statement.bindLong(6, entity.getLastUpdatedEpochMillis());
      }
    }, new EntityDeletionOrUpdateAdapter<StockQuoteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `stock_quotes` SET `symbol` = ?,`company_name` = ?,`current_price` = ?,`change_amount` = ?,`change_percent` = ?,`last_updated_epoch_millis` = ? WHERE `symbol` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StockQuoteEntity entity) {
        statement.bindString(1, entity.getSymbol());
        statement.bindString(2, entity.getCompanyName());
        statement.bindDouble(3, entity.getCurrentPrice());
        statement.bindDouble(4, entity.getChangeAmount());
        statement.bindDouble(5, entity.getChangePercent());
        statement.bindLong(6, entity.getLastUpdatedEpochMillis());
        statement.bindString(7, entity.getSymbol());
      }
    });
  }

  @Override
  public Object upsertAll(final List<StockQuoteEntity> entities,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfStockQuoteEntity.upsert(entities);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<StockQuoteEntity>> observeAll() {
    final String _sql = "SELECT * FROM stock_quotes ORDER BY symbol ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"stock_quotes"}, new Callable<List<StockQuoteEntity>>() {
      @Override
      @NonNull
      public List<StockQuoteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSymbol = CursorUtil.getColumnIndexOrThrow(_cursor, "symbol");
          final int _cursorIndexOfCompanyName = CursorUtil.getColumnIndexOrThrow(_cursor, "company_name");
          final int _cursorIndexOfCurrentPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "current_price");
          final int _cursorIndexOfChangeAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "change_amount");
          final int _cursorIndexOfChangePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "change_percent");
          final int _cursorIndexOfLastUpdatedEpochMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "last_updated_epoch_millis");
          final List<StockQuoteEntity> _result = new ArrayList<StockQuoteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StockQuoteEntity _item;
            final String _tmpSymbol;
            _tmpSymbol = _cursor.getString(_cursorIndexOfSymbol);
            final String _tmpCompanyName;
            _tmpCompanyName = _cursor.getString(_cursorIndexOfCompanyName);
            final double _tmpCurrentPrice;
            _tmpCurrentPrice = _cursor.getDouble(_cursorIndexOfCurrentPrice);
            final double _tmpChangeAmount;
            _tmpChangeAmount = _cursor.getDouble(_cursorIndexOfChangeAmount);
            final double _tmpChangePercent;
            _tmpChangePercent = _cursor.getDouble(_cursorIndexOfChangePercent);
            final long _tmpLastUpdatedEpochMillis;
            _tmpLastUpdatedEpochMillis = _cursor.getLong(_cursorIndexOfLastUpdatedEpochMillis);
            _item = new StockQuoteEntity(_tmpSymbol,_tmpCompanyName,_tmpCurrentPrice,_tmpChangeAmount,_tmpChangePercent,_tmpLastUpdatedEpochMillis);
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

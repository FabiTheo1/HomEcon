package com.homecon.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class HomEconDatabase_Impl extends HomEconDatabase {
  private volatile TransactionDao _transactionDao;

  private volatile SavingsGoalDao _savingsGoalDao;

  private volatile AccountTransferDao _accountTransferDao;

  private volatile StockQuoteDao _stockQuoteDao;

  private volatile PortfolioPositionDao _portfolioPositionDao;

  private volatile HouseholdTaskDao _householdTaskDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `transactions` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `amount` REAL NOT NULL, `type` TEXT NOT NULL, `category` TEXT NOT NULL, `date_epoch_millis` INTEGER NOT NULL, `notes` TEXT NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL, `sync_status` TEXT NOT NULL, `is_deleted` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `savings_goals` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `target_amount` REAL NOT NULL, `current_amount` REAL NOT NULL, `target_date_epoch_millis` INTEGER, `updated_at_epoch_millis` INTEGER NOT NULL, `sync_status` TEXT NOT NULL, `is_deleted` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `account_transfers` (`id` TEXT NOT NULL, `source_label` TEXT NOT NULL, `target_label` TEXT NOT NULL, `amount` REAL NOT NULL, `date_epoch_millis` INTEGER NOT NULL, `is_external_income` INTEGER NOT NULL, `sync_status` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `stock_quotes` (`symbol` TEXT NOT NULL, `company_name` TEXT NOT NULL, `current_price` REAL NOT NULL, `change_amount` REAL NOT NULL, `change_percent` REAL NOT NULL, `last_updated_epoch_millis` INTEGER NOT NULL, PRIMARY KEY(`symbol`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `portfolio_positions` (`id` TEXT NOT NULL, `symbol` TEXT NOT NULL, `company_name` TEXT NOT NULL, `shares` REAL NOT NULL, `average_buy_price` REAL NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL, `sync_status` TEXT NOT NULL, `is_deleted` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `household_tasks` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `due_epoch_millis` INTEGER NOT NULL, `reminder_epoch_millis` INTEGER, `priority` TEXT NOT NULL, `is_completed` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL, `sync_status` TEXT NOT NULL, `is_deleted` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '5f31402b6a90339688f40366351bc59b')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `transactions`");
        db.execSQL("DROP TABLE IF EXISTS `savings_goals`");
        db.execSQL("DROP TABLE IF EXISTS `account_transfers`");
        db.execSQL("DROP TABLE IF EXISTS `stock_quotes`");
        db.execSQL("DROP TABLE IF EXISTS `portfolio_positions`");
        db.execSQL("DROP TABLE IF EXISTS `household_tasks`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsTransactions = new HashMap<String, TableInfo.Column>(10);
        _columnsTransactions.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("date_epoch_millis", new TableInfo.Column("date_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("updated_at_epoch_millis", new TableInfo.Column("updated_at_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("sync_status", new TableInfo.Column("sync_status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("is_deleted", new TableInfo.Column("is_deleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTransactions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTransactions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTransactions = new TableInfo("transactions", _columnsTransactions, _foreignKeysTransactions, _indicesTransactions);
        final TableInfo _existingTransactions = TableInfo.read(db, "transactions");
        if (!_infoTransactions.equals(_existingTransactions)) {
          return new RoomOpenHelper.ValidationResult(false, "transactions(com.homecon.app.data.local.TransactionEntity).\n"
                  + " Expected:\n" + _infoTransactions + "\n"
                  + " Found:\n" + _existingTransactions);
        }
        final HashMap<String, TableInfo.Column> _columnsSavingsGoals = new HashMap<String, TableInfo.Column>(8);
        _columnsSavingsGoals.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("target_amount", new TableInfo.Column("target_amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("current_amount", new TableInfo.Column("current_amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("target_date_epoch_millis", new TableInfo.Column("target_date_epoch_millis", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("updated_at_epoch_millis", new TableInfo.Column("updated_at_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("sync_status", new TableInfo.Column("sync_status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("is_deleted", new TableInfo.Column("is_deleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSavingsGoals = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSavingsGoals = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSavingsGoals = new TableInfo("savings_goals", _columnsSavingsGoals, _foreignKeysSavingsGoals, _indicesSavingsGoals);
        final TableInfo _existingSavingsGoals = TableInfo.read(db, "savings_goals");
        if (!_infoSavingsGoals.equals(_existingSavingsGoals)) {
          return new RoomOpenHelper.ValidationResult(false, "savings_goals(com.homecon.app.data.local.SavingsGoalEntity).\n"
                  + " Expected:\n" + _infoSavingsGoals + "\n"
                  + " Found:\n" + _existingSavingsGoals);
        }
        final HashMap<String, TableInfo.Column> _columnsAccountTransfers = new HashMap<String, TableInfo.Column>(7);
        _columnsAccountTransfers.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccountTransfers.put("source_label", new TableInfo.Column("source_label", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccountTransfers.put("target_label", new TableInfo.Column("target_label", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccountTransfers.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccountTransfers.put("date_epoch_millis", new TableInfo.Column("date_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccountTransfers.put("is_external_income", new TableInfo.Column("is_external_income", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccountTransfers.put("sync_status", new TableInfo.Column("sync_status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAccountTransfers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAccountTransfers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAccountTransfers = new TableInfo("account_transfers", _columnsAccountTransfers, _foreignKeysAccountTransfers, _indicesAccountTransfers);
        final TableInfo _existingAccountTransfers = TableInfo.read(db, "account_transfers");
        if (!_infoAccountTransfers.equals(_existingAccountTransfers)) {
          return new RoomOpenHelper.ValidationResult(false, "account_transfers(com.homecon.app.data.local.AccountTransferEntity).\n"
                  + " Expected:\n" + _infoAccountTransfers + "\n"
                  + " Found:\n" + _existingAccountTransfers);
        }
        final HashMap<String, TableInfo.Column> _columnsStockQuotes = new HashMap<String, TableInfo.Column>(6);
        _columnsStockQuotes.put("symbol", new TableInfo.Column("symbol", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockQuotes.put("company_name", new TableInfo.Column("company_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockQuotes.put("current_price", new TableInfo.Column("current_price", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockQuotes.put("change_amount", new TableInfo.Column("change_amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockQuotes.put("change_percent", new TableInfo.Column("change_percent", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockQuotes.put("last_updated_epoch_millis", new TableInfo.Column("last_updated_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStockQuotes = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesStockQuotes = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoStockQuotes = new TableInfo("stock_quotes", _columnsStockQuotes, _foreignKeysStockQuotes, _indicesStockQuotes);
        final TableInfo _existingStockQuotes = TableInfo.read(db, "stock_quotes");
        if (!_infoStockQuotes.equals(_existingStockQuotes)) {
          return new RoomOpenHelper.ValidationResult(false, "stock_quotes(com.homecon.app.data.local.StockQuoteEntity).\n"
                  + " Expected:\n" + _infoStockQuotes + "\n"
                  + " Found:\n" + _existingStockQuotes);
        }
        final HashMap<String, TableInfo.Column> _columnsPortfolioPositions = new HashMap<String, TableInfo.Column>(8);
        _columnsPortfolioPositions.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPortfolioPositions.put("symbol", new TableInfo.Column("symbol", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPortfolioPositions.put("company_name", new TableInfo.Column("company_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPortfolioPositions.put("shares", new TableInfo.Column("shares", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPortfolioPositions.put("average_buy_price", new TableInfo.Column("average_buy_price", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPortfolioPositions.put("updated_at_epoch_millis", new TableInfo.Column("updated_at_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPortfolioPositions.put("sync_status", new TableInfo.Column("sync_status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPortfolioPositions.put("is_deleted", new TableInfo.Column("is_deleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPortfolioPositions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPortfolioPositions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPortfolioPositions = new TableInfo("portfolio_positions", _columnsPortfolioPositions, _foreignKeysPortfolioPositions, _indicesPortfolioPositions);
        final TableInfo _existingPortfolioPositions = TableInfo.read(db, "portfolio_positions");
        if (!_infoPortfolioPositions.equals(_existingPortfolioPositions)) {
          return new RoomOpenHelper.ValidationResult(false, "portfolio_positions(com.homecon.app.data.local.PortfolioPositionEntity).\n"
                  + " Expected:\n" + _infoPortfolioPositions + "\n"
                  + " Found:\n" + _existingPortfolioPositions);
        }
        final HashMap<String, TableInfo.Column> _columnsHouseholdTasks = new HashMap<String, TableInfo.Column>(10);
        _columnsHouseholdTasks.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("due_epoch_millis", new TableInfo.Column("due_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("reminder_epoch_millis", new TableInfo.Column("reminder_epoch_millis", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("priority", new TableInfo.Column("priority", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("is_completed", new TableInfo.Column("is_completed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("updated_at_epoch_millis", new TableInfo.Column("updated_at_epoch_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("sync_status", new TableInfo.Column("sync_status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHouseholdTasks.put("is_deleted", new TableInfo.Column("is_deleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHouseholdTasks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHouseholdTasks = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHouseholdTasks = new TableInfo("household_tasks", _columnsHouseholdTasks, _foreignKeysHouseholdTasks, _indicesHouseholdTasks);
        final TableInfo _existingHouseholdTasks = TableInfo.read(db, "household_tasks");
        if (!_infoHouseholdTasks.equals(_existingHouseholdTasks)) {
          return new RoomOpenHelper.ValidationResult(false, "household_tasks(com.homecon.app.data.local.HouseholdTaskEntity).\n"
                  + " Expected:\n" + _infoHouseholdTasks + "\n"
                  + " Found:\n" + _existingHouseholdTasks);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "5f31402b6a90339688f40366351bc59b", "3a0feb1d4ed7190b72317953a4ebc62b");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "transactions","savings_goals","account_transfers","stock_quotes","portfolio_positions","household_tasks");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `transactions`");
      _db.execSQL("DELETE FROM `savings_goals`");
      _db.execSQL("DELETE FROM `account_transfers`");
      _db.execSQL("DELETE FROM `stock_quotes`");
      _db.execSQL("DELETE FROM `portfolio_positions`");
      _db.execSQL("DELETE FROM `household_tasks`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(TransactionDao.class, TransactionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SavingsGoalDao.class, SavingsGoalDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AccountTransferDao.class, AccountTransferDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(StockQuoteDao.class, StockQuoteDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PortfolioPositionDao.class, PortfolioPositionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(HouseholdTaskDao.class, HouseholdTaskDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public TransactionDao transactionDao() {
    if (_transactionDao != null) {
      return _transactionDao;
    } else {
      synchronized(this) {
        if(_transactionDao == null) {
          _transactionDao = new TransactionDao_Impl(this);
        }
        return _transactionDao;
      }
    }
  }

  @Override
  public SavingsGoalDao savingsGoalDao() {
    if (_savingsGoalDao != null) {
      return _savingsGoalDao;
    } else {
      synchronized(this) {
        if(_savingsGoalDao == null) {
          _savingsGoalDao = new SavingsGoalDao_Impl(this);
        }
        return _savingsGoalDao;
      }
    }
  }

  @Override
  public AccountTransferDao accountTransferDao() {
    if (_accountTransferDao != null) {
      return _accountTransferDao;
    } else {
      synchronized(this) {
        if(_accountTransferDao == null) {
          _accountTransferDao = new AccountTransferDao_Impl(this);
        }
        return _accountTransferDao;
      }
    }
  }

  @Override
  public StockQuoteDao stockQuoteDao() {
    if (_stockQuoteDao != null) {
      return _stockQuoteDao;
    } else {
      synchronized(this) {
        if(_stockQuoteDao == null) {
          _stockQuoteDao = new StockQuoteDao_Impl(this);
        }
        return _stockQuoteDao;
      }
    }
  }

  @Override
  public PortfolioPositionDao portfolioPositionDao() {
    if (_portfolioPositionDao != null) {
      return _portfolioPositionDao;
    } else {
      synchronized(this) {
        if(_portfolioPositionDao == null) {
          _portfolioPositionDao = new PortfolioPositionDao_Impl(this);
        }
        return _portfolioPositionDao;
      }
    }
  }

  @Override
  public HouseholdTaskDao householdTaskDao() {
    if (_householdTaskDao != null) {
      return _householdTaskDao;
    } else {
      synchronized(this) {
        if(_householdTaskDao == null) {
          _householdTaskDao = new HouseholdTaskDao_Impl(this);
        }
        return _householdTaskDao;
      }
    }
  }
}

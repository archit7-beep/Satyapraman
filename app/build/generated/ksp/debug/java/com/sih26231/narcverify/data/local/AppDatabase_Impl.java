package com.sih26231.narcverify.data.local;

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
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile SeizureDao _seizureDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `seizure_records` (`seizureId` TEXT NOT NULL, `officerBadgeId` TEXT NOT NULL, `officerFullName` TEXT NOT NULL, `stationCode` TEXT NOT NULL, `caseDiaryRef` TEXT NOT NULL, `gnssLatitude` REAL NOT NULL, `gnssLongitude` REAL NOT NULL, `gnssAltitude` REAL, `gnssAccuracy` REAL NOT NULL, `networkTimestampUtc` INTEGER NOT NULL, `deviceTimestampLocal` INTEGER NOT NULL, `ambientLux` REAL, `deviceImeiHash` TEXT NOT NULL, `deviceModel` TEXT NOT NULL, `reagentType` TEXT NOT NULL, `rawImageSha256` TEXT NOT NULL, `rawImagePath` TEXT NOT NULL, `cielabL` REAL NOT NULL, `cielabA` REAL NOT NULL, `cielabB` REAL NOT NULL, `deltaEReference` REAL NOT NULL, `presumptiveResult` TEXT NOT NULL, `confidenceScore` REAL NOT NULL, `adulterantFlags` TEXT, `kineticHistoryJson` TEXT NOT NULL, `deltaEHistoryJson` TEXT NOT NULL, `ecdsaSignature` TEXT NOT NULL, `publicKeyHex` TEXT NOT NULL, `createdAtUtc` INTEGER NOT NULL, `isPdfExported` INTEGER NOT NULL, `pdfExportPath` TEXT, PRIMARY KEY(`seizureId`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_seizure_records_caseDiaryRef` ON `seizure_records` (`caseDiaryRef`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_seizure_records_officerBadgeId` ON `seizure_records` (`officerBadgeId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_seizure_records_createdAtUtc` ON `seizure_records` (`createdAtUtc`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c8fb25f1429f9903d5173f653f693947')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `seizure_records`");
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
        final HashMap<String, TableInfo.Column> _columnsSeizureRecords = new HashMap<String, TableInfo.Column>(31);
        _columnsSeizureRecords.put("seizureId", new TableInfo.Column("seizureId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("officerBadgeId", new TableInfo.Column("officerBadgeId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("officerFullName", new TableInfo.Column("officerFullName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("stationCode", new TableInfo.Column("stationCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("caseDiaryRef", new TableInfo.Column("caseDiaryRef", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("gnssLatitude", new TableInfo.Column("gnssLatitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("gnssLongitude", new TableInfo.Column("gnssLongitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("gnssAltitude", new TableInfo.Column("gnssAltitude", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("gnssAccuracy", new TableInfo.Column("gnssAccuracy", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("networkTimestampUtc", new TableInfo.Column("networkTimestampUtc", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("deviceTimestampLocal", new TableInfo.Column("deviceTimestampLocal", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("ambientLux", new TableInfo.Column("ambientLux", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("deviceImeiHash", new TableInfo.Column("deviceImeiHash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("deviceModel", new TableInfo.Column("deviceModel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("reagentType", new TableInfo.Column("reagentType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("rawImageSha256", new TableInfo.Column("rawImageSha256", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("rawImagePath", new TableInfo.Column("rawImagePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("cielabL", new TableInfo.Column("cielabL", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("cielabA", new TableInfo.Column("cielabA", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("cielabB", new TableInfo.Column("cielabB", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("deltaEReference", new TableInfo.Column("deltaEReference", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("presumptiveResult", new TableInfo.Column("presumptiveResult", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("confidenceScore", new TableInfo.Column("confidenceScore", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("adulterantFlags", new TableInfo.Column("adulterantFlags", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("kineticHistoryJson", new TableInfo.Column("kineticHistoryJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("deltaEHistoryJson", new TableInfo.Column("deltaEHistoryJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("ecdsaSignature", new TableInfo.Column("ecdsaSignature", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("publicKeyHex", new TableInfo.Column("publicKeyHex", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("createdAtUtc", new TableInfo.Column("createdAtUtc", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("isPdfExported", new TableInfo.Column("isPdfExported", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSeizureRecords.put("pdfExportPath", new TableInfo.Column("pdfExportPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSeizureRecords = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSeizureRecords = new HashSet<TableInfo.Index>(3);
        _indicesSeizureRecords.add(new TableInfo.Index("index_seizure_records_caseDiaryRef", false, Arrays.asList("caseDiaryRef"), Arrays.asList("ASC")));
        _indicesSeizureRecords.add(new TableInfo.Index("index_seizure_records_officerBadgeId", false, Arrays.asList("officerBadgeId"), Arrays.asList("ASC")));
        _indicesSeizureRecords.add(new TableInfo.Index("index_seizure_records_createdAtUtc", false, Arrays.asList("createdAtUtc"), Arrays.asList("ASC")));
        final TableInfo _infoSeizureRecords = new TableInfo("seizure_records", _columnsSeizureRecords, _foreignKeysSeizureRecords, _indicesSeizureRecords);
        final TableInfo _existingSeizureRecords = TableInfo.read(db, "seizure_records");
        if (!_infoSeizureRecords.equals(_existingSeizureRecords)) {
          return new RoomOpenHelper.ValidationResult(false, "seizure_records(com.sih26231.narcverify.data.local.SeizureEntity).\n"
                  + " Expected:\n" + _infoSeizureRecords + "\n"
                  + " Found:\n" + _existingSeizureRecords);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "c8fb25f1429f9903d5173f653f693947", "633c26791e7944b25abba5b33c2234e7");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "seizure_records");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `seizure_records`");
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
    _typeConvertersMap.put(SeizureDao.class, SeizureDao_Impl.getRequiredConverters());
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
  public SeizureDao seizureDao() {
    if (_seizureDao != null) {
      return _seizureDao;
    } else {
      synchronized(this) {
        if(_seizureDao == null) {
          _seizureDao = new SeizureDao_Impl(this);
        }
        return _seizureDao;
      }
    }
  }
}

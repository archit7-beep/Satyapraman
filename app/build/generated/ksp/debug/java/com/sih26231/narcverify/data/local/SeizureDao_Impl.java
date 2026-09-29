package com.sih26231.narcverify.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Float;
import java.lang.Integer;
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
public final class SeizureDao_Impl implements SeizureDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SeizureEntity> __insertionAdapterOfSeizureEntity;

  private final EntityDeletionOrUpdateAdapter<SeizureEntity> __deletionAdapterOfSeizureEntity;

  private final EntityDeletionOrUpdateAdapter<SeizureEntity> __updateAdapterOfSeizureEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkPdfExported;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllSeizures;

  public SeizureDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSeizureEntity = new EntityInsertionAdapter<SeizureEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `seizure_records` (`seizureId`,`officerBadgeId`,`officerFullName`,`stationCode`,`caseDiaryRef`,`gnssLatitude`,`gnssLongitude`,`gnssAltitude`,`gnssAccuracy`,`networkTimestampUtc`,`deviceTimestampLocal`,`ambientLux`,`deviceImeiHash`,`deviceModel`,`reagentType`,`rawImageSha256`,`rawImagePath`,`cielabL`,`cielabA`,`cielabB`,`deltaEReference`,`presumptiveResult`,`confidenceScore`,`adulterantFlags`,`kineticHistoryJson`,`deltaEHistoryJson`,`ecdsaSignature`,`publicKeyHex`,`createdAtUtc`,`isPdfExported`,`pdfExportPath`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SeizureEntity entity) {
        statement.bindString(1, entity.getSeizureId());
        statement.bindString(2, entity.getOfficerBadgeId());
        statement.bindString(3, entity.getOfficerFullName());
        statement.bindString(4, entity.getStationCode());
        statement.bindString(5, entity.getCaseDiaryRef());
        statement.bindDouble(6, entity.getGnssLatitude());
        statement.bindDouble(7, entity.getGnssLongitude());
        if (entity.getGnssAltitude() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getGnssAltitude());
        }
        statement.bindDouble(9, entity.getGnssAccuracy());
        statement.bindLong(10, entity.getNetworkTimestampUtc());
        statement.bindLong(11, entity.getDeviceTimestampLocal());
        if (entity.getAmbientLux() == null) {
          statement.bindNull(12);
        } else {
          statement.bindDouble(12, entity.getAmbientLux());
        }
        statement.bindString(13, entity.getDeviceImeiHash());
        statement.bindString(14, entity.getDeviceModel());
        statement.bindString(15, entity.getReagentType());
        statement.bindString(16, entity.getRawImageSha256());
        statement.bindString(17, entity.getRawImagePath());
        statement.bindDouble(18, entity.getCielabL());
        statement.bindDouble(19, entity.getCielabA());
        statement.bindDouble(20, entity.getCielabB());
        statement.bindDouble(21, entity.getDeltaEReference());
        statement.bindString(22, entity.getPresumptiveResult());
        statement.bindDouble(23, entity.getConfidenceScore());
        if (entity.getAdulterantFlags() == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.getAdulterantFlags());
        }
        statement.bindString(25, entity.getKineticHistoryJson());
        statement.bindString(26, entity.getDeltaEHistoryJson());
        statement.bindString(27, entity.getEcdsaSignature());
        statement.bindString(28, entity.getPublicKeyHex());
        statement.bindLong(29, entity.getCreatedAtUtc());
        final int _tmp = entity.isPdfExported() ? 1 : 0;
        statement.bindLong(30, _tmp);
        if (entity.getPdfExportPath() == null) {
          statement.bindNull(31);
        } else {
          statement.bindString(31, entity.getPdfExportPath());
        }
      }
    };
    this.__deletionAdapterOfSeizureEntity = new EntityDeletionOrUpdateAdapter<SeizureEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `seizure_records` WHERE `seizureId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SeizureEntity entity) {
        statement.bindString(1, entity.getSeizureId());
      }
    };
    this.__updateAdapterOfSeizureEntity = new EntityDeletionOrUpdateAdapter<SeizureEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `seizure_records` SET `seizureId` = ?,`officerBadgeId` = ?,`officerFullName` = ?,`stationCode` = ?,`caseDiaryRef` = ?,`gnssLatitude` = ?,`gnssLongitude` = ?,`gnssAltitude` = ?,`gnssAccuracy` = ?,`networkTimestampUtc` = ?,`deviceTimestampLocal` = ?,`ambientLux` = ?,`deviceImeiHash` = ?,`deviceModel` = ?,`reagentType` = ?,`rawImageSha256` = ?,`rawImagePath` = ?,`cielabL` = ?,`cielabA` = ?,`cielabB` = ?,`deltaEReference` = ?,`presumptiveResult` = ?,`confidenceScore` = ?,`adulterantFlags` = ?,`kineticHistoryJson` = ?,`deltaEHistoryJson` = ?,`ecdsaSignature` = ?,`publicKeyHex` = ?,`createdAtUtc` = ?,`isPdfExported` = ?,`pdfExportPath` = ? WHERE `seizureId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SeizureEntity entity) {
        statement.bindString(1, entity.getSeizureId());
        statement.bindString(2, entity.getOfficerBadgeId());
        statement.bindString(3, entity.getOfficerFullName());
        statement.bindString(4, entity.getStationCode());
        statement.bindString(5, entity.getCaseDiaryRef());
        statement.bindDouble(6, entity.getGnssLatitude());
        statement.bindDouble(7, entity.getGnssLongitude());
        if (entity.getGnssAltitude() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getGnssAltitude());
        }
        statement.bindDouble(9, entity.getGnssAccuracy());
        statement.bindLong(10, entity.getNetworkTimestampUtc());
        statement.bindLong(11, entity.getDeviceTimestampLocal());
        if (entity.getAmbientLux() == null) {
          statement.bindNull(12);
        } else {
          statement.bindDouble(12, entity.getAmbientLux());
        }
        statement.bindString(13, entity.getDeviceImeiHash());
        statement.bindString(14, entity.getDeviceModel());
        statement.bindString(15, entity.getReagentType());
        statement.bindString(16, entity.getRawImageSha256());
        statement.bindString(17, entity.getRawImagePath());
        statement.bindDouble(18, entity.getCielabL());
        statement.bindDouble(19, entity.getCielabA());
        statement.bindDouble(20, entity.getCielabB());
        statement.bindDouble(21, entity.getDeltaEReference());
        statement.bindString(22, entity.getPresumptiveResult());
        statement.bindDouble(23, entity.getConfidenceScore());
        if (entity.getAdulterantFlags() == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.getAdulterantFlags());
        }
        statement.bindString(25, entity.getKineticHistoryJson());
        statement.bindString(26, entity.getDeltaEHistoryJson());
        statement.bindString(27, entity.getEcdsaSignature());
        statement.bindString(28, entity.getPublicKeyHex());
        statement.bindLong(29, entity.getCreatedAtUtc());
        final int _tmp = entity.isPdfExported() ? 1 : 0;
        statement.bindLong(30, _tmp);
        if (entity.getPdfExportPath() == null) {
          statement.bindNull(31);
        } else {
          statement.bindString(31, entity.getPdfExportPath());
        }
        statement.bindString(32, entity.getSeizureId());
      }
    };
    this.__preparedStmtOfMarkPdfExported = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE seizure_records SET isPdfExported = 1, pdfExportPath = ? WHERE seizureId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllSeizures = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM seizure_records";
        return _query;
      }
    };
  }

  @Override
  public Object insertSeizure(final SeizureEntity seizure,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSeizureEntity.insert(seizure);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<SeizureEntity> seizures,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSeizureEntity.insert(seizures);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSeizure(final SeizureEntity seizure,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSeizureEntity.handle(seizure);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSeizure(final SeizureEntity seizure,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSeizureEntity.handle(seizure);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object markPdfExported(final String seizureId, final String pdfPath,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkPdfExported.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, pdfPath);
        _argIndex = 2;
        _stmt.bindString(_argIndex, seizureId);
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
          __preparedStmtOfMarkPdfExported.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllSeizures(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllSeizures.acquire();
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
          __preparedStmtOfDeleteAllSeizures.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SeizureEntity>> getAllSeizuresFlow() {
    final String _sql = "SELECT * FROM seizure_records ORDER BY createdAtUtc DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"seizure_records"}, new Callable<List<SeizureEntity>>() {
      @Override
      @NonNull
      public List<SeizureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeizureId = CursorUtil.getColumnIndexOrThrow(_cursor, "seizureId");
          final int _cursorIndexOfOfficerBadgeId = CursorUtil.getColumnIndexOrThrow(_cursor, "officerBadgeId");
          final int _cursorIndexOfOfficerFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "officerFullName");
          final int _cursorIndexOfStationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "stationCode");
          final int _cursorIndexOfCaseDiaryRef = CursorUtil.getColumnIndexOrThrow(_cursor, "caseDiaryRef");
          final int _cursorIndexOfGnssLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLatitude");
          final int _cursorIndexOfGnssLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLongitude");
          final int _cursorIndexOfGnssAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAltitude");
          final int _cursorIndexOfGnssAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAccuracy");
          final int _cursorIndexOfNetworkTimestampUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "networkTimestampUtc");
          final int _cursorIndexOfDeviceTimestampLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceTimestampLocal");
          final int _cursorIndexOfAmbientLux = CursorUtil.getColumnIndexOrThrow(_cursor, "ambientLux");
          final int _cursorIndexOfDeviceImeiHash = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceImeiHash");
          final int _cursorIndexOfDeviceModel = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceModel");
          final int _cursorIndexOfReagentType = CursorUtil.getColumnIndexOrThrow(_cursor, "reagentType");
          final int _cursorIndexOfRawImageSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImageSha256");
          final int _cursorIndexOfRawImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImagePath");
          final int _cursorIndexOfCielabL = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabL");
          final int _cursorIndexOfCielabA = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabA");
          final int _cursorIndexOfCielabB = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabB");
          final int _cursorIndexOfDeltaEReference = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEReference");
          final int _cursorIndexOfPresumptiveResult = CursorUtil.getColumnIndexOrThrow(_cursor, "presumptiveResult");
          final int _cursorIndexOfConfidenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "confidenceScore");
          final int _cursorIndexOfAdulterantFlags = CursorUtil.getColumnIndexOrThrow(_cursor, "adulterantFlags");
          final int _cursorIndexOfKineticHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "kineticHistoryJson");
          final int _cursorIndexOfDeltaEHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEHistoryJson");
          final int _cursorIndexOfEcdsaSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "ecdsaSignature");
          final int _cursorIndexOfPublicKeyHex = CursorUtil.getColumnIndexOrThrow(_cursor, "publicKeyHex");
          final int _cursorIndexOfCreatedAtUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtUtc");
          final int _cursorIndexOfIsPdfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "isPdfExported");
          final int _cursorIndexOfPdfExportPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdfExportPath");
          final List<SeizureEntity> _result = new ArrayList<SeizureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SeizureEntity _item;
            final String _tmpSeizureId;
            _tmpSeizureId = _cursor.getString(_cursorIndexOfSeizureId);
            final String _tmpOfficerBadgeId;
            _tmpOfficerBadgeId = _cursor.getString(_cursorIndexOfOfficerBadgeId);
            final String _tmpOfficerFullName;
            _tmpOfficerFullName = _cursor.getString(_cursorIndexOfOfficerFullName);
            final String _tmpStationCode;
            _tmpStationCode = _cursor.getString(_cursorIndexOfStationCode);
            final String _tmpCaseDiaryRef;
            _tmpCaseDiaryRef = _cursor.getString(_cursorIndexOfCaseDiaryRef);
            final double _tmpGnssLatitude;
            _tmpGnssLatitude = _cursor.getDouble(_cursorIndexOfGnssLatitude);
            final double _tmpGnssLongitude;
            _tmpGnssLongitude = _cursor.getDouble(_cursorIndexOfGnssLongitude);
            final Double _tmpGnssAltitude;
            if (_cursor.isNull(_cursorIndexOfGnssAltitude)) {
              _tmpGnssAltitude = null;
            } else {
              _tmpGnssAltitude = _cursor.getDouble(_cursorIndexOfGnssAltitude);
            }
            final float _tmpGnssAccuracy;
            _tmpGnssAccuracy = _cursor.getFloat(_cursorIndexOfGnssAccuracy);
            final long _tmpNetworkTimestampUtc;
            _tmpNetworkTimestampUtc = _cursor.getLong(_cursorIndexOfNetworkTimestampUtc);
            final long _tmpDeviceTimestampLocal;
            _tmpDeviceTimestampLocal = _cursor.getLong(_cursorIndexOfDeviceTimestampLocal);
            final Float _tmpAmbientLux;
            if (_cursor.isNull(_cursorIndexOfAmbientLux)) {
              _tmpAmbientLux = null;
            } else {
              _tmpAmbientLux = _cursor.getFloat(_cursorIndexOfAmbientLux);
            }
            final String _tmpDeviceImeiHash;
            _tmpDeviceImeiHash = _cursor.getString(_cursorIndexOfDeviceImeiHash);
            final String _tmpDeviceModel;
            _tmpDeviceModel = _cursor.getString(_cursorIndexOfDeviceModel);
            final String _tmpReagentType;
            _tmpReagentType = _cursor.getString(_cursorIndexOfReagentType);
            final String _tmpRawImageSha256;
            _tmpRawImageSha256 = _cursor.getString(_cursorIndexOfRawImageSha256);
            final String _tmpRawImagePath;
            _tmpRawImagePath = _cursor.getString(_cursorIndexOfRawImagePath);
            final float _tmpCielabL;
            _tmpCielabL = _cursor.getFloat(_cursorIndexOfCielabL);
            final float _tmpCielabA;
            _tmpCielabA = _cursor.getFloat(_cursorIndexOfCielabA);
            final float _tmpCielabB;
            _tmpCielabB = _cursor.getFloat(_cursorIndexOfCielabB);
            final float _tmpDeltaEReference;
            _tmpDeltaEReference = _cursor.getFloat(_cursorIndexOfDeltaEReference);
            final String _tmpPresumptiveResult;
            _tmpPresumptiveResult = _cursor.getString(_cursorIndexOfPresumptiveResult);
            final float _tmpConfidenceScore;
            _tmpConfidenceScore = _cursor.getFloat(_cursorIndexOfConfidenceScore);
            final String _tmpAdulterantFlags;
            if (_cursor.isNull(_cursorIndexOfAdulterantFlags)) {
              _tmpAdulterantFlags = null;
            } else {
              _tmpAdulterantFlags = _cursor.getString(_cursorIndexOfAdulterantFlags);
            }
            final String _tmpKineticHistoryJson;
            _tmpKineticHistoryJson = _cursor.getString(_cursorIndexOfKineticHistoryJson);
            final String _tmpDeltaEHistoryJson;
            _tmpDeltaEHistoryJson = _cursor.getString(_cursorIndexOfDeltaEHistoryJson);
            final String _tmpEcdsaSignature;
            _tmpEcdsaSignature = _cursor.getString(_cursorIndexOfEcdsaSignature);
            final String _tmpPublicKeyHex;
            _tmpPublicKeyHex = _cursor.getString(_cursorIndexOfPublicKeyHex);
            final long _tmpCreatedAtUtc;
            _tmpCreatedAtUtc = _cursor.getLong(_cursorIndexOfCreatedAtUtc);
            final boolean _tmpIsPdfExported;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPdfExported);
            _tmpIsPdfExported = _tmp != 0;
            final String _tmpPdfExportPath;
            if (_cursor.isNull(_cursorIndexOfPdfExportPath)) {
              _tmpPdfExportPath = null;
            } else {
              _tmpPdfExportPath = _cursor.getString(_cursorIndexOfPdfExportPath);
            }
            _item = new SeizureEntity(_tmpSeizureId,_tmpOfficerBadgeId,_tmpOfficerFullName,_tmpStationCode,_tmpCaseDiaryRef,_tmpGnssLatitude,_tmpGnssLongitude,_tmpGnssAltitude,_tmpGnssAccuracy,_tmpNetworkTimestampUtc,_tmpDeviceTimestampLocal,_tmpAmbientLux,_tmpDeviceImeiHash,_tmpDeviceModel,_tmpReagentType,_tmpRawImageSha256,_tmpRawImagePath,_tmpCielabL,_tmpCielabA,_tmpCielabB,_tmpDeltaEReference,_tmpPresumptiveResult,_tmpConfidenceScore,_tmpAdulterantFlags,_tmpKineticHistoryJson,_tmpDeltaEHistoryJson,_tmpEcdsaSignature,_tmpPublicKeyHex,_tmpCreatedAtUtc,_tmpIsPdfExported,_tmpPdfExportPath);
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
  public Object getAllSeizures(final Continuation<? super List<SeizureEntity>> $completion) {
    final String _sql = "SELECT * FROM seizure_records ORDER BY createdAtUtc DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SeizureEntity>>() {
      @Override
      @NonNull
      public List<SeizureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeizureId = CursorUtil.getColumnIndexOrThrow(_cursor, "seizureId");
          final int _cursorIndexOfOfficerBadgeId = CursorUtil.getColumnIndexOrThrow(_cursor, "officerBadgeId");
          final int _cursorIndexOfOfficerFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "officerFullName");
          final int _cursorIndexOfStationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "stationCode");
          final int _cursorIndexOfCaseDiaryRef = CursorUtil.getColumnIndexOrThrow(_cursor, "caseDiaryRef");
          final int _cursorIndexOfGnssLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLatitude");
          final int _cursorIndexOfGnssLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLongitude");
          final int _cursorIndexOfGnssAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAltitude");
          final int _cursorIndexOfGnssAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAccuracy");
          final int _cursorIndexOfNetworkTimestampUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "networkTimestampUtc");
          final int _cursorIndexOfDeviceTimestampLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceTimestampLocal");
          final int _cursorIndexOfAmbientLux = CursorUtil.getColumnIndexOrThrow(_cursor, "ambientLux");
          final int _cursorIndexOfDeviceImeiHash = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceImeiHash");
          final int _cursorIndexOfDeviceModel = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceModel");
          final int _cursorIndexOfReagentType = CursorUtil.getColumnIndexOrThrow(_cursor, "reagentType");
          final int _cursorIndexOfRawImageSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImageSha256");
          final int _cursorIndexOfRawImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImagePath");
          final int _cursorIndexOfCielabL = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabL");
          final int _cursorIndexOfCielabA = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabA");
          final int _cursorIndexOfCielabB = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabB");
          final int _cursorIndexOfDeltaEReference = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEReference");
          final int _cursorIndexOfPresumptiveResult = CursorUtil.getColumnIndexOrThrow(_cursor, "presumptiveResult");
          final int _cursorIndexOfConfidenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "confidenceScore");
          final int _cursorIndexOfAdulterantFlags = CursorUtil.getColumnIndexOrThrow(_cursor, "adulterantFlags");
          final int _cursorIndexOfKineticHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "kineticHistoryJson");
          final int _cursorIndexOfDeltaEHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEHistoryJson");
          final int _cursorIndexOfEcdsaSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "ecdsaSignature");
          final int _cursorIndexOfPublicKeyHex = CursorUtil.getColumnIndexOrThrow(_cursor, "publicKeyHex");
          final int _cursorIndexOfCreatedAtUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtUtc");
          final int _cursorIndexOfIsPdfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "isPdfExported");
          final int _cursorIndexOfPdfExportPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdfExportPath");
          final List<SeizureEntity> _result = new ArrayList<SeizureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SeizureEntity _item;
            final String _tmpSeizureId;
            _tmpSeizureId = _cursor.getString(_cursorIndexOfSeizureId);
            final String _tmpOfficerBadgeId;
            _tmpOfficerBadgeId = _cursor.getString(_cursorIndexOfOfficerBadgeId);
            final String _tmpOfficerFullName;
            _tmpOfficerFullName = _cursor.getString(_cursorIndexOfOfficerFullName);
            final String _tmpStationCode;
            _tmpStationCode = _cursor.getString(_cursorIndexOfStationCode);
            final String _tmpCaseDiaryRef;
            _tmpCaseDiaryRef = _cursor.getString(_cursorIndexOfCaseDiaryRef);
            final double _tmpGnssLatitude;
            _tmpGnssLatitude = _cursor.getDouble(_cursorIndexOfGnssLatitude);
            final double _tmpGnssLongitude;
            _tmpGnssLongitude = _cursor.getDouble(_cursorIndexOfGnssLongitude);
            final Double _tmpGnssAltitude;
            if (_cursor.isNull(_cursorIndexOfGnssAltitude)) {
              _tmpGnssAltitude = null;
            } else {
              _tmpGnssAltitude = _cursor.getDouble(_cursorIndexOfGnssAltitude);
            }
            final float _tmpGnssAccuracy;
            _tmpGnssAccuracy = _cursor.getFloat(_cursorIndexOfGnssAccuracy);
            final long _tmpNetworkTimestampUtc;
            _tmpNetworkTimestampUtc = _cursor.getLong(_cursorIndexOfNetworkTimestampUtc);
            final long _tmpDeviceTimestampLocal;
            _tmpDeviceTimestampLocal = _cursor.getLong(_cursorIndexOfDeviceTimestampLocal);
            final Float _tmpAmbientLux;
            if (_cursor.isNull(_cursorIndexOfAmbientLux)) {
              _tmpAmbientLux = null;
            } else {
              _tmpAmbientLux = _cursor.getFloat(_cursorIndexOfAmbientLux);
            }
            final String _tmpDeviceImeiHash;
            _tmpDeviceImeiHash = _cursor.getString(_cursorIndexOfDeviceImeiHash);
            final String _tmpDeviceModel;
            _tmpDeviceModel = _cursor.getString(_cursorIndexOfDeviceModel);
            final String _tmpReagentType;
            _tmpReagentType = _cursor.getString(_cursorIndexOfReagentType);
            final String _tmpRawImageSha256;
            _tmpRawImageSha256 = _cursor.getString(_cursorIndexOfRawImageSha256);
            final String _tmpRawImagePath;
            _tmpRawImagePath = _cursor.getString(_cursorIndexOfRawImagePath);
            final float _tmpCielabL;
            _tmpCielabL = _cursor.getFloat(_cursorIndexOfCielabL);
            final float _tmpCielabA;
            _tmpCielabA = _cursor.getFloat(_cursorIndexOfCielabA);
            final float _tmpCielabB;
            _tmpCielabB = _cursor.getFloat(_cursorIndexOfCielabB);
            final float _tmpDeltaEReference;
            _tmpDeltaEReference = _cursor.getFloat(_cursorIndexOfDeltaEReference);
            final String _tmpPresumptiveResult;
            _tmpPresumptiveResult = _cursor.getString(_cursorIndexOfPresumptiveResult);
            final float _tmpConfidenceScore;
            _tmpConfidenceScore = _cursor.getFloat(_cursorIndexOfConfidenceScore);
            final String _tmpAdulterantFlags;
            if (_cursor.isNull(_cursorIndexOfAdulterantFlags)) {
              _tmpAdulterantFlags = null;
            } else {
              _tmpAdulterantFlags = _cursor.getString(_cursorIndexOfAdulterantFlags);
            }
            final String _tmpKineticHistoryJson;
            _tmpKineticHistoryJson = _cursor.getString(_cursorIndexOfKineticHistoryJson);
            final String _tmpDeltaEHistoryJson;
            _tmpDeltaEHistoryJson = _cursor.getString(_cursorIndexOfDeltaEHistoryJson);
            final String _tmpEcdsaSignature;
            _tmpEcdsaSignature = _cursor.getString(_cursorIndexOfEcdsaSignature);
            final String _tmpPublicKeyHex;
            _tmpPublicKeyHex = _cursor.getString(_cursorIndexOfPublicKeyHex);
            final long _tmpCreatedAtUtc;
            _tmpCreatedAtUtc = _cursor.getLong(_cursorIndexOfCreatedAtUtc);
            final boolean _tmpIsPdfExported;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPdfExported);
            _tmpIsPdfExported = _tmp != 0;
            final String _tmpPdfExportPath;
            if (_cursor.isNull(_cursorIndexOfPdfExportPath)) {
              _tmpPdfExportPath = null;
            } else {
              _tmpPdfExportPath = _cursor.getString(_cursorIndexOfPdfExportPath);
            }
            _item = new SeizureEntity(_tmpSeizureId,_tmpOfficerBadgeId,_tmpOfficerFullName,_tmpStationCode,_tmpCaseDiaryRef,_tmpGnssLatitude,_tmpGnssLongitude,_tmpGnssAltitude,_tmpGnssAccuracy,_tmpNetworkTimestampUtc,_tmpDeviceTimestampLocal,_tmpAmbientLux,_tmpDeviceImeiHash,_tmpDeviceModel,_tmpReagentType,_tmpRawImageSha256,_tmpRawImagePath,_tmpCielabL,_tmpCielabA,_tmpCielabB,_tmpDeltaEReference,_tmpPresumptiveResult,_tmpConfidenceScore,_tmpAdulterantFlags,_tmpKineticHistoryJson,_tmpDeltaEHistoryJson,_tmpEcdsaSignature,_tmpPublicKeyHex,_tmpCreatedAtUtc,_tmpIsPdfExported,_tmpPdfExportPath);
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
  public Object getSeizureById(final String seizureId,
      final Continuation<? super SeizureEntity> $completion) {
    final String _sql = "SELECT * FROM seizure_records WHERE seizureId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, seizureId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SeizureEntity>() {
      @Override
      @Nullable
      public SeizureEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeizureId = CursorUtil.getColumnIndexOrThrow(_cursor, "seizureId");
          final int _cursorIndexOfOfficerBadgeId = CursorUtil.getColumnIndexOrThrow(_cursor, "officerBadgeId");
          final int _cursorIndexOfOfficerFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "officerFullName");
          final int _cursorIndexOfStationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "stationCode");
          final int _cursorIndexOfCaseDiaryRef = CursorUtil.getColumnIndexOrThrow(_cursor, "caseDiaryRef");
          final int _cursorIndexOfGnssLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLatitude");
          final int _cursorIndexOfGnssLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLongitude");
          final int _cursorIndexOfGnssAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAltitude");
          final int _cursorIndexOfGnssAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAccuracy");
          final int _cursorIndexOfNetworkTimestampUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "networkTimestampUtc");
          final int _cursorIndexOfDeviceTimestampLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceTimestampLocal");
          final int _cursorIndexOfAmbientLux = CursorUtil.getColumnIndexOrThrow(_cursor, "ambientLux");
          final int _cursorIndexOfDeviceImeiHash = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceImeiHash");
          final int _cursorIndexOfDeviceModel = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceModel");
          final int _cursorIndexOfReagentType = CursorUtil.getColumnIndexOrThrow(_cursor, "reagentType");
          final int _cursorIndexOfRawImageSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImageSha256");
          final int _cursorIndexOfRawImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImagePath");
          final int _cursorIndexOfCielabL = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabL");
          final int _cursorIndexOfCielabA = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabA");
          final int _cursorIndexOfCielabB = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabB");
          final int _cursorIndexOfDeltaEReference = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEReference");
          final int _cursorIndexOfPresumptiveResult = CursorUtil.getColumnIndexOrThrow(_cursor, "presumptiveResult");
          final int _cursorIndexOfConfidenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "confidenceScore");
          final int _cursorIndexOfAdulterantFlags = CursorUtil.getColumnIndexOrThrow(_cursor, "adulterantFlags");
          final int _cursorIndexOfKineticHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "kineticHistoryJson");
          final int _cursorIndexOfDeltaEHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEHistoryJson");
          final int _cursorIndexOfEcdsaSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "ecdsaSignature");
          final int _cursorIndexOfPublicKeyHex = CursorUtil.getColumnIndexOrThrow(_cursor, "publicKeyHex");
          final int _cursorIndexOfCreatedAtUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtUtc");
          final int _cursorIndexOfIsPdfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "isPdfExported");
          final int _cursorIndexOfPdfExportPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdfExportPath");
          final SeizureEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpSeizureId;
            _tmpSeizureId = _cursor.getString(_cursorIndexOfSeizureId);
            final String _tmpOfficerBadgeId;
            _tmpOfficerBadgeId = _cursor.getString(_cursorIndexOfOfficerBadgeId);
            final String _tmpOfficerFullName;
            _tmpOfficerFullName = _cursor.getString(_cursorIndexOfOfficerFullName);
            final String _tmpStationCode;
            _tmpStationCode = _cursor.getString(_cursorIndexOfStationCode);
            final String _tmpCaseDiaryRef;
            _tmpCaseDiaryRef = _cursor.getString(_cursorIndexOfCaseDiaryRef);
            final double _tmpGnssLatitude;
            _tmpGnssLatitude = _cursor.getDouble(_cursorIndexOfGnssLatitude);
            final double _tmpGnssLongitude;
            _tmpGnssLongitude = _cursor.getDouble(_cursorIndexOfGnssLongitude);
            final Double _tmpGnssAltitude;
            if (_cursor.isNull(_cursorIndexOfGnssAltitude)) {
              _tmpGnssAltitude = null;
            } else {
              _tmpGnssAltitude = _cursor.getDouble(_cursorIndexOfGnssAltitude);
            }
            final float _tmpGnssAccuracy;
            _tmpGnssAccuracy = _cursor.getFloat(_cursorIndexOfGnssAccuracy);
            final long _tmpNetworkTimestampUtc;
            _tmpNetworkTimestampUtc = _cursor.getLong(_cursorIndexOfNetworkTimestampUtc);
            final long _tmpDeviceTimestampLocal;
            _tmpDeviceTimestampLocal = _cursor.getLong(_cursorIndexOfDeviceTimestampLocal);
            final Float _tmpAmbientLux;
            if (_cursor.isNull(_cursorIndexOfAmbientLux)) {
              _tmpAmbientLux = null;
            } else {
              _tmpAmbientLux = _cursor.getFloat(_cursorIndexOfAmbientLux);
            }
            final String _tmpDeviceImeiHash;
            _tmpDeviceImeiHash = _cursor.getString(_cursorIndexOfDeviceImeiHash);
            final String _tmpDeviceModel;
            _tmpDeviceModel = _cursor.getString(_cursorIndexOfDeviceModel);
            final String _tmpReagentType;
            _tmpReagentType = _cursor.getString(_cursorIndexOfReagentType);
            final String _tmpRawImageSha256;
            _tmpRawImageSha256 = _cursor.getString(_cursorIndexOfRawImageSha256);
            final String _tmpRawImagePath;
            _tmpRawImagePath = _cursor.getString(_cursorIndexOfRawImagePath);
            final float _tmpCielabL;
            _tmpCielabL = _cursor.getFloat(_cursorIndexOfCielabL);
            final float _tmpCielabA;
            _tmpCielabA = _cursor.getFloat(_cursorIndexOfCielabA);
            final float _tmpCielabB;
            _tmpCielabB = _cursor.getFloat(_cursorIndexOfCielabB);
            final float _tmpDeltaEReference;
            _tmpDeltaEReference = _cursor.getFloat(_cursorIndexOfDeltaEReference);
            final String _tmpPresumptiveResult;
            _tmpPresumptiveResult = _cursor.getString(_cursorIndexOfPresumptiveResult);
            final float _tmpConfidenceScore;
            _tmpConfidenceScore = _cursor.getFloat(_cursorIndexOfConfidenceScore);
            final String _tmpAdulterantFlags;
            if (_cursor.isNull(_cursorIndexOfAdulterantFlags)) {
              _tmpAdulterantFlags = null;
            } else {
              _tmpAdulterantFlags = _cursor.getString(_cursorIndexOfAdulterantFlags);
            }
            final String _tmpKineticHistoryJson;
            _tmpKineticHistoryJson = _cursor.getString(_cursorIndexOfKineticHistoryJson);
            final String _tmpDeltaEHistoryJson;
            _tmpDeltaEHistoryJson = _cursor.getString(_cursorIndexOfDeltaEHistoryJson);
            final String _tmpEcdsaSignature;
            _tmpEcdsaSignature = _cursor.getString(_cursorIndexOfEcdsaSignature);
            final String _tmpPublicKeyHex;
            _tmpPublicKeyHex = _cursor.getString(_cursorIndexOfPublicKeyHex);
            final long _tmpCreatedAtUtc;
            _tmpCreatedAtUtc = _cursor.getLong(_cursorIndexOfCreatedAtUtc);
            final boolean _tmpIsPdfExported;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPdfExported);
            _tmpIsPdfExported = _tmp != 0;
            final String _tmpPdfExportPath;
            if (_cursor.isNull(_cursorIndexOfPdfExportPath)) {
              _tmpPdfExportPath = null;
            } else {
              _tmpPdfExportPath = _cursor.getString(_cursorIndexOfPdfExportPath);
            }
            _result = new SeizureEntity(_tmpSeizureId,_tmpOfficerBadgeId,_tmpOfficerFullName,_tmpStationCode,_tmpCaseDiaryRef,_tmpGnssLatitude,_tmpGnssLongitude,_tmpGnssAltitude,_tmpGnssAccuracy,_tmpNetworkTimestampUtc,_tmpDeviceTimestampLocal,_tmpAmbientLux,_tmpDeviceImeiHash,_tmpDeviceModel,_tmpReagentType,_tmpRawImageSha256,_tmpRawImagePath,_tmpCielabL,_tmpCielabA,_tmpCielabB,_tmpDeltaEReference,_tmpPresumptiveResult,_tmpConfidenceScore,_tmpAdulterantFlags,_tmpKineticHistoryJson,_tmpDeltaEHistoryJson,_tmpEcdsaSignature,_tmpPublicKeyHex,_tmpCreatedAtUtc,_tmpIsPdfExported,_tmpPdfExportPath);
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
  public Flow<List<SeizureEntity>> getSeizuresByOfficer(final String badgeId) {
    final String _sql = "SELECT * FROM seizure_records WHERE officerBadgeId = ? ORDER BY createdAtUtc DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, badgeId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"seizure_records"}, new Callable<List<SeizureEntity>>() {
      @Override
      @NonNull
      public List<SeizureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeizureId = CursorUtil.getColumnIndexOrThrow(_cursor, "seizureId");
          final int _cursorIndexOfOfficerBadgeId = CursorUtil.getColumnIndexOrThrow(_cursor, "officerBadgeId");
          final int _cursorIndexOfOfficerFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "officerFullName");
          final int _cursorIndexOfStationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "stationCode");
          final int _cursorIndexOfCaseDiaryRef = CursorUtil.getColumnIndexOrThrow(_cursor, "caseDiaryRef");
          final int _cursorIndexOfGnssLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLatitude");
          final int _cursorIndexOfGnssLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLongitude");
          final int _cursorIndexOfGnssAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAltitude");
          final int _cursorIndexOfGnssAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAccuracy");
          final int _cursorIndexOfNetworkTimestampUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "networkTimestampUtc");
          final int _cursorIndexOfDeviceTimestampLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceTimestampLocal");
          final int _cursorIndexOfAmbientLux = CursorUtil.getColumnIndexOrThrow(_cursor, "ambientLux");
          final int _cursorIndexOfDeviceImeiHash = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceImeiHash");
          final int _cursorIndexOfDeviceModel = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceModel");
          final int _cursorIndexOfReagentType = CursorUtil.getColumnIndexOrThrow(_cursor, "reagentType");
          final int _cursorIndexOfRawImageSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImageSha256");
          final int _cursorIndexOfRawImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImagePath");
          final int _cursorIndexOfCielabL = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabL");
          final int _cursorIndexOfCielabA = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabA");
          final int _cursorIndexOfCielabB = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabB");
          final int _cursorIndexOfDeltaEReference = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEReference");
          final int _cursorIndexOfPresumptiveResult = CursorUtil.getColumnIndexOrThrow(_cursor, "presumptiveResult");
          final int _cursorIndexOfConfidenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "confidenceScore");
          final int _cursorIndexOfAdulterantFlags = CursorUtil.getColumnIndexOrThrow(_cursor, "adulterantFlags");
          final int _cursorIndexOfKineticHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "kineticHistoryJson");
          final int _cursorIndexOfDeltaEHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEHistoryJson");
          final int _cursorIndexOfEcdsaSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "ecdsaSignature");
          final int _cursorIndexOfPublicKeyHex = CursorUtil.getColumnIndexOrThrow(_cursor, "publicKeyHex");
          final int _cursorIndexOfCreatedAtUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtUtc");
          final int _cursorIndexOfIsPdfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "isPdfExported");
          final int _cursorIndexOfPdfExportPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdfExportPath");
          final List<SeizureEntity> _result = new ArrayList<SeizureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SeizureEntity _item;
            final String _tmpSeizureId;
            _tmpSeizureId = _cursor.getString(_cursorIndexOfSeizureId);
            final String _tmpOfficerBadgeId;
            _tmpOfficerBadgeId = _cursor.getString(_cursorIndexOfOfficerBadgeId);
            final String _tmpOfficerFullName;
            _tmpOfficerFullName = _cursor.getString(_cursorIndexOfOfficerFullName);
            final String _tmpStationCode;
            _tmpStationCode = _cursor.getString(_cursorIndexOfStationCode);
            final String _tmpCaseDiaryRef;
            _tmpCaseDiaryRef = _cursor.getString(_cursorIndexOfCaseDiaryRef);
            final double _tmpGnssLatitude;
            _tmpGnssLatitude = _cursor.getDouble(_cursorIndexOfGnssLatitude);
            final double _tmpGnssLongitude;
            _tmpGnssLongitude = _cursor.getDouble(_cursorIndexOfGnssLongitude);
            final Double _tmpGnssAltitude;
            if (_cursor.isNull(_cursorIndexOfGnssAltitude)) {
              _tmpGnssAltitude = null;
            } else {
              _tmpGnssAltitude = _cursor.getDouble(_cursorIndexOfGnssAltitude);
            }
            final float _tmpGnssAccuracy;
            _tmpGnssAccuracy = _cursor.getFloat(_cursorIndexOfGnssAccuracy);
            final long _tmpNetworkTimestampUtc;
            _tmpNetworkTimestampUtc = _cursor.getLong(_cursorIndexOfNetworkTimestampUtc);
            final long _tmpDeviceTimestampLocal;
            _tmpDeviceTimestampLocal = _cursor.getLong(_cursorIndexOfDeviceTimestampLocal);
            final Float _tmpAmbientLux;
            if (_cursor.isNull(_cursorIndexOfAmbientLux)) {
              _tmpAmbientLux = null;
            } else {
              _tmpAmbientLux = _cursor.getFloat(_cursorIndexOfAmbientLux);
            }
            final String _tmpDeviceImeiHash;
            _tmpDeviceImeiHash = _cursor.getString(_cursorIndexOfDeviceImeiHash);
            final String _tmpDeviceModel;
            _tmpDeviceModel = _cursor.getString(_cursorIndexOfDeviceModel);
            final String _tmpReagentType;
            _tmpReagentType = _cursor.getString(_cursorIndexOfReagentType);
            final String _tmpRawImageSha256;
            _tmpRawImageSha256 = _cursor.getString(_cursorIndexOfRawImageSha256);
            final String _tmpRawImagePath;
            _tmpRawImagePath = _cursor.getString(_cursorIndexOfRawImagePath);
            final float _tmpCielabL;
            _tmpCielabL = _cursor.getFloat(_cursorIndexOfCielabL);
            final float _tmpCielabA;
            _tmpCielabA = _cursor.getFloat(_cursorIndexOfCielabA);
            final float _tmpCielabB;
            _tmpCielabB = _cursor.getFloat(_cursorIndexOfCielabB);
            final float _tmpDeltaEReference;
            _tmpDeltaEReference = _cursor.getFloat(_cursorIndexOfDeltaEReference);
            final String _tmpPresumptiveResult;
            _tmpPresumptiveResult = _cursor.getString(_cursorIndexOfPresumptiveResult);
            final float _tmpConfidenceScore;
            _tmpConfidenceScore = _cursor.getFloat(_cursorIndexOfConfidenceScore);
            final String _tmpAdulterantFlags;
            if (_cursor.isNull(_cursorIndexOfAdulterantFlags)) {
              _tmpAdulterantFlags = null;
            } else {
              _tmpAdulterantFlags = _cursor.getString(_cursorIndexOfAdulterantFlags);
            }
            final String _tmpKineticHistoryJson;
            _tmpKineticHistoryJson = _cursor.getString(_cursorIndexOfKineticHistoryJson);
            final String _tmpDeltaEHistoryJson;
            _tmpDeltaEHistoryJson = _cursor.getString(_cursorIndexOfDeltaEHistoryJson);
            final String _tmpEcdsaSignature;
            _tmpEcdsaSignature = _cursor.getString(_cursorIndexOfEcdsaSignature);
            final String _tmpPublicKeyHex;
            _tmpPublicKeyHex = _cursor.getString(_cursorIndexOfPublicKeyHex);
            final long _tmpCreatedAtUtc;
            _tmpCreatedAtUtc = _cursor.getLong(_cursorIndexOfCreatedAtUtc);
            final boolean _tmpIsPdfExported;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPdfExported);
            _tmpIsPdfExported = _tmp != 0;
            final String _tmpPdfExportPath;
            if (_cursor.isNull(_cursorIndexOfPdfExportPath)) {
              _tmpPdfExportPath = null;
            } else {
              _tmpPdfExportPath = _cursor.getString(_cursorIndexOfPdfExportPath);
            }
            _item = new SeizureEntity(_tmpSeizureId,_tmpOfficerBadgeId,_tmpOfficerFullName,_tmpStationCode,_tmpCaseDiaryRef,_tmpGnssLatitude,_tmpGnssLongitude,_tmpGnssAltitude,_tmpGnssAccuracy,_tmpNetworkTimestampUtc,_tmpDeviceTimestampLocal,_tmpAmbientLux,_tmpDeviceImeiHash,_tmpDeviceModel,_tmpReagentType,_tmpRawImageSha256,_tmpRawImagePath,_tmpCielabL,_tmpCielabA,_tmpCielabB,_tmpDeltaEReference,_tmpPresumptiveResult,_tmpConfidenceScore,_tmpAdulterantFlags,_tmpKineticHistoryJson,_tmpDeltaEHistoryJson,_tmpEcdsaSignature,_tmpPublicKeyHex,_tmpCreatedAtUtc,_tmpIsPdfExported,_tmpPdfExportPath);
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
  public Object getSeizuresByCase(final String caseRef,
      final Continuation<? super List<SeizureEntity>> $completion) {
    final String _sql = "SELECT * FROM seizure_records WHERE caseDiaryRef = ? ORDER BY createdAtUtc DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, caseRef);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SeizureEntity>>() {
      @Override
      @NonNull
      public List<SeizureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeizureId = CursorUtil.getColumnIndexOrThrow(_cursor, "seizureId");
          final int _cursorIndexOfOfficerBadgeId = CursorUtil.getColumnIndexOrThrow(_cursor, "officerBadgeId");
          final int _cursorIndexOfOfficerFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "officerFullName");
          final int _cursorIndexOfStationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "stationCode");
          final int _cursorIndexOfCaseDiaryRef = CursorUtil.getColumnIndexOrThrow(_cursor, "caseDiaryRef");
          final int _cursorIndexOfGnssLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLatitude");
          final int _cursorIndexOfGnssLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLongitude");
          final int _cursorIndexOfGnssAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAltitude");
          final int _cursorIndexOfGnssAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAccuracy");
          final int _cursorIndexOfNetworkTimestampUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "networkTimestampUtc");
          final int _cursorIndexOfDeviceTimestampLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceTimestampLocal");
          final int _cursorIndexOfAmbientLux = CursorUtil.getColumnIndexOrThrow(_cursor, "ambientLux");
          final int _cursorIndexOfDeviceImeiHash = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceImeiHash");
          final int _cursorIndexOfDeviceModel = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceModel");
          final int _cursorIndexOfReagentType = CursorUtil.getColumnIndexOrThrow(_cursor, "reagentType");
          final int _cursorIndexOfRawImageSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImageSha256");
          final int _cursorIndexOfRawImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImagePath");
          final int _cursorIndexOfCielabL = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabL");
          final int _cursorIndexOfCielabA = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabA");
          final int _cursorIndexOfCielabB = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabB");
          final int _cursorIndexOfDeltaEReference = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEReference");
          final int _cursorIndexOfPresumptiveResult = CursorUtil.getColumnIndexOrThrow(_cursor, "presumptiveResult");
          final int _cursorIndexOfConfidenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "confidenceScore");
          final int _cursorIndexOfAdulterantFlags = CursorUtil.getColumnIndexOrThrow(_cursor, "adulterantFlags");
          final int _cursorIndexOfKineticHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "kineticHistoryJson");
          final int _cursorIndexOfDeltaEHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEHistoryJson");
          final int _cursorIndexOfEcdsaSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "ecdsaSignature");
          final int _cursorIndexOfPublicKeyHex = CursorUtil.getColumnIndexOrThrow(_cursor, "publicKeyHex");
          final int _cursorIndexOfCreatedAtUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtUtc");
          final int _cursorIndexOfIsPdfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "isPdfExported");
          final int _cursorIndexOfPdfExportPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdfExportPath");
          final List<SeizureEntity> _result = new ArrayList<SeizureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SeizureEntity _item;
            final String _tmpSeizureId;
            _tmpSeizureId = _cursor.getString(_cursorIndexOfSeizureId);
            final String _tmpOfficerBadgeId;
            _tmpOfficerBadgeId = _cursor.getString(_cursorIndexOfOfficerBadgeId);
            final String _tmpOfficerFullName;
            _tmpOfficerFullName = _cursor.getString(_cursorIndexOfOfficerFullName);
            final String _tmpStationCode;
            _tmpStationCode = _cursor.getString(_cursorIndexOfStationCode);
            final String _tmpCaseDiaryRef;
            _tmpCaseDiaryRef = _cursor.getString(_cursorIndexOfCaseDiaryRef);
            final double _tmpGnssLatitude;
            _tmpGnssLatitude = _cursor.getDouble(_cursorIndexOfGnssLatitude);
            final double _tmpGnssLongitude;
            _tmpGnssLongitude = _cursor.getDouble(_cursorIndexOfGnssLongitude);
            final Double _tmpGnssAltitude;
            if (_cursor.isNull(_cursorIndexOfGnssAltitude)) {
              _tmpGnssAltitude = null;
            } else {
              _tmpGnssAltitude = _cursor.getDouble(_cursorIndexOfGnssAltitude);
            }
            final float _tmpGnssAccuracy;
            _tmpGnssAccuracy = _cursor.getFloat(_cursorIndexOfGnssAccuracy);
            final long _tmpNetworkTimestampUtc;
            _tmpNetworkTimestampUtc = _cursor.getLong(_cursorIndexOfNetworkTimestampUtc);
            final long _tmpDeviceTimestampLocal;
            _tmpDeviceTimestampLocal = _cursor.getLong(_cursorIndexOfDeviceTimestampLocal);
            final Float _tmpAmbientLux;
            if (_cursor.isNull(_cursorIndexOfAmbientLux)) {
              _tmpAmbientLux = null;
            } else {
              _tmpAmbientLux = _cursor.getFloat(_cursorIndexOfAmbientLux);
            }
            final String _tmpDeviceImeiHash;
            _tmpDeviceImeiHash = _cursor.getString(_cursorIndexOfDeviceImeiHash);
            final String _tmpDeviceModel;
            _tmpDeviceModel = _cursor.getString(_cursorIndexOfDeviceModel);
            final String _tmpReagentType;
            _tmpReagentType = _cursor.getString(_cursorIndexOfReagentType);
            final String _tmpRawImageSha256;
            _tmpRawImageSha256 = _cursor.getString(_cursorIndexOfRawImageSha256);
            final String _tmpRawImagePath;
            _tmpRawImagePath = _cursor.getString(_cursorIndexOfRawImagePath);
            final float _tmpCielabL;
            _tmpCielabL = _cursor.getFloat(_cursorIndexOfCielabL);
            final float _tmpCielabA;
            _tmpCielabA = _cursor.getFloat(_cursorIndexOfCielabA);
            final float _tmpCielabB;
            _tmpCielabB = _cursor.getFloat(_cursorIndexOfCielabB);
            final float _tmpDeltaEReference;
            _tmpDeltaEReference = _cursor.getFloat(_cursorIndexOfDeltaEReference);
            final String _tmpPresumptiveResult;
            _tmpPresumptiveResult = _cursor.getString(_cursorIndexOfPresumptiveResult);
            final float _tmpConfidenceScore;
            _tmpConfidenceScore = _cursor.getFloat(_cursorIndexOfConfidenceScore);
            final String _tmpAdulterantFlags;
            if (_cursor.isNull(_cursorIndexOfAdulterantFlags)) {
              _tmpAdulterantFlags = null;
            } else {
              _tmpAdulterantFlags = _cursor.getString(_cursorIndexOfAdulterantFlags);
            }
            final String _tmpKineticHistoryJson;
            _tmpKineticHistoryJson = _cursor.getString(_cursorIndexOfKineticHistoryJson);
            final String _tmpDeltaEHistoryJson;
            _tmpDeltaEHistoryJson = _cursor.getString(_cursorIndexOfDeltaEHistoryJson);
            final String _tmpEcdsaSignature;
            _tmpEcdsaSignature = _cursor.getString(_cursorIndexOfEcdsaSignature);
            final String _tmpPublicKeyHex;
            _tmpPublicKeyHex = _cursor.getString(_cursorIndexOfPublicKeyHex);
            final long _tmpCreatedAtUtc;
            _tmpCreatedAtUtc = _cursor.getLong(_cursorIndexOfCreatedAtUtc);
            final boolean _tmpIsPdfExported;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPdfExported);
            _tmpIsPdfExported = _tmp != 0;
            final String _tmpPdfExportPath;
            if (_cursor.isNull(_cursorIndexOfPdfExportPath)) {
              _tmpPdfExportPath = null;
            } else {
              _tmpPdfExportPath = _cursor.getString(_cursorIndexOfPdfExportPath);
            }
            _item = new SeizureEntity(_tmpSeizureId,_tmpOfficerBadgeId,_tmpOfficerFullName,_tmpStationCode,_tmpCaseDiaryRef,_tmpGnssLatitude,_tmpGnssLongitude,_tmpGnssAltitude,_tmpGnssAccuracy,_tmpNetworkTimestampUtc,_tmpDeviceTimestampLocal,_tmpAmbientLux,_tmpDeviceImeiHash,_tmpDeviceModel,_tmpReagentType,_tmpRawImageSha256,_tmpRawImagePath,_tmpCielabL,_tmpCielabA,_tmpCielabB,_tmpDeltaEReference,_tmpPresumptiveResult,_tmpConfidenceScore,_tmpAdulterantFlags,_tmpKineticHistoryJson,_tmpDeltaEHistoryJson,_tmpEcdsaSignature,_tmpPublicKeyHex,_tmpCreatedAtUtc,_tmpIsPdfExported,_tmpPdfExportPath);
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
  public Flow<List<SeizureEntity>> searchSeizures(final String query) {
    final String _sql = "\n"
            + "        SELECT * FROM seizure_records \n"
            + "        WHERE presumptiveResult LIKE '%' || ? || '%'\n"
            + "           OR officerFullName LIKE '%' || ? || '%'\n"
            + "           OR caseDiaryRef LIKE '%' || ? || '%'\n"
            + "           OR reagentType LIKE '%' || ? || '%'\n"
            + "        ORDER BY createdAtUtc DESC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 4);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    _argIndex = 3;
    _statement.bindString(_argIndex, query);
    _argIndex = 4;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"seizure_records"}, new Callable<List<SeizureEntity>>() {
      @Override
      @NonNull
      public List<SeizureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeizureId = CursorUtil.getColumnIndexOrThrow(_cursor, "seizureId");
          final int _cursorIndexOfOfficerBadgeId = CursorUtil.getColumnIndexOrThrow(_cursor, "officerBadgeId");
          final int _cursorIndexOfOfficerFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "officerFullName");
          final int _cursorIndexOfStationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "stationCode");
          final int _cursorIndexOfCaseDiaryRef = CursorUtil.getColumnIndexOrThrow(_cursor, "caseDiaryRef");
          final int _cursorIndexOfGnssLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLatitude");
          final int _cursorIndexOfGnssLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLongitude");
          final int _cursorIndexOfGnssAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAltitude");
          final int _cursorIndexOfGnssAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAccuracy");
          final int _cursorIndexOfNetworkTimestampUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "networkTimestampUtc");
          final int _cursorIndexOfDeviceTimestampLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceTimestampLocal");
          final int _cursorIndexOfAmbientLux = CursorUtil.getColumnIndexOrThrow(_cursor, "ambientLux");
          final int _cursorIndexOfDeviceImeiHash = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceImeiHash");
          final int _cursorIndexOfDeviceModel = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceModel");
          final int _cursorIndexOfReagentType = CursorUtil.getColumnIndexOrThrow(_cursor, "reagentType");
          final int _cursorIndexOfRawImageSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImageSha256");
          final int _cursorIndexOfRawImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImagePath");
          final int _cursorIndexOfCielabL = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabL");
          final int _cursorIndexOfCielabA = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabA");
          final int _cursorIndexOfCielabB = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabB");
          final int _cursorIndexOfDeltaEReference = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEReference");
          final int _cursorIndexOfPresumptiveResult = CursorUtil.getColumnIndexOrThrow(_cursor, "presumptiveResult");
          final int _cursorIndexOfConfidenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "confidenceScore");
          final int _cursorIndexOfAdulterantFlags = CursorUtil.getColumnIndexOrThrow(_cursor, "adulterantFlags");
          final int _cursorIndexOfKineticHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "kineticHistoryJson");
          final int _cursorIndexOfDeltaEHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEHistoryJson");
          final int _cursorIndexOfEcdsaSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "ecdsaSignature");
          final int _cursorIndexOfPublicKeyHex = CursorUtil.getColumnIndexOrThrow(_cursor, "publicKeyHex");
          final int _cursorIndexOfCreatedAtUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtUtc");
          final int _cursorIndexOfIsPdfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "isPdfExported");
          final int _cursorIndexOfPdfExportPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdfExportPath");
          final List<SeizureEntity> _result = new ArrayList<SeizureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SeizureEntity _item;
            final String _tmpSeizureId;
            _tmpSeizureId = _cursor.getString(_cursorIndexOfSeizureId);
            final String _tmpOfficerBadgeId;
            _tmpOfficerBadgeId = _cursor.getString(_cursorIndexOfOfficerBadgeId);
            final String _tmpOfficerFullName;
            _tmpOfficerFullName = _cursor.getString(_cursorIndexOfOfficerFullName);
            final String _tmpStationCode;
            _tmpStationCode = _cursor.getString(_cursorIndexOfStationCode);
            final String _tmpCaseDiaryRef;
            _tmpCaseDiaryRef = _cursor.getString(_cursorIndexOfCaseDiaryRef);
            final double _tmpGnssLatitude;
            _tmpGnssLatitude = _cursor.getDouble(_cursorIndexOfGnssLatitude);
            final double _tmpGnssLongitude;
            _tmpGnssLongitude = _cursor.getDouble(_cursorIndexOfGnssLongitude);
            final Double _tmpGnssAltitude;
            if (_cursor.isNull(_cursorIndexOfGnssAltitude)) {
              _tmpGnssAltitude = null;
            } else {
              _tmpGnssAltitude = _cursor.getDouble(_cursorIndexOfGnssAltitude);
            }
            final float _tmpGnssAccuracy;
            _tmpGnssAccuracy = _cursor.getFloat(_cursorIndexOfGnssAccuracy);
            final long _tmpNetworkTimestampUtc;
            _tmpNetworkTimestampUtc = _cursor.getLong(_cursorIndexOfNetworkTimestampUtc);
            final long _tmpDeviceTimestampLocal;
            _tmpDeviceTimestampLocal = _cursor.getLong(_cursorIndexOfDeviceTimestampLocal);
            final Float _tmpAmbientLux;
            if (_cursor.isNull(_cursorIndexOfAmbientLux)) {
              _tmpAmbientLux = null;
            } else {
              _tmpAmbientLux = _cursor.getFloat(_cursorIndexOfAmbientLux);
            }
            final String _tmpDeviceImeiHash;
            _tmpDeviceImeiHash = _cursor.getString(_cursorIndexOfDeviceImeiHash);
            final String _tmpDeviceModel;
            _tmpDeviceModel = _cursor.getString(_cursorIndexOfDeviceModel);
            final String _tmpReagentType;
            _tmpReagentType = _cursor.getString(_cursorIndexOfReagentType);
            final String _tmpRawImageSha256;
            _tmpRawImageSha256 = _cursor.getString(_cursorIndexOfRawImageSha256);
            final String _tmpRawImagePath;
            _tmpRawImagePath = _cursor.getString(_cursorIndexOfRawImagePath);
            final float _tmpCielabL;
            _tmpCielabL = _cursor.getFloat(_cursorIndexOfCielabL);
            final float _tmpCielabA;
            _tmpCielabA = _cursor.getFloat(_cursorIndexOfCielabA);
            final float _tmpCielabB;
            _tmpCielabB = _cursor.getFloat(_cursorIndexOfCielabB);
            final float _tmpDeltaEReference;
            _tmpDeltaEReference = _cursor.getFloat(_cursorIndexOfDeltaEReference);
            final String _tmpPresumptiveResult;
            _tmpPresumptiveResult = _cursor.getString(_cursorIndexOfPresumptiveResult);
            final float _tmpConfidenceScore;
            _tmpConfidenceScore = _cursor.getFloat(_cursorIndexOfConfidenceScore);
            final String _tmpAdulterantFlags;
            if (_cursor.isNull(_cursorIndexOfAdulterantFlags)) {
              _tmpAdulterantFlags = null;
            } else {
              _tmpAdulterantFlags = _cursor.getString(_cursorIndexOfAdulterantFlags);
            }
            final String _tmpKineticHistoryJson;
            _tmpKineticHistoryJson = _cursor.getString(_cursorIndexOfKineticHistoryJson);
            final String _tmpDeltaEHistoryJson;
            _tmpDeltaEHistoryJson = _cursor.getString(_cursorIndexOfDeltaEHistoryJson);
            final String _tmpEcdsaSignature;
            _tmpEcdsaSignature = _cursor.getString(_cursorIndexOfEcdsaSignature);
            final String _tmpPublicKeyHex;
            _tmpPublicKeyHex = _cursor.getString(_cursorIndexOfPublicKeyHex);
            final long _tmpCreatedAtUtc;
            _tmpCreatedAtUtc = _cursor.getLong(_cursorIndexOfCreatedAtUtc);
            final boolean _tmpIsPdfExported;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPdfExported);
            _tmpIsPdfExported = _tmp != 0;
            final String _tmpPdfExportPath;
            if (_cursor.isNull(_cursorIndexOfPdfExportPath)) {
              _tmpPdfExportPath = null;
            } else {
              _tmpPdfExportPath = _cursor.getString(_cursorIndexOfPdfExportPath);
            }
            _item = new SeizureEntity(_tmpSeizureId,_tmpOfficerBadgeId,_tmpOfficerFullName,_tmpStationCode,_tmpCaseDiaryRef,_tmpGnssLatitude,_tmpGnssLongitude,_tmpGnssAltitude,_tmpGnssAccuracy,_tmpNetworkTimestampUtc,_tmpDeviceTimestampLocal,_tmpAmbientLux,_tmpDeviceImeiHash,_tmpDeviceModel,_tmpReagentType,_tmpRawImageSha256,_tmpRawImagePath,_tmpCielabL,_tmpCielabA,_tmpCielabB,_tmpDeltaEReference,_tmpPresumptiveResult,_tmpConfidenceScore,_tmpAdulterantFlags,_tmpKineticHistoryJson,_tmpDeltaEHistoryJson,_tmpEcdsaSignature,_tmpPublicKeyHex,_tmpCreatedAtUtc,_tmpIsPdfExported,_tmpPdfExportPath);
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
  public Object getSeizuresInDateRange(final long startUtc, final long endUtc,
      final Continuation<? super List<SeizureEntity>> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM seizure_records \n"
            + "        WHERE createdAtUtc BETWEEN ? AND ? \n"
            + "        ORDER BY createdAtUtc DESC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, startUtc);
    _argIndex = 2;
    _statement.bindLong(_argIndex, endUtc);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SeizureEntity>>() {
      @Override
      @NonNull
      public List<SeizureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeizureId = CursorUtil.getColumnIndexOrThrow(_cursor, "seizureId");
          final int _cursorIndexOfOfficerBadgeId = CursorUtil.getColumnIndexOrThrow(_cursor, "officerBadgeId");
          final int _cursorIndexOfOfficerFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "officerFullName");
          final int _cursorIndexOfStationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "stationCode");
          final int _cursorIndexOfCaseDiaryRef = CursorUtil.getColumnIndexOrThrow(_cursor, "caseDiaryRef");
          final int _cursorIndexOfGnssLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLatitude");
          final int _cursorIndexOfGnssLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssLongitude");
          final int _cursorIndexOfGnssAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAltitude");
          final int _cursorIndexOfGnssAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "gnssAccuracy");
          final int _cursorIndexOfNetworkTimestampUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "networkTimestampUtc");
          final int _cursorIndexOfDeviceTimestampLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceTimestampLocal");
          final int _cursorIndexOfAmbientLux = CursorUtil.getColumnIndexOrThrow(_cursor, "ambientLux");
          final int _cursorIndexOfDeviceImeiHash = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceImeiHash");
          final int _cursorIndexOfDeviceModel = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceModel");
          final int _cursorIndexOfReagentType = CursorUtil.getColumnIndexOrThrow(_cursor, "reagentType");
          final int _cursorIndexOfRawImageSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImageSha256");
          final int _cursorIndexOfRawImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "rawImagePath");
          final int _cursorIndexOfCielabL = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabL");
          final int _cursorIndexOfCielabA = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabA");
          final int _cursorIndexOfCielabB = CursorUtil.getColumnIndexOrThrow(_cursor, "cielabB");
          final int _cursorIndexOfDeltaEReference = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEReference");
          final int _cursorIndexOfPresumptiveResult = CursorUtil.getColumnIndexOrThrow(_cursor, "presumptiveResult");
          final int _cursorIndexOfConfidenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "confidenceScore");
          final int _cursorIndexOfAdulterantFlags = CursorUtil.getColumnIndexOrThrow(_cursor, "adulterantFlags");
          final int _cursorIndexOfKineticHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "kineticHistoryJson");
          final int _cursorIndexOfDeltaEHistoryJson = CursorUtil.getColumnIndexOrThrow(_cursor, "deltaEHistoryJson");
          final int _cursorIndexOfEcdsaSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "ecdsaSignature");
          final int _cursorIndexOfPublicKeyHex = CursorUtil.getColumnIndexOrThrow(_cursor, "publicKeyHex");
          final int _cursorIndexOfCreatedAtUtc = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtUtc");
          final int _cursorIndexOfIsPdfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "isPdfExported");
          final int _cursorIndexOfPdfExportPath = CursorUtil.getColumnIndexOrThrow(_cursor, "pdfExportPath");
          final List<SeizureEntity> _result = new ArrayList<SeizureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SeizureEntity _item;
            final String _tmpSeizureId;
            _tmpSeizureId = _cursor.getString(_cursorIndexOfSeizureId);
            final String _tmpOfficerBadgeId;
            _tmpOfficerBadgeId = _cursor.getString(_cursorIndexOfOfficerBadgeId);
            final String _tmpOfficerFullName;
            _tmpOfficerFullName = _cursor.getString(_cursorIndexOfOfficerFullName);
            final String _tmpStationCode;
            _tmpStationCode = _cursor.getString(_cursorIndexOfStationCode);
            final String _tmpCaseDiaryRef;
            _tmpCaseDiaryRef = _cursor.getString(_cursorIndexOfCaseDiaryRef);
            final double _tmpGnssLatitude;
            _tmpGnssLatitude = _cursor.getDouble(_cursorIndexOfGnssLatitude);
            final double _tmpGnssLongitude;
            _tmpGnssLongitude = _cursor.getDouble(_cursorIndexOfGnssLongitude);
            final Double _tmpGnssAltitude;
            if (_cursor.isNull(_cursorIndexOfGnssAltitude)) {
              _tmpGnssAltitude = null;
            } else {
              _tmpGnssAltitude = _cursor.getDouble(_cursorIndexOfGnssAltitude);
            }
            final float _tmpGnssAccuracy;
            _tmpGnssAccuracy = _cursor.getFloat(_cursorIndexOfGnssAccuracy);
            final long _tmpNetworkTimestampUtc;
            _tmpNetworkTimestampUtc = _cursor.getLong(_cursorIndexOfNetworkTimestampUtc);
            final long _tmpDeviceTimestampLocal;
            _tmpDeviceTimestampLocal = _cursor.getLong(_cursorIndexOfDeviceTimestampLocal);
            final Float _tmpAmbientLux;
            if (_cursor.isNull(_cursorIndexOfAmbientLux)) {
              _tmpAmbientLux = null;
            } else {
              _tmpAmbientLux = _cursor.getFloat(_cursorIndexOfAmbientLux);
            }
            final String _tmpDeviceImeiHash;
            _tmpDeviceImeiHash = _cursor.getString(_cursorIndexOfDeviceImeiHash);
            final String _tmpDeviceModel;
            _tmpDeviceModel = _cursor.getString(_cursorIndexOfDeviceModel);
            final String _tmpReagentType;
            _tmpReagentType = _cursor.getString(_cursorIndexOfReagentType);
            final String _tmpRawImageSha256;
            _tmpRawImageSha256 = _cursor.getString(_cursorIndexOfRawImageSha256);
            final String _tmpRawImagePath;
            _tmpRawImagePath = _cursor.getString(_cursorIndexOfRawImagePath);
            final float _tmpCielabL;
            _tmpCielabL = _cursor.getFloat(_cursorIndexOfCielabL);
            final float _tmpCielabA;
            _tmpCielabA = _cursor.getFloat(_cursorIndexOfCielabA);
            final float _tmpCielabB;
            _tmpCielabB = _cursor.getFloat(_cursorIndexOfCielabB);
            final float _tmpDeltaEReference;
            _tmpDeltaEReference = _cursor.getFloat(_cursorIndexOfDeltaEReference);
            final String _tmpPresumptiveResult;
            _tmpPresumptiveResult = _cursor.getString(_cursorIndexOfPresumptiveResult);
            final float _tmpConfidenceScore;
            _tmpConfidenceScore = _cursor.getFloat(_cursorIndexOfConfidenceScore);
            final String _tmpAdulterantFlags;
            if (_cursor.isNull(_cursorIndexOfAdulterantFlags)) {
              _tmpAdulterantFlags = null;
            } else {
              _tmpAdulterantFlags = _cursor.getString(_cursorIndexOfAdulterantFlags);
            }
            final String _tmpKineticHistoryJson;
            _tmpKineticHistoryJson = _cursor.getString(_cursorIndexOfKineticHistoryJson);
            final String _tmpDeltaEHistoryJson;
            _tmpDeltaEHistoryJson = _cursor.getString(_cursorIndexOfDeltaEHistoryJson);
            final String _tmpEcdsaSignature;
            _tmpEcdsaSignature = _cursor.getString(_cursorIndexOfEcdsaSignature);
            final String _tmpPublicKeyHex;
            _tmpPublicKeyHex = _cursor.getString(_cursorIndexOfPublicKeyHex);
            final long _tmpCreatedAtUtc;
            _tmpCreatedAtUtc = _cursor.getLong(_cursorIndexOfCreatedAtUtc);
            final boolean _tmpIsPdfExported;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPdfExported);
            _tmpIsPdfExported = _tmp != 0;
            final String _tmpPdfExportPath;
            if (_cursor.isNull(_cursorIndexOfPdfExportPath)) {
              _tmpPdfExportPath = null;
            } else {
              _tmpPdfExportPath = _cursor.getString(_cursorIndexOfPdfExportPath);
            }
            _item = new SeizureEntity(_tmpSeizureId,_tmpOfficerBadgeId,_tmpOfficerFullName,_tmpStationCode,_tmpCaseDiaryRef,_tmpGnssLatitude,_tmpGnssLongitude,_tmpGnssAltitude,_tmpGnssAccuracy,_tmpNetworkTimestampUtc,_tmpDeviceTimestampLocal,_tmpAmbientLux,_tmpDeviceImeiHash,_tmpDeviceModel,_tmpReagentType,_tmpRawImageSha256,_tmpRawImagePath,_tmpCielabL,_tmpCielabA,_tmpCielabB,_tmpDeltaEReference,_tmpPresumptiveResult,_tmpConfidenceScore,_tmpAdulterantFlags,_tmpKineticHistoryJson,_tmpDeltaEHistoryJson,_tmpEcdsaSignature,_tmpPublicKeyHex,_tmpCreatedAtUtc,_tmpIsPdfExported,_tmpPdfExportPath);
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
  public Object getSeizureCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM seizure_records";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object getPendingExportCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM seizure_records WHERE isPdfExported = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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

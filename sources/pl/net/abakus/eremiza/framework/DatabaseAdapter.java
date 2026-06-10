package pl.net.abakus.eremiza.framework;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import pl.net.abakus.eremiza.model.Adm;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.CatalogValue;
import pl.net.abakus.eremiza.model.ChatMessage;
import pl.net.abakus.eremiza.model.MediaEntry;
import pl.net.abakus.eremiza.model.Note;
import pl.net.abakus.eremiza.model.Status;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.AdmLevel;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.CatalogKind;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;
import pl.net.abakus.eremiza.model.enums.NoteStatus;
import pl.net.abakus.eremiza.model.enums.StatusEvent;
import pl.net.abakus.eremiza.model.enums.StatusState;

/* JADX INFO: loaded from: classes2.dex */
public class DatabaseAdapter {
    public static final String COL_ADM_LEVEL = "level";
    public static final String COL_ADM_NAME = "name";
    public static final String COL_ADM_PARENT_ID = "parent_id";
    public static final String COL_ADM_TERYT = "teryt";
    public static final String COL_ALARM_ADDR_POINT = "addr_point";
    public static final String COL_ALARM_ADM_TERYT = "adm_teryt";
    public static final String COL_ALARM_APARTMENT = "apartment";
    public static final String COL_ALARM_AQUIRED = "aquired";
    public static final String COL_ALARM_BSIS_ID = "bsis_id";
    public static final String COL_ALARM_BSIS_NAME = "bsis_name";
    public static final String COL_ALARM_COMMANDERS = "commanders";
    public static final String COL_ALARM_CONFIRMED = "confirmed";
    public static final String COL_ALARM_DECLINED = "declined";
    public static final String COL_ALARM_DELIVERED = "notified";
    public static final String COL_ALARM_DESCRIPTION = "description";
    public static final String COL_ALARM_DISPATCHED_BSIS_NAME = "dispatched_bsis_name";
    public static final String COL_ALARM_DRIVERS = "drivers";
    public static final String COL_ALARM_DRIVERS_CAT_C = "drivers_cat_c";
    public static final String COL_ALARM_EXPIRATION = "expiration";
    public static final String COL_ALARM_FIRST_AID = "first_aid";
    public static final String COL_ALARM_KIND = "kind";
    public static final String COL_ALARM_LATITUDE = "latitude";
    public static final String COL_ALARM_LOCALITY = "locality";
    public static final String COL_ALARM_LOC_ACCURACY = "loc_accuracy";
    public static final String COL_ALARM_LONGITUDE = "longitude";
    public static final String COL_ALARM_OU_ID = "ou_id";
    public static final String COL_ALARM_OU_NAME = "ou_name";
    public static final String COL_ALARM_STATUS = "status";
    public static final String COL_ALARM_STREET = "street";
    public static final String COL_ALARM_SUB_KIND = "sub_kind";
    public static final String COL_ALARM_TIME_COST = "time_cost";
    public static final String COL_CATALOG_VALUES_CODE = "code";
    public static final String COL_CATALOG_VALUES_KIND = "kind";
    public static final String COL_CATALOG_VALUES_NAME = "name";
    public static final String COL_CHAT_MESSAGE_AQUIRED = "aquired";
    public static final String COL_CHAT_MESSAGE_BSIS_ID = "bsis_id";
    public static final String COL_CHAT_MESSAGE_BSIS_NAME = "bsis_n";
    public static final String COL_CHAT_MESSAGE_CONTENT = "content";
    public static final String COL_CHAT_MESSAGE_OU_ID = "ou_id";
    public static final String COL_CHAT_MESSAGE_READ = "f_read";
    public static final String COL_CHAT_MESSAGE_STATUS = "status";
    public static final String COL_DELETED = "f_deleted";
    public static final String COL_ID = "_id";
    public static final String COL_MEDIA_ALARM_ID = "alarm_id";
    public static final String COL_MEDIA_AQUIRE_TIME = "aquire_time";
    public static final String COL_MEDIA_BSIS_ID = "bsis_id";
    public static final String COL_MEDIA_CANCELLED = "f_cancelled";
    public static final String COL_MEDIA_CONTENT_TYPE = "content_type";
    public static final String COL_MEDIA_FILE_DB_LINK = "file_db_link";
    public static final String COL_MEDIA_FILE_PATH = "file_path";
    public static final String COL_MEDIA_LATITUDE = "latitude";
    public static final String COL_MEDIA_LONGITUDE = "longitude";
    public static final String COL_MEDIA_SENT_API = "f_sent_api";
    public static final String COL_MEDIA_SENT_FILE_DB = "f_sent_file_db";
    public static final String COL_MEDIA_SHOW_IN_KM_KP = "f_show_in_km_kp";
    public static final String COL_MEDIA_TOKEN_BASE64 = "token_base64";
    public static final String COL_MEDIA_TOKEN_TIME = "token_time";
    public static final String COL_MODIFIED = "modified";
    public static final String COL_NOTE_AQUIRED = "aquired";
    public static final String COL_NOTE_BSIS_ID = "bsis_id";
    public static final String COL_NOTE_CONTENT = "content";
    public static final String COL_NOTE_STATUS = "status";
    public static final String COL_NOTE_TITLE = "title";
    public static final String COL_REC_VER_NO = "rec_ver_no";
    public static final String COL_REMIZA_ID = "remiza_id";
    public static final String COL_STATUS_AQUIRE_TIME = "aquire_time";
    public static final String COL_STATUS_BSIS_ID = "bsis_id";
    public static final String COL_STATUS_EVENT = "status_event";
    public static final String COL_STATUS_STATE = "status_state";
    public static final String COL_USER_2FA_ENABLED = "f_2fa_enabled";
    public static final String COL_USER_AUTHORIZED = "f_authorized";
    public static final String COL_USER_BSIS_ID = "bsis_id";
    public static final String COL_USER_BSIS_KIND = "bsis_kind";
    public static final String COL_USER_BSIS_NAME = "bsis_name";
    public static final String COL_USER_BSIS_OU_ID = "bsis_ou_id";
    public static final String COL_USER_BSIS_OU_LATITUDE = "bsis_ou_latitude";
    public static final String COL_USER_BSIS_OU_LONGITUDE = "bsis_ou_longitude";
    public static final String COL_USER_BSIS_OU_NAME = "bsis_ou_name";
    public static final String COL_USER_CC_ORG_ID = "cc_org_id";
    public static final String COL_USER_FIRST_NAME = "first_name";
    public static final String COL_USER_LAST_NAME = "last_name";
    public static final String COL_USER_LOGGED_IN = "f_logged_in";
    public static final String COL_USER_LOGIN = "login";
    public static final String COL_USER_MOBILE_ACCESS = "f_mobile_access";
    public static final String COL_USER_ORG_ADMIN = "f_org_admin";
    public static final String COL_USER_ORG_ENABLED = "f_org_enabled";
    public static final String COL_USER_ORG_ID = "org_id";
    public static final String COL_USER_ORG_NAME = "org_name";
    public static final String COL_USER_PASSWORD_HASH = "password_hash";
    public static final String COL_USER_PERMISSION_LIST = "permission_list";
    private static final String DB_CREATE_ADM = "CREATE TABLE adm (_id INTEGER PRIMARY KEY, parent_id INTEGER, name TEXT NOT NULL, level INTEGER NOT NULL, teryt TEXT NOT NULL, modified INTEGER NOT NULL, f_deleted INTEGER NOT NULL DEFAULT 0);";
    private static final String DB_CREATE_ALARMS = "CREATE TABLE alarms (_id INTEGER PRIMARY KEY, ou_id INTEGER NOT NULL, ou_name TEXT, bsis_id INTEGER, bsis_name TEXT NOT NULL, dispatched_bsis_name TEXT, kind INTEGER NOT NULL, sub_kind TEXT, description TEXT, aquired INTEGER NOT NULL, expiration INTEGER NOT NULL, latitude REAL, longitude REAL, adm_teryt TEXT, locality TEXT, street TEXT, addr_point TEXT, apartment TEXT, notified INTEGER NOT NULL DEFAULT 0, confirmed INTEGER NOT NULL DEFAULT 0, declined INTEGER NOT NULL DEFAULT 0, commanders INTEGER NOT NULL DEFAULT 0, drivers INTEGER NOT NULL DEFAULT 0, drivers_cat_c INTEGER NOT NULL DEFAULT 0, first_aid INTEGER NOT NULL DEFAULT 0, status INTEGER NOT NULL DEFAULT 0, loc_accuracy INTEGER NOT NULL DEFAULT 0, time_cost INTEGER, modified INTEGER NOT NULL, rec_ver_no INTEGER NOT NULL, f_deleted INTEGER NOT NULL DEFAULT 0);";
    private static final String DB_CREATE_CATALOG_VALUES = "CREATE TABLE catalog_values (_id INTEGER PRIMARY KEY, name TEXT NOT NULL, code TEXT, kind INTEGER NOT NULL, modified INTEGER NOT NULL, f_deleted INTEGER NOT NULL DEFAULT 0);";
    private static final String DB_CREATE_CHAT_MESSAGES = "CREATE TABLE chat_messages (_id INTEGER PRIMARY KEY AUTOINCREMENT, ou_id INTEGER NOT NULL, bsis_id INTEGER, bsis_n TEXT, aquired INTEGER NOT NULL, content TEXT NOT NULL, f_read INTEGER NOT NULL, status INTEGER NOT NULL, remiza_id INTEGER, modified INTEGER NOT NULL, rec_ver_no INTEGER NOT NULL, f_deleted INTEGER NOT NULL DEFAULT 0);";
    private static final String DB_CREATE_MEDIA = "CREATE TABLE media (_id INTEGER PRIMARY KEY AUTOINCREMENT, alarm_id INTEGER, bsis_id INTEGER NOT NULL, file_path TEXT NOT NULL, aquire_time INTEGER NOT NULL, content_type TEXT NOT NULL, f_sent_file_db INTEGER NOT NULL, f_sent_api INTEGER NOT NULL, f_cancelled INTEGER NOT NULL, f_show_in_km_kp INTEGER NOT NULL, file_db_link TEXT, latitude REAL, longitude REAL, token_time INTEGER, token_base64 TEXT);";
    private static final String DB_CREATE_NOTES = "CREATE TABLE notes (_id INTEGER PRIMARY KEY AUTOINCREMENT, bsis_id INTEGER NOT NULL, aquired INTEGER NOT NULL, title TEXT, content TEXT NOT NULL, status INTEGER NOT NULL, remiza_id INTEGER, modified INTEGER NOT NULL, rec_ver_no INTEGER NOT NULL, f_deleted INTEGER NOT NULL DEFAULT 0);";
    private static final String DB_CREATE_STATUSES = "CREATE TABLE statuses (_id INTEGER PRIMARY KEY AUTOINCREMENT, bsis_id INTEGER NOT NULL, aquire_time INTEGER NOT NULL, status_event INTEGER NOT NULL, status_state INTEGER NOT NULL);";
    private static final String DB_CREATE_USERS = "CREATE TABLE users (_id INTEGER PRIMARY KEY, org_id INTEGER NOT NULL, cc_org_id INTEGER, org_name TEXT NOT NULL, bsis_id INTEGER NOT NULL, bsis_kind INTEGER NOT NULL, bsis_ou_id INTEGER NOT NULL, bsis_name TEXT NOT NULL, bsis_ou_name TEXT NOT NULL, bsis_ou_latitude REAL, bsis_ou_longitude REAL, login TEXT NOT NULL, first_name TEXT, last_name TEXT, password_hash TEXT NOT NULL, permission_list TEXT, f_authorized INTEGER NOT NULL DEFAULT 0, f_mobile_access INTEGER NOT NULL DEFAULT 0, f_org_admin INTEGER NOT NULL DEFAULT 0, f_org_enabled INTEGER NOT NULL DEFAULT 0, f_2fa_enabled INTEGER NOT NULL DEFAULT 0, f_logged_in INTEGER NOT NULL DEFAULT 0, modified INTEGER NOT NULL, f_deleted INTEGER NOT NULL DEFAULT 0);";
    private static final String DB_NAME = "eremiza.db";
    private static final String DB_TABLE_ADM = "adm";
    private static final String DB_TABLE_ALARMS = "alarms";
    private static final String DB_TABLE_CATALOG_VALUES = "catalog_values";
    private static final String DB_TABLE_CHAT_MESSAGES = "chat_messages";
    private static final String DB_TABLE_MEDIA = "media";
    private static final String DB_TABLE_NOTES = "notes";
    private static final String DB_TABLE_STATUSES = "statuses";
    private static final String DB_TABLE_USERS = "users";
    private static final int DB_VERSION = 23;
    private DatabaseHelper dbHelper;

    public DatabaseAdapter(Context context) {
        this.dbHelper = new DatabaseHelper(context, DB_NAME, null, 23);
    }

    public synchronized User getUser(String str) {
        Cursor cursor = null;
        try {
            boolean z = true;
            Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_USERS, new String[]{COL_ID, COL_USER_ORG_ID, COL_USER_ORG_NAME, COL_USER_CC_ORG_ID, "bsis_id", COL_USER_BSIS_KIND, COL_USER_BSIS_OU_ID, "bsis_name", COL_USER_BSIS_OU_NAME, COL_USER_BSIS_OU_LATITUDE, COL_USER_BSIS_OU_LONGITUDE, COL_USER_LOGIN, COL_USER_FIRST_NAME, COL_USER_LAST_NAME, COL_USER_PASSWORD_HASH, COL_USER_PERMISSION_LIST, COL_USER_AUTHORIZED, COL_USER_MOBILE_ACCESS, COL_USER_ORG_ADMIN, COL_USER_ORG_ENABLED, COL_USER_2FA_ENABLED, COL_USER_LOGGED_IN, COL_MODIFIED, COL_DELETED}, "LOWER(login) = '" + str.toLowerCase() + "'", null, null, null, null);
            try {
                cursorQuery.moveToFirst();
                if (!cursorQuery.isAfterLast()) {
                    User user = new User();
                    user.setId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID)));
                    user.setOrgId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_USER_ORG_ID)));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_USER_CC_ORG_ID))) {
                        user.setCcOrgId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_USER_CC_ORG_ID))));
                    } else {
                        user.setCcOrgId(null);
                    }
                    user.setOrgName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_ORG_NAME)));
                    user.setBsisId(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id")));
                    user.setBsisKind(BsisKind.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_BSIS_KIND))));
                    user.setBsisOuId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_ID)));
                    user.setBsisName(cursorQuery.getString(cursorQuery.getColumnIndex("bsis_name")));
                    user.setBsisOuName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_NAME)));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LATITUDE))) {
                        user.setBsisOuLatitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LATITUDE))));
                    } else {
                        user.setBsisOuLatitude(null);
                    }
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LONGITUDE))) {
                        user.setBsisOuLongitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LONGITUDE))));
                    } else {
                        user.setBsisOuLongitude(null);
                    }
                    user.setLogin(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_LOGIN)));
                    user.setFirstName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_FIRST_NAME)));
                    user.setLastName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_LAST_NAME)));
                    user.setPasswordHash(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_PASSWORD_HASH)));
                    user.setAuthorized(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_AUTHORIZED)) == 1);
                    user.setMobileAccess(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_MOBILE_ACCESS)) == 1);
                    user.setOrgAdmin(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_ORG_ADMIN)) == 1);
                    user.setOrgEnabled(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_ORG_ENABLED)) == 1);
                    user.set2FaEnabled(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_2FA_ENABLED)) == 1);
                    user.setLoggedIn(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_LOGGED_IN)) == 1);
                    user.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                    if (cursorQuery.getInt(cursorQuery.getColumnIndex(COL_DELETED)) != 1) {
                        z = false;
                    }
                    user.setDeleted(z);
                    String string = cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_PERMISSION_LIST));
                    if (!Utils.isStringNullOrEmpty(string)) {
                        ArrayList arrayList = new ArrayList();
                        for (String str2 : string.split(",")) {
                            arrayList.add(Integer.valueOf(Integer.parseInt(str2)));
                        }
                        user.setPermissionList(arrayList);
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    this.dbHelper.close();
                    return user;
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
                return null;
            } catch (Throwable th) {
                th = th;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public synchronized User getCurrentUser() {
        try {
        } finally {
            this.dbHelper.close();
        }
        return getCurrentUser(this.dbHelper.getReadableDatabase());
    }

    public synchronized void saveUser(User user) {
        try {
            SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_USER_LOGGED_IN, (Integer) 0);
            writableDatabase.update(DB_TABLE_USERS, contentValues, "_id != " + user.getId(), null);
            saveUser(user, writableDatabase);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized void clearUser(long j) {
        try {
            this.dbHelper.getWritableDatabase().delete(DB_TABLE_USERS, "_id = " + j, null);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized void logoutUser(long j) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_USER_LOGGED_IN, (Integer) 0);
            this.dbHelper.getWritableDatabase().update(DB_TABLE_USERS, contentValues, "_id = " + j, null);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized Adm getAdm(long j) {
        Throwable th;
        Cursor cursor = null;
        try {
            Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_ADM, new String[]{COL_ID, COL_ADM_PARENT_ID, "name", COL_ADM_LEVEL, COL_ADM_TERYT, COL_MODIFIED, COL_DELETED}, "_id = " + j, null, null, null, null);
            try {
                cursorQuery.moveToFirst();
                if (!cursorQuery.isAfterLast()) {
                    Adm adm = new Adm();
                    adm.setId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID)));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_ADM_PARENT_ID))) {
                        adm.setParentId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ADM_PARENT_ID))));
                    } else {
                        adm.setParentId(null);
                    }
                    adm.setName(cursorQuery.getString(cursorQuery.getColumnIndex("name")));
                    adm.setLevel(AdmLevel.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ADM_LEVEL))));
                    adm.setTeryt(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ADM_TERYT)));
                    adm.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                    adm.setDeleted(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_DELETED)) == 1);
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    this.dbHelper.close();
                    return adm;
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
                return null;
            } catch (Throwable th2) {
                th = th2;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th3) {
            th = th3;
        }
    }

    /* JADX WARN: Finally extract failed */
    public synchronized String getAdmPath(Adm adm) {
        if (adm == null) {
            return "";
        }
        if (adm.getTeryt() != null && adm.getTeryt().length() >= 6) {
            String str = "";
            Cursor cursorQuery = null;
            try {
                cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_ADM, new String[]{"name"}, "(level = " + AdmLevel.VOIVODESHIP.getNumber() + " AND teryt = '" + adm.getTeryt().substring(0, 2) + "') OR (level = " + AdmLevel.DISTRICT.getNumber() + " AND teryt = '" + adm.getTeryt().substring(0, 4) + "')", null, null, null, COL_ADM_LEVEL);
                cursorQuery.moveToFirst();
                while (!cursorQuery.isAfterLast()) {
                    str = str + cursorQuery.getString(cursorQuery.getColumnIndex("name")) + "/";
                    cursorQuery.moveToNext();
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
                return str + adm.getName();
            } catch (Throwable th) {
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
                throw th;
            }
        }
        return adm.getName();
    }

    public synchronized List<Adm> getAdmList(AdmLevel admLevel, Long l) {
        ArrayList arrayList;
        Throwable th;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_ADM, new String[]{COL_ID, COL_ADM_PARENT_ID, "name", COL_ADM_LEVEL, COL_ADM_TERYT, COL_MODIFIED}, "f_deleted = 0 AND level = " + admLevel.getNumber() + (l != null ? " AND parent_id = " + l : ""), null, null, null, "name COLLATE LOCALIZED ASC");
            try {
                cursorQuery.moveToFirst();
                while (!cursorQuery.isAfterLast()) {
                    Adm adm = new Adm();
                    adm.setId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID)));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_ADM_PARENT_ID))) {
                        adm.setParentId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ADM_PARENT_ID))));
                    } else {
                        adm.setParentId(null);
                    }
                    adm.setName(cursorQuery.getString(cursorQuery.getColumnIndex("name")));
                    adm.setLevel(AdmLevel.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ADM_LEVEL))));
                    adm.setTeryt(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ADM_TERYT)));
                    adm.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                    arrayList.add(adm);
                    cursorQuery.moveToNext();
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
            } catch (Throwable th2) {
                cursor = cursorQuery;
                th = th2;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th3) {
            th = th3;
        }
        return arrayList;
    }

    public synchronized Date getLastAdmModified() {
        long jLongForQuery;
        try {
            jLongForQuery = DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT MAX(modified) FROM adm", null);
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania daty modyfikacji ADM: ");
            return null;
        } finally {
            this.dbHelper.close();
        }
        return jLongForQuery > 0 ? new Date(jLongForQuery) : null;
    }

    public synchronized void saveAdm(Adm adm) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_ID, Long.valueOf(adm.getId()));
            contentValues.put(COL_ADM_PARENT_ID, adm.getParentId());
            contentValues.put("name", adm.getName());
            contentValues.put(COL_ADM_LEVEL, Integer.valueOf(adm.getLevel().getNumber()));
            contentValues.put(COL_ADM_TERYT, adm.getTeryt());
            contentValues.put(COL_MODIFIED, Long.valueOf(adm.getModified().getTime()));
            contentValues.put(COL_DELETED, Integer.valueOf(adm.isDeleted() ? 1 : 0));
            this.dbHelper.getWritableDatabase().insertWithOnConflict(DB_TABLE_ADM, null, contentValues, 5);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized List<CatalogValue> getCatalogValueList(CatalogKind catalogKind) {
        return getCatalogValueList(catalogKind, null);
    }

    public synchronized List<CatalogValue> getCatalogValueList(CatalogKind catalogKind, String str) {
        ArrayList arrayList;
        arrayList = new ArrayList();
        Cursor cursorQuery = null;
        try {
            cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_CATALOG_VALUES, new String[]{COL_ID, "name", COL_CATALOG_VALUES_CODE, "kind", COL_MODIFIED}, "f_deleted = 0 AND kind = " + catalogKind.getNumber() + (Utils.isStringNullOrEmpty(str) ? "" : " AND code = '" + str + "'"), null, null, null, "code, name COLLATE LOCALIZED ASC");
            cursorQuery.moveToFirst();
            while (!cursorQuery.isAfterLast()) {
                CatalogValue catalogValue = new CatalogValue();
                catalogValue.setId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID)));
                catalogValue.setName(cursorQuery.getString(cursorQuery.getColumnIndex("name")));
                catalogValue.setCode(cursorQuery.getString(cursorQuery.getColumnIndex(COL_CATALOG_VALUES_CODE)));
                catalogValue.setKind(CatalogKind.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex("kind"))));
                catalogValue.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                arrayList.add(catalogValue);
                cursorQuery.moveToNext();
            }
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            this.dbHelper.close();
        }
        return arrayList;
    }

    public synchronized Date getLastCatalogValueModified(CatalogKind catalogKind) {
        long jLongForQuery;
        try {
            try {
                jLongForQuery = DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT MAX(modified) FROM catalog_values WHERE kind = " + catalogKind.getNumber(), null);
            } finally {
                this.dbHelper.close();
            }
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania daty modyfikacji katalogu: ");
            return null;
        }
        return jLongForQuery > 0 ? new Date(jLongForQuery) : null;
    }

    public synchronized void saveCatalogValue(CatalogValue catalogValue) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_ID, Long.valueOf(catalogValue.getId()));
            contentValues.put("name", catalogValue.getName());
            contentValues.put(COL_CATALOG_VALUES_CODE, catalogValue.getCode());
            contentValues.put("kind", Integer.valueOf(catalogValue.getKind().getNumber()));
            contentValues.put(COL_MODIFIED, Long.valueOf(catalogValue.getModified().getTime()));
            contentValues.put(COL_DELETED, Integer.valueOf(catalogValue.isDeleted() ? 1 : 0));
            this.dbHelper.getWritableDatabase().insertWithOnConflict(DB_TABLE_CATALOG_VALUES, null, contentValues, 5);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized List<Status> getStatuses(long j) {
        ArrayList arrayList;
        arrayList = new ArrayList();
        Cursor cursorQuery = null;
        try {
            cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_STATUSES, new String[]{"aquire_time", COL_STATUS_EVENT, COL_STATUS_STATE}, "bsis_id = " + j, null, null, null, null);
            cursorQuery.moveToFirst();
            while (!cursorQuery.isAfterLast()) {
                Status status = new Status();
                status.setAquireTime(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquire_time"))));
                status.setStatusEvent(StatusEvent.values()[cursorQuery.getInt(cursorQuery.getColumnIndex(COL_STATUS_EVENT))]);
                status.setState(StatusState.values()[cursorQuery.getInt(cursorQuery.getColumnIndex(COL_STATUS_STATE))]);
                arrayList.add(status);
                cursorQuery.moveToNext();
            }
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            this.dbHelper.close();
        }
        return arrayList;
    }

    public synchronized void saveStatus(long j, StatusEvent statusEvent, Date date, StatusState statusState) {
        Long lValueOf;
        Cursor cursor = null;
        try {
            SQLiteDatabase writableDatabase = this.dbHelper.getWritableDatabase();
            Cursor cursorQuery = writableDatabase.query(DB_TABLE_STATUSES, new String[]{COL_ID}, "status_event = " + statusEvent.ordinal() + " AND bsis_id = " + j, null, null, null, null);
            try {
                if (cursorQuery.getCount() > 0) {
                    cursorQuery.moveToFirst();
                    lValueOf = Long.valueOf(cursorQuery.getLong(0));
                } else {
                    lValueOf = null;
                }
                ContentValues contentValues = new ContentValues();
                contentValues.put("aquire_time", Long.valueOf(date.getTime()));
                contentValues.put(COL_STATUS_EVENT, Integer.valueOf(statusEvent.ordinal()));
                contentValues.put(COL_STATUS_STATE, Integer.valueOf(statusState.ordinal()));
                contentValues.put("bsis_id", Long.valueOf(j));
                if (lValueOf != null) {
                    writableDatabase.update(DB_TABLE_STATUSES, contentValues, "_id = " + lValueOf, null);
                } else {
                    writableDatabase.insert(DB_TABLE_STATUSES, null, contentValues);
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
            } catch (Throwable th) {
                th = th;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public synchronized void clearStatuses(long j) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_STATUS_STATE, Integer.valueOf(StatusState.NEW.ordinal()));
            this.dbHelper.getWritableDatabase().update(DB_TABLE_STATUSES, contentValues, "bsis_id = " + j, null);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized void clearPendingStatuses(long j) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_STATUS_STATE, Integer.valueOf(StatusState.NEW.ordinal()));
            this.dbHelper.getWritableDatabase().update(DB_TABLE_STATUSES, contentValues, "status_state = " + StatusState.PENDING.ordinal() + " AND bsis_id = " + j, null);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized List<Alarm> getAlarmList(long j, int i, int i2) {
        ArrayList arrayList;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_ALARMS, new String[]{COL_ID, "ou_id", COL_ALARM_OU_NAME, "bsis_id", "bsis_name", COL_ALARM_DISPATCHED_BSIS_NAME, "kind", COL_ALARM_SUB_KIND, COL_ALARM_DESCRIPTION, "aquired", COL_ALARM_EXPIRATION, "latitude", "longitude", COL_ALARM_ADM_TERYT, COL_ALARM_LOCALITY, COL_ALARM_STREET, COL_ALARM_ADDR_POINT, COL_ALARM_APARTMENT, COL_ALARM_DELIVERED, COL_ALARM_CONFIRMED, COL_ALARM_DECLINED, "status", COL_ALARM_LOC_ACCURACY, COL_ALARM_COMMANDERS, COL_ALARM_DRIVERS, COL_ALARM_DRIVERS_CAT_C, COL_ALARM_FIRST_AID, COL_ALARM_TIME_COST, COL_REC_VER_NO, COL_MODIFIED}, "ou_id = " + j + " AND f_deleted = 0", null, null, null, "aquired DESC", i2 + ", " + i);
            try {
                cursorQuery.moveToFirst();
                while (!cursorQuery.isAfterLast()) {
                    Alarm alarm = new Alarm();
                    alarm.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                    alarm.setOuId(cursorQuery.getLong(cursorQuery.getColumnIndex("ou_id")));
                    alarm.setOuName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_OU_NAME)));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex("bsis_id"))) {
                        alarm.setBsisId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id"))));
                    } else {
                        alarm.setBsisId(null);
                    }
                    alarm.setBsisName(cursorQuery.getString(cursorQuery.getColumnIndex("bsis_name")));
                    alarm.setDispatchedBsisName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_DISPATCHED_BSIS_NAME)));
                    alarm.setKind(AlarmKind.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex("kind"))));
                    alarm.setSubKind(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_SUB_KIND)));
                    alarm.setDescription(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_DESCRIPTION)));
                    alarm.setAquired(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquired"))));
                    alarm.setExpiration(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ALARM_EXPIRATION))));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex("latitude"))) {
                        alarm.setLatitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("latitude"))));
                    } else {
                        alarm.setLatitude(null);
                    }
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex("longitude"))) {
                        alarm.setLongitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("longitude"))));
                    } else {
                        alarm.setLongitude(null);
                    }
                    alarm.setAdmTeryt(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_ADM_TERYT)));
                    alarm.setLocality(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_LOCALITY)));
                    alarm.setStreet(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_STREET)));
                    alarm.setAddrPoint(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_ADDR_POINT)));
                    alarm.setApartment(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_APARTMENT)));
                    alarm.setDelivered(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DELIVERED)));
                    alarm.setConfirmed(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_CONFIRMED)));
                    alarm.setDeclined(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DECLINED)));
                    alarm.setCommanders(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_COMMANDERS)));
                    alarm.setDrivers(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DRIVERS)));
                    alarm.setDriversCatC(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DRIVERS_CAT_C)));
                    alarm.setFirstAid(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_FIRST_AID)));
                    alarm.setStatus(AlarmNotificationStatus.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex("status"))));
                    alarm.setLocAccuracy(LocationAccuracy.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_LOC_ACCURACY))));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_ALARM_TIME_COST))) {
                        alarm.setTimeCost(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ALARM_TIME_COST))));
                    } else {
                        alarm.setTimeCost(null);
                    }
                    alarm.setRecVerNo(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REC_VER_NO)));
                    alarm.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                    arrayList.add(alarm);
                    cursorQuery.moveToNext();
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
            } catch (Throwable th) {
                th = th;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
        }
        return arrayList;
    }

    public synchronized List<Alarm> getAlarmList(long j, Date date) {
        ArrayList arrayList;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_ALARMS, new String[]{COL_ID, "ou_id", COL_ALARM_OU_NAME, "bsis_id", "bsis_name", COL_ALARM_DISPATCHED_BSIS_NAME, "kind", COL_ALARM_SUB_KIND, COL_ALARM_DESCRIPTION, "aquired", COL_ALARM_EXPIRATION, "latitude", "longitude", COL_ALARM_ADM_TERYT, COL_ALARM_LOCALITY, COL_ALARM_STREET, COL_ALARM_ADDR_POINT, COL_ALARM_APARTMENT, COL_ALARM_DELIVERED, COL_ALARM_CONFIRMED, COL_ALARM_DECLINED, "status", COL_ALARM_LOC_ACCURACY, COL_ALARM_COMMANDERS, COL_ALARM_DRIVERS, COL_ALARM_DRIVERS_CAT_C, COL_ALARM_FIRST_AID, COL_ALARM_TIME_COST, COL_REC_VER_NO, COL_MODIFIED}, "ou_id = " + j + " AND kind != " + AlarmKind.COMBAT_TEST.getNumber() + " AND f_deleted = 0 AND aquired >= " + date.getTime(), null, null, null, "aquired DESC", null);
            try {
                cursorQuery.moveToFirst();
                while (!cursorQuery.isAfterLast()) {
                    Alarm alarm = new Alarm();
                    alarm.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                    alarm.setOuId(cursorQuery.getLong(cursorQuery.getColumnIndex("ou_id")));
                    alarm.setOuName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_OU_NAME)));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex("bsis_id"))) {
                        alarm.setBsisId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id"))));
                    } else {
                        alarm.setBsisId(null);
                    }
                    alarm.setBsisName(cursorQuery.getString(cursorQuery.getColumnIndex("bsis_name")));
                    alarm.setDispatchedBsisName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_DISPATCHED_BSIS_NAME)));
                    alarm.setKind(AlarmKind.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex("kind"))));
                    alarm.setSubKind(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_SUB_KIND)));
                    alarm.setDescription(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_DESCRIPTION)));
                    alarm.setAquired(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquired"))));
                    alarm.setExpiration(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ALARM_EXPIRATION))));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex("latitude"))) {
                        alarm.setLatitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("latitude"))));
                    } else {
                        alarm.setLatitude(null);
                    }
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex("longitude"))) {
                        alarm.setLongitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("longitude"))));
                    } else {
                        alarm.setLongitude(null);
                    }
                    alarm.setAdmTeryt(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_ADM_TERYT)));
                    alarm.setLocality(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_LOCALITY)));
                    alarm.setStreet(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_STREET)));
                    alarm.setAddrPoint(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_ADDR_POINT)));
                    alarm.setApartment(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_APARTMENT)));
                    alarm.setDelivered(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DELIVERED)));
                    alarm.setConfirmed(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_CONFIRMED)));
                    alarm.setDeclined(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DECLINED)));
                    alarm.setCommanders(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_COMMANDERS)));
                    alarm.setDrivers(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DRIVERS)));
                    alarm.setDriversCatC(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DRIVERS_CAT_C)));
                    alarm.setFirstAid(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_FIRST_AID)));
                    alarm.setStatus(AlarmNotificationStatus.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex("status"))));
                    alarm.setLocAccuracy(LocationAccuracy.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_LOC_ACCURACY))));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_ALARM_TIME_COST))) {
                        alarm.setTimeCost(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ALARM_TIME_COST))));
                    } else {
                        alarm.setTimeCost(null);
                    }
                    alarm.setRecVerNo(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REC_VER_NO)));
                    alarm.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                    arrayList.add(alarm);
                    cursorQuery.moveToNext();
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
            } catch (Throwable th) {
                th = th;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
        }
        return arrayList;
    }

    public synchronized List<Alarm> getCcNotificationList(long j, long j2, int i, int i2) {
        ArrayList arrayList;
        Cursor cursorQuery;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_ALARMS, new String[]{COL_ID, "ou_id", COL_ALARM_OU_NAME, "bsis_id", "bsis_name", COL_ALARM_DISPATCHED_BSIS_NAME, "kind", COL_ALARM_SUB_KIND, COL_ALARM_DESCRIPTION, "aquired", COL_ALARM_EXPIRATION, "latitude", "longitude", COL_ALARM_ADM_TERYT, COL_ALARM_LOCALITY, COL_ALARM_STREET, COL_ALARM_ADDR_POINT, COL_ALARM_APARTMENT, COL_ALARM_DELIVERED, COL_ALARM_CONFIRMED, COL_ALARM_DECLINED, "status", COL_ALARM_LOC_ACCURACY, COL_ALARM_COMMANDERS, COL_ALARM_DRIVERS, COL_ALARM_DRIVERS_CAT_C, COL_ALARM_FIRST_AID, COL_ALARM_TIME_COST, COL_REC_VER_NO, COL_MODIFIED}, "bsis_id = " + j2 + " AND ou_id != " + j + " AND f_deleted = 0", null, null, null, "aquired DESC", i2 + ", " + i);
        } catch (Throwable th) {
            th = th;
        }
        try {
            cursorQuery.moveToFirst();
            while (!cursorQuery.isAfterLast()) {
                Alarm alarm = new Alarm();
                alarm.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                alarm.setOuId(cursorQuery.getLong(cursorQuery.getColumnIndex("ou_id")));
                alarm.setOuName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_OU_NAME)));
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex("bsis_id"))) {
                    alarm.setBsisId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id"))));
                } else {
                    alarm.setBsisId(null);
                }
                alarm.setBsisName(cursorQuery.getString(cursorQuery.getColumnIndex("bsis_name")));
                alarm.setDispatchedBsisName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_DISPATCHED_BSIS_NAME)));
                alarm.setKind(AlarmKind.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex("kind"))));
                alarm.setSubKind(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_SUB_KIND)));
                alarm.setDescription(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_DESCRIPTION)));
                alarm.setAquired(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquired"))));
                alarm.setExpiration(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ALARM_EXPIRATION))));
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex("latitude"))) {
                    alarm.setLatitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("latitude"))));
                } else {
                    alarm.setLatitude(null);
                }
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex("longitude"))) {
                    alarm.setLongitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("longitude"))));
                } else {
                    alarm.setLongitude(null);
                }
                alarm.setAdmTeryt(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_ADM_TERYT)));
                alarm.setLocality(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_LOCALITY)));
                alarm.setStreet(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_STREET)));
                alarm.setAddrPoint(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_ADDR_POINT)));
                alarm.setApartment(cursorQuery.getString(cursorQuery.getColumnIndex(COL_ALARM_APARTMENT)));
                alarm.setDelivered(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DELIVERED)));
                alarm.setConfirmed(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_CONFIRMED)));
                alarm.setDeclined(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DECLINED)));
                alarm.setCommanders(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_COMMANDERS)));
                alarm.setDrivers(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DRIVERS)));
                alarm.setDriversCatC(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_DRIVERS_CAT_C)));
                alarm.setFirstAid(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_FIRST_AID)));
                alarm.setStatus(AlarmNotificationStatus.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex("status"))));
                alarm.setLocAccuracy(LocationAccuracy.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_ALARM_LOC_ACCURACY))));
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_ALARM_TIME_COST))) {
                    alarm.setTimeCost(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ALARM_TIME_COST))));
                } else {
                    alarm.setTimeCost(null);
                }
                alarm.setRecVerNo(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REC_VER_NO)));
                alarm.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                arrayList.add(alarm);
                cursorQuery.moveToNext();
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            this.dbHelper.close();
        } catch (Throwable th2) {
            th = th2;
            cursor = cursorQuery;
            if (cursor != null) {
                cursor.close();
            }
            this.dbHelper.close();
            throw th;
        }
        return arrayList;
    }

    public synchronized boolean isAlarmPersisted(Alarm alarm) {
        try {
            DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT _id FROM alarms WHERE _id = " + alarm.getId(), null);
        } catch (Exception e) {
            Utils.log(e, "Błąd sprawdzania persystencji alarmu: ");
            return false;
        } finally {
            this.dbHelper.close();
        }
        return true;
    }

    public synchronized boolean isOngoingAlarm(long j) {
        try {
            try {
                DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT _id FROM alarms WHERE ou_id = " + j + " AND f_deleted = 0 AND expiration >= " + Calendar.getInstance().getTimeInMillis(), null);
            } finally {
                this.dbHelper.close();
            }
        } catch (Exception e) {
            Utils.log(e, "Błąd sprawdzania aktywnego alarmu: ");
            return false;
        }
        return true;
    }

    public synchronized AlarmNotificationStatus getAlarmNotificationStatus(Long l) {
        try {
            try {
                if (l != null) {
                    return AlarmNotificationStatus.fromNumber((int) DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT status FROM alarms WHERE _id = " + l, null));
                }
                return AlarmNotificationStatus.DELIVERED;
            } finally {
                this.dbHelper.close();
            }
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania statusu powiadomienia o alarmie: ");
            return AlarmNotificationStatus.DELIVERED;
        }
    }

    public synchronized Long getAlarmTimeCost(Long l) {
        if (l == null) {
            return null;
        }
        try {
            try {
                long jLongForQuery = DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT time_cost FROM alarms WHERE _id = " + l, null);
                return jLongForQuery > 0 ? Long.valueOf(jLongForQuery) : null;
            } catch (Exception e) {
                Utils.log(e, "Błąd pobierania kosztu czasu alarmu: ");
                return null;
            }
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized long saveAlarm(Alarm alarm) {
        ContentValues contentValues;
        try {
            contentValues = new ContentValues();
            contentValues.put(COL_ID, alarm.getId());
            contentValues.put("ou_id", Long.valueOf(alarm.getOuId()));
            contentValues.put(COL_ALARM_OU_NAME, alarm.getOuName());
            contentValues.put("bsis_id", alarm.getBsisId());
            contentValues.put("bsis_name", alarm.getBsisName());
            contentValues.put(COL_ALARM_DISPATCHED_BSIS_NAME, alarm.getDispatchedBsisName());
            contentValues.put("kind", Integer.valueOf(alarm.getKind().getNumber()));
            contentValues.put(COL_ALARM_SUB_KIND, alarm.getSubKind());
            contentValues.put(COL_ALARM_DESCRIPTION, alarm.getDescription());
            contentValues.put("aquired", Long.valueOf(alarm.getAquired().getTime()));
            contentValues.put(COL_ALARM_EXPIRATION, Long.valueOf(alarm.getExpiration().getTime()));
            contentValues.put("latitude", alarm.getLatitude());
            contentValues.put("longitude", alarm.getLongitude());
            contentValues.put(COL_ALARM_ADM_TERYT, alarm.getAdmTeryt());
            contentValues.put(COL_ALARM_LOCALITY, alarm.getLocality());
            contentValues.put(COL_ALARM_STREET, alarm.getStreet());
            contentValues.put(COL_ALARM_ADDR_POINT, alarm.getAddrPoint());
            contentValues.put(COL_ALARM_APARTMENT, alarm.getApartment());
            contentValues.put(COL_ALARM_DELIVERED, Integer.valueOf(alarm.getDelivered()));
            contentValues.put(COL_ALARM_CONFIRMED, Integer.valueOf(alarm.getConfirmed()));
            contentValues.put(COL_ALARM_DECLINED, Integer.valueOf(alarm.getDeclined()));
            contentValues.put(COL_ALARM_COMMANDERS, Integer.valueOf(alarm.getCommanders()));
            contentValues.put(COL_ALARM_DRIVERS, Integer.valueOf(alarm.getDrivers()));
            contentValues.put(COL_ALARM_DRIVERS_CAT_C, Integer.valueOf(alarm.getDriversCatC()));
            contentValues.put(COL_ALARM_FIRST_AID, Integer.valueOf(alarm.getFirstAid()));
            contentValues.put("status", Integer.valueOf(alarm.getStatus().getNumber()));
            contentValues.put(COL_ALARM_LOC_ACCURACY, Integer.valueOf(alarm.getLocAccuracy().getNumber()));
            contentValues.put(COL_ALARM_TIME_COST, alarm.getTimeCost());
            contentValues.put(COL_MODIFIED, Long.valueOf(alarm.getModified().getTime()));
            contentValues.put(COL_REC_VER_NO, Long.valueOf(alarm.getRecVerNo()));
            contentValues.put(COL_DELETED, Integer.valueOf(alarm.isDeleted() ? 1 : 0));
        } finally {
            this.dbHelper.close();
        }
        return this.dbHelper.getWritableDatabase().insertWithOnConflict(DB_TABLE_ALARMS, null, contentValues, 5);
    }

    public synchronized List<Note> getNoteList(long j, int i, int i2) {
        ArrayList arrayList;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_NOTES, new String[]{COL_ID, "bsis_id", "aquired", COL_NOTE_TITLE, "content", "status", COL_REMIZA_ID, COL_REC_VER_NO, COL_MODIFIED}, "bsis_id = " + j + " AND f_deleted = 0", null, null, null, "aquired DESC", i2 + ", " + i);
            try {
                cursorQuery.moveToFirst();
                while (!cursorQuery.isAfterLast()) {
                    Note note = new Note();
                    note.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                    note.setBsisId(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id")));
                    note.setAquired(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquired"))));
                    note.setTitle(cursorQuery.getString(cursorQuery.getColumnIndex(COL_NOTE_TITLE)));
                    note.setContent(cursorQuery.getString(cursorQuery.getColumnIndex("content")));
                    note.setStatus(NoteStatus.values()[cursorQuery.getInt(cursorQuery.getColumnIndex("status"))]);
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_REMIZA_ID))) {
                        note.setRemizaId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REMIZA_ID))));
                    } else {
                        note.setRemizaId(null);
                    }
                    note.setRecVerNo(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REC_VER_NO)));
                    note.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                    arrayList.add(note);
                    cursorQuery.moveToNext();
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
            } catch (Throwable th) {
                th = th;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
        }
        return arrayList;
    }

    public synchronized List<Note> getNoteToSynchronizeList(long j) {
        ArrayList arrayList;
        Cursor cursorQuery;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_NOTES, new String[]{COL_ID, "bsis_id", "aquired", COL_NOTE_TITLE, "content", "status", COL_REMIZA_ID, COL_REC_VER_NO, COL_MODIFIED, COL_DELETED}, "bsis_id = " + j + " AND status IN (" + NoteStatus.NEW.ordinal() + ", " + NoteStatus.CHANGED.ordinal() + ")", null, null, null, null, null);
        } catch (Throwable th) {
            th = th;
        }
        try {
            cursorQuery.moveToFirst();
            while (!cursorQuery.isAfterLast()) {
                Note note = new Note();
                note.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                note.setBsisId(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id")));
                note.setAquired(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquired"))));
                note.setTitle(cursorQuery.getString(cursorQuery.getColumnIndex(COL_NOTE_TITLE)));
                note.setContent(cursorQuery.getString(cursorQuery.getColumnIndex("content")));
                note.setStatus(NoteStatus.values()[cursorQuery.getInt(cursorQuery.getColumnIndex("status"))]);
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_REMIZA_ID))) {
                    note.setRemizaId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REMIZA_ID))));
                } else {
                    note.setRemizaId(null);
                }
                note.setRecVerNo(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REC_VER_NO)));
                note.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                note.setDeleted(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_DELETED)) == 1);
                arrayList.add(note);
                cursorQuery.moveToNext();
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            this.dbHelper.close();
        } catch (Throwable th2) {
            th = th2;
            cursor = cursorQuery;
            if (cursor != null) {
                cursor.close();
            }
            this.dbHelper.close();
            throw th;
        }
        return arrayList;
    }

    public synchronized Long getNoteId(Long l) {
        if (l == null) {
            return null;
        }
        try {
            return Long.valueOf(DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT _id FROM notes WHERE remiza_id = " + l, null));
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania ID notatki: ");
            return null;
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized long saveNote(Note note) {
        ContentValues contentValues;
        try {
            contentValues = new ContentValues();
            contentValues.put(COL_ID, note.getId());
            contentValues.put("bsis_id", Long.valueOf(note.getBsisId()));
            contentValues.put("aquired", Long.valueOf(note.getAquired().getTime()));
            contentValues.put(COL_NOTE_TITLE, note.getTitle());
            contentValues.put("content", note.getContent());
            contentValues.put("status", Integer.valueOf(note.getStatus().ordinal()));
            contentValues.put(COL_REMIZA_ID, note.getRemizaId());
            contentValues.put(COL_MODIFIED, Long.valueOf(note.getModified().getTime()));
            contentValues.put(COL_REC_VER_NO, Long.valueOf(note.getRecVerNo()));
            contentValues.put(COL_DELETED, Integer.valueOf(note.isDeleted() ? 1 : 0));
        } finally {
            this.dbHelper.close();
        }
        return this.dbHelper.getWritableDatabase().insertWithOnConflict(DB_TABLE_NOTES, null, contentValues, 5);
    }

    public synchronized List<MediaEntry> getMediaEntries(long j, boolean z) {
        ArrayList arrayList;
        String str;
        arrayList = new ArrayList();
        Cursor cursorQuery = null;
        try {
            SQLiteDatabase readableDatabase = this.dbHelper.getReadableDatabase();
            String[] strArr = {COL_ID, COL_MEDIA_ALARM_ID, "bsis_id", COL_MEDIA_FILE_PATH, "aquire_time", COL_MEDIA_CONTENT_TYPE, COL_MEDIA_SENT_FILE_DB, COL_MEDIA_SENT_API, COL_MEDIA_CANCELLED, COL_MEDIA_FILE_DB_LINK, "latitude", "longitude", COL_MEDIA_SHOW_IN_KM_KP, COL_MEDIA_TOKEN_TIME, COL_MEDIA_TOKEN_BASE64};
            if (z) {
                str = "f_cancelled = 0 AND (f_sent_file_db = 0 OR f_sent_api = 0) AND bsis_id = " + j;
            } else {
                str = "bsis_id = " + j;
            }
            cursorQuery = readableDatabase.query("media", strArr, str, null, null, null, null);
            cursorQuery.moveToFirst();
            while (!cursorQuery.isAfterLast()) {
                MediaEntry mediaEntry = new MediaEntry();
                mediaEntry.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_MEDIA_ALARM_ID))) {
                    mediaEntry.setAlarmId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MEDIA_ALARM_ID))));
                }
                mediaEntry.setBsisId(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id")));
                mediaEntry.setFilePath(cursorQuery.getString(cursorQuery.getColumnIndex(COL_MEDIA_FILE_PATH)));
                mediaEntry.setAquireTime(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquire_time"))));
                mediaEntry.setContentType(cursorQuery.getString(cursorQuery.getColumnIndex(COL_MEDIA_CONTENT_TYPE)));
                mediaEntry.setSentToFileDB(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_MEDIA_SENT_FILE_DB)) == 1);
                mediaEntry.setSentToApi(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_MEDIA_SENT_API)) == 1);
                mediaEntry.setCancelled(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_MEDIA_CANCELLED)) == 1);
                mediaEntry.setFileDbLink(cursorQuery.getString(cursorQuery.getColumnIndex(COL_MEDIA_FILE_DB_LINK)));
                mediaEntry.setShowInKmKp(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_MEDIA_SHOW_IN_KM_KP)) == 1);
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex("latitude"))) {
                    mediaEntry.setLatitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("latitude"))));
                }
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex("longitude"))) {
                    mediaEntry.setLongitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex("longitude"))));
                }
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_MEDIA_TOKEN_TIME))) {
                    mediaEntry.setTokenTime(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MEDIA_TOKEN_TIME))));
                }
                mediaEntry.setTokenBase64(cursorQuery.getString(cursorQuery.getColumnIndex(COL_MEDIA_TOKEN_BASE64)));
                arrayList.add(mediaEntry);
                cursorQuery.moveToNext();
            }
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            this.dbHelper.close();
        }
        return arrayList;
    }

    public synchronized void saveMediaEntry(MediaEntry mediaEntry) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_MEDIA_ALARM_ID, mediaEntry.getAlarmId());
            contentValues.put("bsis_id", Long.valueOf(mediaEntry.getBsisId()));
            contentValues.put(COL_MEDIA_FILE_PATH, mediaEntry.getFilePath());
            contentValues.put("aquire_time", Long.valueOf(mediaEntry.getAquireTime().getTime()));
            contentValues.put(COL_MEDIA_CONTENT_TYPE, mediaEntry.getContentType());
            contentValues.put(COL_MEDIA_SENT_FILE_DB, Integer.valueOf(mediaEntry.isSentToFileDB() ? 1 : 0));
            contentValues.put(COL_MEDIA_SENT_API, Integer.valueOf(mediaEntry.isSentToApi() ? 1 : 0));
            contentValues.put(COL_MEDIA_CANCELLED, Integer.valueOf(mediaEntry.isCancelled() ? 1 : 0));
            contentValues.put(COL_MEDIA_SHOW_IN_KM_KP, Integer.valueOf(mediaEntry.isShowInKmKp() ? 1 : 0));
            contentValues.put(COL_MEDIA_FILE_DB_LINK, mediaEntry.getFileDbLink());
            contentValues.put("latitude", mediaEntry.getLatitude());
            contentValues.put("longitude", mediaEntry.getLongitude());
            contentValues.put(COL_MEDIA_TOKEN_TIME, mediaEntry.getTokenTime() != null ? Long.valueOf(mediaEntry.getTokenTime().getTime()) : null);
            contentValues.put(COL_MEDIA_TOKEN_BASE64, mediaEntry.getTokenBase64());
            if (mediaEntry.getId() != null) {
                this.dbHelper.getWritableDatabase().update("media", contentValues, "_id = " + mediaEntry.getId(), null);
            } else {
                mediaEntry.setId(Long.valueOf(this.dbHelper.getWritableDatabase().insert("media", null, contentValues)));
            }
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized List<ChatMessage> getChatMessageList(long j, int i, int i2) {
        ArrayList arrayList;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            Cursor cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_CHAT_MESSAGES, new String[]{COL_ID, "ou_id", "bsis_id", COL_CHAT_MESSAGE_BSIS_NAME, "aquired", "content", COL_CHAT_MESSAGE_READ, "status", COL_REMIZA_ID, COL_REC_VER_NO, COL_MODIFIED}, "ou_id = " + j + " AND f_deleted = 0", null, null, null, "aquired DESC", i2 + ", " + i);
            try {
                cursorQuery.moveToFirst();
                while (!cursorQuery.isAfterLast()) {
                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                    chatMessage.setOuId(cursorQuery.getLong(cursorQuery.getColumnIndex("ou_id")));
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex("bsis_id"))) {
                        chatMessage.setBsisId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id"))));
                    } else {
                        chatMessage.setBsisId(null);
                    }
                    chatMessage.setBsisName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_CHAT_MESSAGE_BSIS_NAME)));
                    chatMessage.setAquired(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquired"))));
                    chatMessage.setContent(cursorQuery.getString(cursorQuery.getColumnIndex("content")));
                    chatMessage.setRead(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_CHAT_MESSAGE_READ)) == 1);
                    chatMessage.setStatus(NoteStatus.values()[cursorQuery.getInt(cursorQuery.getColumnIndex("status"))]);
                    if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_REMIZA_ID))) {
                        chatMessage.setRemizaId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REMIZA_ID))));
                    } else {
                        chatMessage.setRemizaId(null);
                    }
                    chatMessage.setRecVerNo(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REC_VER_NO)));
                    chatMessage.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                    arrayList.add(chatMessage);
                    cursorQuery.moveToNext();
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                this.dbHelper.close();
            } catch (Throwable th) {
                th = th;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                this.dbHelper.close();
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
        }
        return arrayList;
    }

    public synchronized List<ChatMessage> getChatMessageToSynchronizeList(long j) {
        ArrayList arrayList;
        Cursor cursorQuery;
        arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            cursorQuery = this.dbHelper.getReadableDatabase().query(DB_TABLE_CHAT_MESSAGES, new String[]{COL_ID, "ou_id", "bsis_id", COL_CHAT_MESSAGE_BSIS_NAME, "aquired", "content", COL_CHAT_MESSAGE_READ, "status", COL_REMIZA_ID, COL_REC_VER_NO, COL_MODIFIED, COL_DELETED}, "bsis_id = " + j + " AND status IN (" + NoteStatus.NEW.ordinal() + ", " + NoteStatus.CHANGED.ordinal() + ")", null, null, null, null, null);
        } catch (Throwable th) {
            th = th;
        }
        try {
            cursorQuery.moveToFirst();
            while (!cursorQuery.isAfterLast()) {
                ChatMessage chatMessage = new ChatMessage();
                chatMessage.setId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID))));
                chatMessage.setOuId(cursorQuery.getLong(cursorQuery.getColumnIndex("ou_id")));
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex("bsis_id"))) {
                    chatMessage.setBsisId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id"))));
                } else {
                    chatMessage.setBsisId(null);
                }
                chatMessage.setBsisName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_CHAT_MESSAGE_BSIS_NAME)));
                chatMessage.setAquired(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex("aquired"))));
                chatMessage.setContent(cursorQuery.getString(cursorQuery.getColumnIndex("content")));
                chatMessage.setRead(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_CHAT_MESSAGE_READ)) == 1);
                chatMessage.setStatus(NoteStatus.values()[cursorQuery.getInt(cursorQuery.getColumnIndex("status"))]);
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_REMIZA_ID))) {
                    chatMessage.setRemizaId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REMIZA_ID))));
                } else {
                    chatMessage.setRemizaId(null);
                }
                chatMessage.setRecVerNo(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_REC_VER_NO)));
                chatMessage.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                chatMessage.setDeleted(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_DELETED)) == 1);
                arrayList.add(chatMessage);
                cursorQuery.moveToNext();
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            this.dbHelper.close();
        } catch (Throwable th2) {
            th = th2;
            cursor = cursorQuery;
            if (cursor != null) {
                cursor.close();
            }
            this.dbHelper.close();
            throw th;
        }
        return arrayList;
    }

    public synchronized Long getChatMessageId(Long l) {
        if (l == null) {
            return null;
        }
        try {
            return Long.valueOf(DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT _id FROM chat_messages WHERE remiza_id = " + l, null));
        } catch (Exception e) {
            Utils.log(e, "Błąd pobierania ID wiadomości czatu: ");
            return null;
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized boolean isUnreadChatMessage(long j) {
        try {
            DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), "SELECT _id FROM chat_messages WHERE ou_id = " + j + " AND f_deleted = 0 AND f_read = 0", null);
        } catch (Exception e) {
            Utils.log(e, "Błąd sprawdzania nieprzeczytanych wiadomości: ");
            return false;
        } finally {
            this.dbHelper.close();
        }
        return true;
    }

    public synchronized boolean isChatMessageRead(Long l) {
        if (l == null) {
            return false;
        }
        try {
            try {
                return DatabaseUtils.longForQuery(this.dbHelper.getReadableDatabase(), new StringBuilder("SELECT f_read FROM chat_messages WHERE _id = ").append(l).toString(), null) == 1;
            } finally {
                this.dbHelper.close();
            }
        } catch (Exception e) {
            Utils.log(e, "Błąd sprawdzania czy wiadomość przeczytana: ");
            return false;
        }
    }

    public synchronized void setChatMessagesRead(long j) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_CHAT_MESSAGE_READ, (Integer) 1);
            this.dbHelper.getWritableDatabase().update(DB_TABLE_CHAT_MESSAGES, contentValues, "ou_id = " + j + " AND f_read = 0", null);
        } finally {
            this.dbHelper.close();
        }
    }

    public synchronized long saveChatMessage(ChatMessage chatMessage) {
        ContentValues contentValues;
        try {
            contentValues = new ContentValues();
            contentValues.put(COL_ID, chatMessage.getId());
            contentValues.put("ou_id", Long.valueOf(chatMessage.getOuId()));
            contentValues.put("bsis_id", chatMessage.getBsisId());
            contentValues.put(COL_CHAT_MESSAGE_BSIS_NAME, chatMessage.getBsisName());
            contentValues.put("aquired", Long.valueOf(chatMessage.getAquired().getTime()));
            contentValues.put("content", chatMessage.getContent());
            contentValues.put(COL_CHAT_MESSAGE_READ, Integer.valueOf(chatMessage.isRead() ? 1 : 0));
            contentValues.put("status", Integer.valueOf(chatMessage.getStatus().ordinal()));
            contentValues.put(COL_REMIZA_ID, chatMessage.getRemizaId());
            contentValues.put(COL_MODIFIED, Long.valueOf(chatMessage.getModified().getTime()));
            contentValues.put(COL_REC_VER_NO, Long.valueOf(chatMessage.getRecVerNo()));
            contentValues.put(COL_DELETED, Integer.valueOf(chatMessage.isDeleted() ? 1 : 0));
        } finally {
            this.dbHelper.close();
        }
        return this.dbHelper.getWritableDatabase().insertWithOnConflict(DB_TABLE_CHAT_MESSAGES, null, contentValues, 5);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static User getCurrentUser(SQLiteDatabase sQLiteDatabase) throws Throwable {
        Cursor cursorQuery;
        try {
            cursorQuery = sQLiteDatabase.query(DB_TABLE_USERS, new String[]{COL_ID, COL_USER_ORG_ID, COL_USER_ORG_NAME, COL_USER_CC_ORG_ID, "bsis_id", COL_USER_BSIS_KIND, COL_USER_BSIS_OU_ID, "bsis_name", COL_USER_BSIS_OU_NAME, COL_USER_BSIS_OU_LATITUDE, COL_USER_BSIS_OU_LONGITUDE, COL_USER_LOGIN, COL_USER_FIRST_NAME, COL_USER_LAST_NAME, COL_USER_PASSWORD_HASH, COL_USER_PERMISSION_LIST, COL_USER_AUTHORIZED, COL_USER_MOBILE_ACCESS, COL_USER_ORG_ADMIN, COL_USER_ORG_ENABLED, COL_USER_2FA_ENABLED, COL_USER_LOGGED_IN, COL_MODIFIED, COL_DELETED}, "f_logged_in = 1", null, null, null, null);
            try {
                cursorQuery.moveToFirst();
                if (cursorQuery.isAfterLast()) {
                    if (cursorQuery == null) {
                        return null;
                    }
                    cursorQuery.close();
                    return null;
                }
                User user = new User();
                user.setId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_ID)));
                user.setOrgId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_USER_ORG_ID)));
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_USER_CC_ORG_ID))) {
                    user.setCcOrgId(Long.valueOf(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_USER_CC_ORG_ID))));
                } else {
                    user.setCcOrgId(null);
                }
                user.setOrgName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_ORG_NAME)));
                user.setBsisId(cursorQuery.getLong(cursorQuery.getColumnIndex("bsis_id")));
                user.setBsisKind(BsisKind.fromNumber(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_BSIS_KIND))));
                user.setBsisOuId(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_ID)));
                user.setBsisName(cursorQuery.getString(cursorQuery.getColumnIndex("bsis_name")));
                user.setBsisOuName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_NAME)));
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LATITUDE))) {
                    user.setBsisOuLatitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LATITUDE))));
                } else {
                    user.setBsisOuLatitude(null);
                }
                if (!cursorQuery.isNull(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LONGITUDE))) {
                    user.setBsisOuLongitude(Double.valueOf(cursorQuery.getDouble(cursorQuery.getColumnIndex(COL_USER_BSIS_OU_LONGITUDE))));
                } else {
                    user.setBsisOuLongitude(null);
                }
                user.setLogin(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_LOGIN)));
                user.setFirstName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_FIRST_NAME)));
                user.setLastName(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_LAST_NAME)));
                user.setPasswordHash(cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_PASSWORD_HASH)));
                user.setAuthorized(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_AUTHORIZED)) == 1);
                user.setMobileAccess(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_MOBILE_ACCESS)) == 1);
                user.setOrgAdmin(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_ORG_ADMIN)) == 1);
                user.setOrgEnabled(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_ORG_ENABLED)) == 1);
                user.set2FaEnabled(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_2FA_ENABLED)) == 1);
                user.setLoggedIn(cursorQuery.getInt(cursorQuery.getColumnIndex(COL_USER_LOGGED_IN)) == 1);
                user.setModified(new Date(cursorQuery.getLong(cursorQuery.getColumnIndex(COL_MODIFIED))));
                boolean z = true;
                if (cursorQuery.getInt(cursorQuery.getColumnIndex(COL_DELETED)) != 1) {
                    z = false;
                }
                user.setDeleted(z);
                String string = cursorQuery.getString(cursorQuery.getColumnIndex(COL_USER_PERMISSION_LIST));
                if (!Utils.isStringNullOrEmpty(string)) {
                    ArrayList arrayList = new ArrayList();
                    for (String str : string.split(",")) {
                        arrayList.add(Integer.valueOf(Integer.parseInt(str)));
                    }
                    user.setPermissionList(arrayList);
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                return user;
            } catch (Throwable th) {
                th = th;
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            cursorQuery = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void saveUser(User user, SQLiteDatabase sQLiteDatabase) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_ID, Long.valueOf(user.getId()));
        contentValues.put(COL_USER_ORG_ID, Long.valueOf(user.getOrgId()));
        contentValues.put(COL_USER_CC_ORG_ID, user.getCcOrgId());
        contentValues.put(COL_USER_ORG_NAME, user.getOrgName());
        contentValues.put("bsis_id", Long.valueOf(user.getBsisId()));
        contentValues.put(COL_USER_BSIS_KIND, Integer.valueOf(user.getBsisKind().getNumber()));
        contentValues.put(COL_USER_BSIS_OU_ID, Long.valueOf(user.getBsisOuId()));
        contentValues.put("bsis_name", user.getBsisName());
        contentValues.put(COL_USER_BSIS_OU_NAME, user.getBsisOuName());
        contentValues.put(COL_USER_BSIS_OU_LATITUDE, user.getBsisOuLatitude());
        contentValues.put(COL_USER_BSIS_OU_LONGITUDE, user.getBsisOuLongitude());
        contentValues.put(COL_USER_LOGIN, user.getLogin());
        contentValues.put(COL_USER_FIRST_NAME, user.getFirstName());
        contentValues.put(COL_USER_LAST_NAME, user.getLastName());
        contentValues.put(COL_USER_PASSWORD_HASH, user.getPasswordHash());
        contentValues.put(COL_USER_AUTHORIZED, Integer.valueOf(user.getAuthorized() ? 1 : 0));
        contentValues.put(COL_USER_MOBILE_ACCESS, Integer.valueOf(user.getMobileAccess() ? 1 : 0));
        contentValues.put(COL_USER_ORG_ADMIN, Integer.valueOf(user.getOrgAdmin() ? 1 : 0));
        contentValues.put(COL_USER_ORG_ENABLED, Integer.valueOf(user.getOrgEnabled() ? 1 : 0));
        contentValues.put(COL_USER_2FA_ENABLED, Integer.valueOf(user.get2FaEnabled() ? 1 : 0));
        contentValues.put(COL_USER_LOGGED_IN, Integer.valueOf(user.getLoggedIn() ? 1 : 0));
        contentValues.put(COL_MODIFIED, Long.valueOf(user.getModified().getTime()));
        contentValues.put(COL_DELETED, Integer.valueOf(user.isDeleted() ? 1 : 0));
        String str = "";
        if (user.getPermissionList() != null && user.getPermissionList().size() > 0) {
            for (int i = 0; i < user.getPermissionList().size(); i++) {
                if (i > 0) {
                    str = str + ",";
                }
                str = str + user.getPermissionList().get(i);
            }
        }
        contentValues.put(COL_USER_PERMISSION_LIST, str);
        sQLiteDatabase.insertWithOnConflict(DB_TABLE_USERS, null, contentValues, 5);
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {
        private Context context;

        public DatabaseHelper(Context context, String str, SQLiteDatabase.CursorFactory cursorFactory, int i) {
            super(context, str, cursorFactory, i);
            this.context = context;
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase sQLiteDatabase) throws Throwable {
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_USERS);
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_ADM);
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_STATUSES);
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_CATALOG_VALUES);
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_ALARMS);
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_NOTES);
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_MEDIA);
            sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_CHAT_MESSAGES);
            insertAdm(sQLiteDatabase);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) throws Throwable {
            if (i == 1 && i2 >= 2) {
                sQLiteDatabase.execSQL("DROP TABLE IF EXISTS users");
                sQLiteDatabase.execSQL("DROP TABLE IF EXISTS statuses");
                sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_USERS);
                sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_STATUSES);
            }
            if (i <= 2 && i2 >= 3) {
                sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_MEDIA);
            }
            if (i <= 3 && i2 >= 4) {
                sQLiteDatabase.execSQL("DROP TABLE IF EXISTS media");
                sQLiteDatabase.execSQL("DROP TABLE IF EXISTS statuses");
                sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_MEDIA);
                sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_STATUSES);
            }
            if (i <= 4 && i2 >= 5) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN notified INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN confirmed INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN commanders INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN drivers INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN status INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("UPDATE alarms SET status = " + AlarmNotificationStatus.DECLINED.getNumber());
            }
            if (i <= 5 && i2 >= 6) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN sub_kind TEXT");
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN description TEXT");
            }
            if (i <= 6 && i2 >= 7) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN declined INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN f_logged_in INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("UPDATE users SET f_logged_in = 1");
            }
            if (i <= 7 && i2 >= 8) {
                sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN bsis_ou_latitude REAL");
                sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN bsis_ou_longitude REAL");
            }
            if (i <= 8 && i2 >= 9) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN first_aid INTEGER NOT NULL DEFAULT 0");
            }
            if (i <= 9 && i2 >= 10) {
                sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_CHAT_MESSAGES);
            }
            if (i <= 10 && i2 >= 11) {
                sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN f_org_admin INTEGER NOT NULL DEFAULT 0");
            }
            if (i <= 12 && i2 >= 13) {
                sQLiteDatabase.execSQL("ALTER TABLE media ADD COLUMN f_show_in_km_kp INTEGER NOT NULL DEFAULT 0");
            }
            if (i <= 13 && i2 >= 14) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN time_cost INTEGER");
            }
            if (i <= 14 && i2 >= 15) {
                sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN f_org_enabled INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("ALTER TABLE media ADD COLUMN alarm_id INTEGER");
            }
            if (i <= 15 && i2 >= 16) {
                sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN permission_list TEXT");
                User currentUser = DatabaseAdapter.getCurrentUser(sQLiteDatabase);
                sQLiteDatabase.execSQL("DROP TABLE IF EXISTS users");
                sQLiteDatabase.execSQL(DatabaseAdapter.DB_CREATE_USERS);
                if (currentUser != null) {
                    DatabaseAdapter.saveUser(currentUser, sQLiteDatabase);
                }
            }
            if (i <= 16 && i2 >= 17) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN drivers_cat_c INTEGER NOT NULL DEFAULT 0");
                sQLiteDatabase.execSQL("UPDATE alarms SET drivers_cat_c = drivers");
            }
            if (i <= 17 && i2 >= 18) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN dispatched_bsis_name TEXT");
            }
            if (i <= 18 && i2 >= 19) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN apartment TEXT");
            }
            if (i <= 19 && i2 >= 20) {
                Calendar calendar = Calendar.getInstance();
                calendar.add(5, -1);
                sQLiteDatabase.execSQL("UPDATE media SET f_cancelled = 1 WHERE aquire_time < " + calendar.getTimeInMillis());
            }
            if (i <= 20 && i2 >= 21) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN ou_name TEXT");
                sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN cc_org_id INTEGER");
            }
            if (i <= 21 && i2 >= 22) {
                sQLiteDatabase.execSQL("ALTER TABLE alarms ADD COLUMN loc_accuracy INTEGER NOT NULL DEFAULT 0");
            }
            if (i > 22 || i2 < 23) {
                return;
            }
            sQLiteDatabase.execSQL("ALTER TABLE users ADD COLUMN f_2fa_enabled INTEGER NOT NULL DEFAULT 0");
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Removed duplicated region for block: B:88:0x0053 A[EXC_TOP_SPLITTER, PHI: r0 r1 r2
          0x0053: PHI (r0v7 ??) = (r0v6 ??), (r0v11 ??) binds: [B:49:0x0083, B:21:0x0051] A[DONT_GENERATE, DONT_INLINE]
          0x0053: PHI (r1v5 java.io.InputStream) = (r1v4 java.io.InputStream), (r1v9 java.io.InputStream) binds: [B:49:0x0083, B:21:0x0051] A[DONT_GENERATE, DONT_INLINE]
          0x0053: PHI (r2v5 java.io.InputStreamReader) = (r2v4 java.io.InputStreamReader), (r2v10 java.io.InputStreamReader) binds: [B:49:0x0083, B:21:0x0051] A[DONT_GENERATE, DONT_INLINE], SYNTHETIC] */
        /* JADX WARN: Type inference failed for: r0v0 */
        /* JADX WARN: Type inference failed for: r0v1 */
        /* JADX WARN: Type inference failed for: r0v10 */
        /* JADX WARN: Type inference failed for: r0v11, types: [java.lang.String] */
        /* JADX WARN: Type inference failed for: r0v16 */
        /* JADX WARN: Type inference failed for: r0v17 */
        /* JADX WARN: Type inference failed for: r0v18 */
        /* JADX WARN: Type inference failed for: r0v19 */
        /* JADX WARN: Type inference failed for: r0v2, types: [java.io.BufferedReader] */
        /* JADX WARN: Type inference failed for: r0v20 */
        /* JADX WARN: Type inference failed for: r0v6, types: [java.io.BufferedReader] */
        /* JADX WARN: Type inference failed for: r0v7 */
        /* JADX WARN: Type inference failed for: r0v8 */
        /* JADX WARN: Type inference failed for: r0v9 */
        /* JADX WARN: Type inference failed for: r4v1, types: [java.lang.StringBuilder] */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        private void insertAdm(android.database.sqlite.SQLiteDatabase r7) throws java.lang.Throwable {
            /*
                r6 = this;
                r0 = 0
                android.content.Context r1 = r6.context     // Catch: java.lang.Throwable -> L65 java.lang.Exception -> L69
                android.content.res.AssetManager r1 = r1.getAssets()     // Catch: java.lang.Throwable -> L65 java.lang.Exception -> L69
                java.lang.String r2 = "adm.sql"
                java.io.InputStream r1 = r1.open(r2)     // Catch: java.lang.Throwable -> L65 java.lang.Exception -> L69
                java.io.InputStreamReader r2 = new java.io.InputStreamReader     // Catch: java.lang.Throwable -> L5f java.lang.Exception -> L62
                java.lang.String r3 = "UTF-8"
                r2.<init>(r1, r3)     // Catch: java.lang.Throwable -> L5f java.lang.Exception -> L62
                java.io.BufferedReader r3 = new java.io.BufferedReader     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L8b
                r3.<init>(r2)     // Catch: java.lang.Exception -> L5d java.lang.Throwable -> L8b
            L19:
                java.lang.String r0 = r3.readLine()     // Catch: java.lang.Throwable -> L57 java.lang.Exception -> L5a
                if (r0 == 0) goto L41
                java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> L3c java.lang.Throwable -> L57
                r4.<init>()     // Catch: java.lang.Exception -> L3c java.lang.Throwable -> L57
                java.lang.String r5 = "INSERT INTO adm VALUES("
                java.lang.StringBuilder r4 = r4.append(r5)     // Catch: java.lang.Exception -> L3c java.lang.Throwable -> L57
                java.lang.StringBuilder r0 = r4.append(r0)     // Catch: java.lang.Exception -> L3c java.lang.Throwable -> L57
                java.lang.String r4 = ",0);"
                java.lang.StringBuilder r0 = r0.append(r4)     // Catch: java.lang.Exception -> L3c java.lang.Throwable -> L57
                java.lang.String r0 = r0.toString()     // Catch: java.lang.Exception -> L3c java.lang.Throwable -> L57
                r7.execSQL(r0)     // Catch: java.lang.Exception -> L3c java.lang.Throwable -> L57
                goto L19
            L3c:
                r0 = move-exception
                pl.net.abakus.eremiza.framework.Utils.log(r0)     // Catch: java.lang.Throwable -> L57 java.lang.Exception -> L5a
                goto L19
            L41:
                r3.close()     // Catch: java.io.IOException -> L45
                goto L49
            L45:
                r7 = move-exception
                r7.printStackTrace()
            L49:
                r2.close()     // Catch: java.io.IOException -> L4d
                goto L51
            L4d:
                r7 = move-exception
                r7.printStackTrace()
            L51:
                if (r1 == 0) goto L8a
            L53:
                r1.close()     // Catch: java.io.IOException -> L86
                goto L8a
            L57:
                r7 = move-exception
                r0 = r3
                goto L8c
            L5a:
                r7 = move-exception
                r0 = r3
                goto L6c
            L5d:
                r7 = move-exception
                goto L6c
            L5f:
                r7 = move-exception
                r2 = r0
                goto L8c
            L62:
                r7 = move-exception
                r2 = r0
                goto L6c
            L65:
                r7 = move-exception
                r1 = r0
                r2 = r1
                goto L8c
            L69:
                r7 = move-exception
                r1 = r0
                r2 = r1
            L6c:
                pl.net.abakus.eremiza.framework.Utils.log(r7)     // Catch: java.lang.Throwable -> L8b
                if (r0 == 0) goto L79
                r0.close()     // Catch: java.io.IOException -> L75
                goto L79
            L75:
                r7 = move-exception
                r7.printStackTrace()
            L79:
                if (r2 == 0) goto L83
                r2.close()     // Catch: java.io.IOException -> L7f
                goto L83
            L7f:
                r7 = move-exception
                r7.printStackTrace()
            L83:
                if (r1 == 0) goto L8a
                goto L53
            L86:
                r7 = move-exception
                r7.printStackTrace()
            L8a:
                return
            L8b:
                r7 = move-exception
            L8c:
                if (r0 == 0) goto L96
                r0.close()     // Catch: java.io.IOException -> L92
                goto L96
            L92:
                r0 = move-exception
                r0.printStackTrace()
            L96:
                if (r2 == 0) goto La0
                r2.close()     // Catch: java.io.IOException -> L9c
                goto La0
            L9c:
                r0 = move-exception
                r0.printStackTrace()
            La0:
                if (r1 == 0) goto Laa
                r1.close()     // Catch: java.io.IOException -> La6
                goto Laa
            La6:
                r0 = move-exception
                r0.printStackTrace()
            Laa:
                throw r7
            */
            throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.framework.DatabaseAdapter.DatabaseHelper.insertAdm(android.database.sqlite.SQLiteDatabase):void");
        }
    }
}

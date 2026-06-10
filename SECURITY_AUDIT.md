# Security Audit — e-Remiza v7.3 (decompiled APK)

Audit date: 2026-06-10  
Scope: `pl.net.abakus.eremiza` application code, `AndroidManifest.xml`, resource files, `network_security_config.xml`

---

## CRITICAL

### 1. Hardcoded Registration / JWT-Signing Secret
**File:** `sources/pl/net/abakus/eremiza/framework/Constants.java:51`  
```java
public static final String REG_PASS = "xhK43BycuP8q5265qKvY";
```
This value is fed through `Utils.generateSHA()` and used as the HMAC-SHA256 key to sign JWT tokens (`Utils.createJwtHeader`). Anyone who decompiles the APK can forge valid JWT tokens and impersonate any user against the API.

**Fix applied:** replaced with a placeholder that must be loaded from a secure source at runtime (e.g. Android Keystore, server-provisioned config, or `BuildConfig` field injected at build time).

---

### 2. Hardcoded Google / Firebase API Keys
**File:** `resources/res/values/strings.xml:213-216`  
```xml
<string name="google_api_key">AIzaSyAj60XjcrkSy_KTxzysQOuHljaanGW9iic</string>
<string name="google_crash_reporting_api_key">AIzaSyAj60XjcrkSy_KTxzysQOuHljaanGW9iic</string>
<string name="gcm_defaultSenderId">69789016446</string>
<string name="google_app_id">1:69789016446:android:1820852bfa37d3ab</string>
```
These keys are baked into the APK and publicly extractable. While Firebase keys are normally client-side, the Google API key can be abused for quota theft or billing attacks if server-side restrictions are not configured.

**Recommendation:** rotate the key, apply HTTP-referrer / Android-app restrictions in the Google Cloud Console, and move the key out of VCS.

---

### 3. SQL Injection via String Concatenation
**File:** `sources/pl/net/abakus/eremiza/framework/DatabaseAdapter.java`

Multiple queries build WHERE clauses by concatenating user-controlled strings:

| Line | Method | Vulnerable expression |
|------|--------|-----------------------|
| 151 | `getUser(String str)` | `"LOWER(login) = '" + str.toLowerCase() + "'"` |
| 319 | `getAdmPath(Adm)` | `"teryt = '" + adm.getTeryt().substring(…) + "'"` |
| 421 | `getCatalogValueList(…, String str)` | `" AND code = '" + str + "'"` |

An attacker who controls the login input (e.g. via a crafted intent or proxied API response) can inject arbitrary SQL and read/modify the local database.

**Fix applied:** replaced concatenation with parameterized selection args (`?` placeholders) in the three methods above.

---

### 4. Hardcoded Emergency Phone Numbers
**File:** `sources/pl/net/abakus/eremiza/framework/Constants.java:12`  
```java
public static final String ALARM_PHONE_NUMBERS = "334888998,334848112,334888994";
```
Exposed in the APK — could be spoofed or socially-engineered.

**Recommendation:** fetch phone numbers from a server-side config behind authentication.

---

## HIGH

### 5. Cleartext HTTP for Google Maps Navigation Intent
**File:** `sources/pl/net/abakus/eremiza/framework/Operations.java:1113`  
```java
String str = "http://maps.google.com/maps?daddr=" + …
```
Sends coordinates over unencrypted HTTP. A network attacker can intercept/modify the destination.

**Fix applied:** changed to `https://`.

---

### 6. `android:allowBackup="true"`
**File:** `resources/AndroidManifest.xml:51`  
ADB backup extracts the app's private SQLite database, which contains password hashes, login tokens, and user PII.

**Fix applied:** set to `false`.

---

### 7. User-Installed CA Certificates Trusted for All Connections
**File:** `resources/res/xml/network_security_config.xml:12`  
```xml
<certificates src="user"/>
```
In the `<base-config>`, this trusts user-installed CAs for all HTTPS traffic, enabling trivial MITM via proxy tools (Burp, mitmproxy) on rooted or managed devices.

**Fix applied:** removed `<certificates src="user"/>` from `base-config`. Kept cleartext exception for the two internal development IPs.

---

## MEDIUM

### 8. Exported Broadcast Receivers Without Permission Guards
**File:** `resources/AndroidManifest.xml:106, 114`  
`StartAtBootBroadcastReceiver` and `PhoneStateBroadcastReceiver` are `exported="true"` without custom permissions — any app on the device can send intents to them.

**Recommendation:** add `android:permission` attributes or set `exported="false"` where possible.

---

### 9. Cleartext Traffic to Internal IPs
**File:** `resources/res/xml/network_security_config.xml:3-7`  
Cleartext HTTP is allowed to `10.20.20.104` and `192.168.88.10`. If these are development/testing servers, remove them from the release build.

---

### 10. Password Hash Stored in Local SQLite
**File:** `DatabaseAdapter.java:182`  
`COL_USER_PASSWORD_HASH` is persisted locally — combined with `allowBackup=true` (now fixed), this was extractable.

**Recommendation:** avoid storing password material on the client. Use short-lived tokens instead.

---

### 11. Error Log Upload Endpoint Hardcoded
**File:** `Constants.java:38`  
```java
public static final String LOG_SERVER_URL = "https://mapa.abakus.net.pl/rupload/term_err/up1.php";
```
Error logs may contain stack traces with sensitive data. The upload endpoint itself is fine (HTTPS), but ensure logs are sanitized before upload.

---

## LOW / INFORMATIONAL

### 12. Swallowed Exceptions
Throughout `DatabaseAdapter.java`, many `catch (Exception unused)` blocks silently return `null` or `false`, masking potential issues.

### 13. `requestLegacyExternalStorage="true"`
**File:** `AndroidManifest.xml:57` — scoped storage is bypassed, granting broad file-system access.

---

## Summary of Fixes in This PR

| # | Severity | Issue | Fix |
|---|----------|-------|-----|
| 1 | CRITICAL | Hardcoded `REG_PASS` | Replaced with `TODO: load from secure config` placeholder |
| 3 | CRITICAL | SQL injection in `DatabaseAdapter` | Parameterized queries (selection args) |
| 5 | HIGH | HTTP in Maps intent | Changed to `https://` |
| 6 | HIGH | `allowBackup="true"` | Set to `false` |
| 7 | HIGH | User CAs trusted | Removed `<certificates src="user"/>` |

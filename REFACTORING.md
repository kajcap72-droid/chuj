# Code Duplication Analysis & Refactoring

## Overview

Analysis of the decompiled e-Remiza Android application source code revealed significant code duplication across multiple fragments and activities. This refactoring extracts common patterns into shared utilities in `sources_eremiza/shared/`.

## Duplicated Patterns Found

### 1. Sync Message Listener Pattern (4 instances)
**Files:** `AlarmsFragment`, `NotificationsFragment`, `NotesFragment`, `ChatMessagesFragment`

All four fragments implement nearly identical `ISyncMessageReceivedListener` instances:
- Filter by `SyncKind`
- Post a `Runnable` to `handler`
- Find item index in list → remove → re-add if not deleted
- Fallback: reload entire list from database if incoming item is null

**Extracted to:** `SyncMessageListenerFactory`

---

### 2. List Item Index Search (4 instances)
**Files:** `AlarmsFragment.getAlarmIndex()`, `NotificationsFragment.getNotificationIndex()`, `NotesFragment.getNoteIndex()`, `ChatMessagesFragment.getChatMessageIndex()`

All four methods are identical:
```java
if (item == null || list == null) return -1;
for (int i = 0; i < list.size(); i++) {
    if (Utils.equals(list.get(i).getId(), item.getId())) return i;
}
return -1;
```

**Extracted to:** `ListItemIndexFinder.findIndex()`

---

### 3. Fragment Lifecycle Boilerplate (4 instances)
**Files:** `AlarmsFragment`, `NotificationsFragment`, `NotesFragment`, `ChatMessagesFragment`

Shared patterns:
- `static boolean showing` + `isShowing()`
- `Handler handler` initialization in `onCreate()`
- `buttonMore` setup
- Register sync listener in `onActivityCreated()`
- Unregister sync listener + dismiss dialog in `onDestroyView()`
- `loadFromArguments()` called in `onStart()`
- Callback clear in `onDetach()`

**Extracted to:** `BaseListFragment`

---

### 4. Upload Response Handler (2 instances)
**Files:** `LoginActivity.uploadResponse()`, `RegisterActivity.uploadResponse()`

Both have identical implementations:
- On success (200): delete file, show success toast
- On failure: show error toast with status code

**Extracted to:** `BaseUploadResponseHandler`

---

### 5. Change API Path Dialog (2 instances)
**Files:** `LoginActivity.changeApiPath()`, `RegisterActivity.changeApiPath()`

Both create the same themed dialog with an EditText, load current path from prefs, save on confirm.

**Extracted to:** `DialogUtils.showChangeApiPathDialog()`

---

### 6. Location Accuracy Warning Dialog (3+ instances)
**Files:** `AlarmsFragment.loadFromArguments()`, `NotificationsFragment.ButtonMapOnClickListener`, `NotificationsFragment.ButtonMapOnLongClickListener`

All show the same warning pattern:
```
"Współrzędna może nie wskazywać dokładnego miejsca zdarzenia. Jest przybliżona z dokładnością do: ..."
```

**Extracted to:** `DialogUtils.showLocationAccuracyWarning()`

---

### 7. Dialog Dismiss Pattern (6+ instances)
**Files:** All fragments and activities

Repeated inline:
```java
AlertDialog alertDialog = this.dialog;
if (alertDialog != null && alertDialog.isShowing()) {
    this.dialog.dismiss();
}
```

**Extracted to:** `DialogUtils.dismissSafely()`

---

### 8. BaseAdapter Boilerplate (2 instances)
**Files:** `MapNearestHydrantsActivity.HydrantPositionsAdapter`, `MapSisPositionActivity.SisPositionsAdapter`

Both implement identical null-safe `getCount()`, `getItem()`, `getItemId()`, and empty `onClick()`.

**Extracted to:** `BaseItemListAdapter<T>`

---

### 9. Load More Button Handler (4 instances)
**Files:** `AlarmsFragment`, `NotificationsFragment`, `NotesFragment`, `ChatMessagesFragment`

All follow the same pattern:
1. Check user null
2. Check connectivity
3. If online: show progress dialog + async task
4. If offline: load from DB, append, disable button if page incomplete

**Extracted to:** `LoadMoreHandler<T>`

---

## Shared Utilities Created

| File | Purpose |
|------|---------|
| `BaseListFragment.java` | Abstract base for all list fragments with common lifecycle |
| `ListItemIndexFinder.java` | Generic list search by ID |
| `SyncMessageListenerFactory.java` | Factory for sync message listeners |
| `BaseUploadResponseHandler.java` | Shared file upload response handling |
| `BaseItemListAdapter.java` | Generic null-safe BaseAdapter |
| `DialogUtils.java` | Shared dialog creation and dismissal |
| `LoadMoreHandler.java` | Shared "load more" pagination logic |

## Estimated Code Reduction

- **~300 lines** eliminated from duplicated sync message listener code
- **~60 lines** eliminated from duplicated index-finding methods
- **~100 lines** eliminated from duplicated fragment lifecycle code
- **~40 lines** eliminated from duplicated upload response handlers
- **~80 lines** eliminated from duplicated dialog patterns
- **~120 lines** eliminated from duplicated load-more patterns

**Total: ~700 lines of duplicated code consolidated into shared utilities**

## Migration Guide

To use these shared utilities, fragments should:

1. Extend `BaseListFragment` instead of `ListFragment`
2. Implement `ListItemIndexFinder.Identifiable` on model classes (`Alarm`, `Note`, `ChatMessage`)
3. Use `SyncMessageListenerFactory.create()` instead of inline anonymous classes
4. Use `LoadMoreHandler` for the buttonMore click listener
5. Use `DialogUtils.dismissSafely()` instead of inline null checks
6. Use `DialogUtils.showLocationAccuracyWarning()` for navigation dialogs
7. Use `BaseUploadResponseHandler` in LoginActivity/RegisterActivity
8. Extend `BaseItemListAdapter<T>` for map position adapters

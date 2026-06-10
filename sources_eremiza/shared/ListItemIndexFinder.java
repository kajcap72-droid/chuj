package pl.net.abakus.eremiza.shared;

import java.util.List;

import pl.net.abakus.eremiza.framework.Utils;

/**
 * Utility for finding items by ID in a list.
 *
 * Consolidates duplicated getAlarmIndex/getNotificationIndex/getNoteIndex/getChatMessageIndex
 * patterns found in:
 * - AlarmsFragment.getAlarmIndex()
 * - NotificationsFragment.getNotificationIndex()
 * - NotesFragment.getNoteIndex()
 * - ChatMessagesFragment.getChatMessageIndex()
 *
 * All four methods had identical logic:
 *   if (item == null || list == null) return -1;
 *   for (int i = 0; i < list.size(); i++) {
 *       if (Utils.equals(list.get(i).getId(), item.getId())) return i;
 *   }
 *   return -1;
 */
public class ListItemIndexFinder {

    /**
     * Interface that list items must implement to be searchable by ID.
     */
    public interface Identifiable {
        Object getId();
    }

    /**
     * Find the index of an item in a list by matching IDs.
     *
     * @param list the list to search
     * @param item the item whose ID to match
     * @param <T>  type implementing Identifiable
     * @return the index of the matching item, or -1 if not found
     */
    public static <T extends Identifiable> int findIndex(List<T> list, T item) {
        if (item == null || list == null) {
            return -1;
        }
        for (int i = 0; i < list.size(); i++) {
            if (Utils.equals(list.get(i).getId(), item.getId())) {
                return i;
            }
        }
        return -1;
    }
}

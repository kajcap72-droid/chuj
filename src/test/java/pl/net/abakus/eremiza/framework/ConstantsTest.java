package pl.net.abakus.eremiza.framework;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConstantsTest {

    @Test
    void jsonDateFormatIsCorrect() {
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Constants.JSON_DATE_FORMAT);
    }

    @Test
    void socketTimeoutIs30Seconds() {
        assertEquals(30000, Constants.SOCKET_TIMEOUT_MS);
    }

    @Test
    void maxLogFileSize() {
        assertEquals(5242880, Constants.MAX_LOG_FILE_SIZE);
    }

    @Test
    void gpxRecordingStates() {
        assertEquals(0, Constants.GPX_RECORDING_OFF);
        assertEquals(1, Constants.GPX_RECORDING_ON);
        assertEquals(2, Constants.GPX_RECORDING_OFF_CONTINUE);
    }

    @Test
    void locationReportingStates() {
        assertEquals(0, Constants.LOCATION_REPORTING_OFF);
        assertEquals(1, Constants.LOCATION_REPORTING_ON);
        assertEquals(2, Constants.LOCATION_REPORTING_STANDBY);
        assertEquals(3, Constants.LOCATION_REPORTING_ALARM);
    }

    @Test
    void notificationIds() {
        assertEquals(1, Constants.SERVICE_NOTIFICATION_ID);
        assertEquals(2, Constants.UPLOADING_NOTIFICATION_ID);
        assertEquals(3, Constants.ALARM_NOTIFICATION_ID);
        assertEquals(4, Constants.CC_ALARM_NOTIFICATION_ID);
        assertEquals(5, Constants.ALARM_STATUS_NOTIFICATION_ID);
        assertEquals(6, Constants.ADMIN_NOTIFICATION_ID);
        assertEquals(7, Constants.CHAT_NOTIFICATION_ID);
        assertEquals(8, Constants.NOTE_NOTIFICATION_ID);
    }

    @Test
    void userOptions() {
        assertEquals(1, Constants.USER_OPTION_MAP);
        assertEquals(2, Constants.USER_OPTION_NOTE);
        assertEquals(3, Constants.USER_OPTION_ALARM);
        assertEquals(4, Constants.USER_OPTION_CHAT_MESSAGE);
        assertEquals(5, Constants.USER_OPTION_NEW_USER);
        assertEquals(6, Constants.USER_OPTION_NOTIFICATION);
    }

    @Test
    void downloadCounts() {
        assertEquals(3, Constants.ALARM_DOWNLOAD_COUNT);
        assertEquals(10, Constants.MESSAGE_DOWNLOAD_COUNT);
        assertEquals(5, Constants.NOTIFICATION_DOWNLOAD_COUNT);
    }

    @Test
    void minimumIntervals() {
        assertEquals(1, Constants.MIN_GPS_INTERVAL);
        assertEquals(1, Constants.MIN_SIS_REFRESH_INTERVAL);
    }

    @Test
    void contentType() {
        assertEquals("image/jpeg", Constants.CONTENT_TYPE_IMAGE);
    }
}

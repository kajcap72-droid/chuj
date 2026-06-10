package pl.net.abakus.eremiza.model.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

class EnumTests {

    @Nested
    class NoteStatusTest {
        @Test
        void valuesExist() {
            assertEquals(4, NoteStatus.values().length);
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Nowa", NoteStatus.NEW.toString());
            assertEquals("Zmieniona", NoteStatus.CHANGED.toString());
            assertEquals("Wysłana", NoteStatus.SENT.toString());
            assertEquals("Błąd", NoteStatus.ERROR.toString());
        }

        @Test
        void valueOfWorks() {
            assertEquals(NoteStatus.NEW, NoteStatus.valueOf("NEW"));
            assertEquals(NoteStatus.SENT, NoteStatus.valueOf("SENT"));
        }
    }

    @Nested
    class StatusEventTest {
        @Test
        void valuesExist() {
            assertEquals(4, StatusEvent.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(2, StatusEvent.EVENT_2.getNumber());
            assertEquals(3, StatusEvent.EVENT_3.getNumber());
            assertEquals(4, StatusEvent.EVENT_4.getNumber());
            assertEquals(5, StatusEvent.EVENT_5.getNumber());
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Wyjazd", StatusEvent.EVENT_2.toString());
            assertEquals("Przybycie na miejsce", StatusEvent.EVENT_3.toString());
            assertEquals("Koniec działań", StatusEvent.EVENT_4.toString());
            assertEquals("Powrót do bazy", StatusEvent.EVENT_5.toString());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(StatusEvent.EVENT_2, StatusEvent.fromNumber(2));
            assertEquals(StatusEvent.EVENT_5, StatusEvent.fromNumber(5));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(StatusEvent.fromNumber(0));
            assertNull(StatusEvent.fromNumber(99));
        }
    }

    @Nested
    class StatusStateTest {
        @Test
        void valuesExist() {
            assertEquals(4, StatusState.values().length);
            assertNotNull(StatusState.NEW);
            assertNotNull(StatusState.SET);
            assertNotNull(StatusState.ERROR);
            assertNotNull(StatusState.PENDING);
        }
    }

    @Nested
    class AlarmKindTest {
        @Test
        void valuesExist() {
            assertEquals(4, AlarmKind.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(0, AlarmKind.MOBILE.getNumber());
            assertEquals(1, AlarmKind.SWD.getNumber());
            assertEquals(2, AlarmKind.TGB.getNumber());
            assertEquals(3, AlarmKind.COMBAT_TEST.getNumber());
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Aplikacja mobilna", AlarmKind.MOBILE.toString());
            assertEquals("SWD-ST", AlarmKind.SWD.toString());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(AlarmKind.MOBILE, AlarmKind.fromNumber(0));
            assertEquals(AlarmKind.COMBAT_TEST, AlarmKind.fromNumber(3));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(AlarmKind.fromNumber(99));
        }
    }

    @Nested
    class AlarmNotificationStatusTest {
        @Test
        void valuesExist() {
            assertEquals(4, AlarmNotificationStatus.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(0, AlarmNotificationStatus.NOTIFIED.getNumber());
            assertEquals(1, AlarmNotificationStatus.CONFIRMED.getNumber());
            assertEquals(2, AlarmNotificationStatus.DECLINED.getNumber());
            assertEquals(3, AlarmNotificationStatus.DELIVERED.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(AlarmNotificationStatus.NOTIFIED, AlarmNotificationStatus.fromNumber(0));
            assertEquals(AlarmNotificationStatus.DELIVERED, AlarmNotificationStatus.fromNumber(3));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(AlarmNotificationStatus.fromNumber(99));
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Brak", AlarmNotificationStatus.NOTIFIED.toString());
            assertEquals("Potwierdzony", AlarmNotificationStatus.CONFIRMED.toString());
        }
    }

    @Nested
    class LocationAccuracyTest {
        @Test
        void valuesExist() {
            assertEquals(13, LocationAccuracy.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(0, LocationAccuracy.UNKNOWN.getNumber());
            assertEquals(6, LocationAccuracy.STREET.getNumber());
            assertEquals(12, LocationAccuracy.ADDRESS_POINT_SIWCPR.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(LocationAccuracy.UNKNOWN, LocationAccuracy.fromNumber(0));
            assertEquals(LocationAccuracy.STREET, LocationAccuracy.fromNumber(6));
            assertEquals(LocationAccuracy.MANUAL, LocationAccuracy.fromNumber(10));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(LocationAccuracy.fromNumber(99));
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Nieznana", LocationAccuracy.UNKNOWN.toString());
            assertEquals("Ulica", LocationAccuracy.STREET.toString());
        }
    }

    @Nested
    class BsisKindTest {
        @Test
        void valuesExist() {
            assertEquals(3, BsisKind.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(1, BsisKind.PERSON.getNumber());
            assertEquals(2, BsisKind.VEHICLE.getNumber());
            assertEquals(3, BsisKind.EQUIPMENT.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(BsisKind.PERSON, BsisKind.fromNumber(1));
            assertEquals(BsisKind.VEHICLE, BsisKind.fromNumber(2));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(BsisKind.fromNumber(0));
            assertNull(BsisKind.fromNumber(99));
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Osoba", BsisKind.PERSON.toString());
            assertEquals("Pojazd", BsisKind.VEHICLE.toString());
        }
    }

    @Nested
    class AdmLevelTest {
        @Test
        void valuesExist() {
            assertEquals(3, AdmLevel.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(2, AdmLevel.VOIVODESHIP.getNumber());
            assertEquals(4, AdmLevel.DISTRICT.getNumber());
            assertEquals(5, AdmLevel.MUNICIPALITY.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(AdmLevel.VOIVODESHIP, AdmLevel.fromNumber(2));
            assertEquals(AdmLevel.DISTRICT, AdmLevel.fromNumber(4));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(AdmLevel.fromNumber(0));
            assertNull(AdmLevel.fromNumber(99));
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Województwo", AdmLevel.VOIVODESHIP.toString());
        }
    }

    @Nested
    class AlarmingMethodTest {
        @Test
        void valuesExist() {
            assertEquals(3, AlarmingMethod.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(0, AlarmingMethod.NONE.getNumber());
            assertEquals(1, AlarmingMethod.MOBILE_APPLICATION.getNumber());
            assertEquals(2, AlarmingMethod.PHONE_CONNECTION.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(AlarmingMethod.NONE, AlarmingMethod.fromNumber(0));
            assertEquals(AlarmingMethod.MOBILE_APPLICATION, AlarmingMethod.fromNumber(1));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(AlarmingMethod.fromNumber(99));
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Brak", AlarmingMethod.NONE.toString());
        }
    }

    @Nested
    class SyncKindTest {
        @Test
        void valuesExist() {
            assertEquals(6, SyncKind.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(0, SyncKind.ALARM.getNumber());
            assertEquals(1, SyncKind.NOTE.getNumber());
            assertEquals(3, SyncKind.CHAT_MESSAGE.getNumber());
            assertEquals(5, SyncKind.NEW_USER.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(SyncKind.ALARM, SyncKind.fromNumber(0));
            assertEquals(SyncKind.NEW_USER, SyncKind.fromNumber(5));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(SyncKind.fromNumber(99));
        }
    }

    @Nested
    class AlarmCallStatusTest {
        @Test
        void valuesExist() {
            assertEquals(4, AlarmCallStatus.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(0, AlarmCallStatus.RINGING.getNumber());
            assertEquals(1, AlarmCallStatus.ANSWERED.getNumber());
            assertEquals(2, AlarmCallStatus.REJECTED.getNumber());
            assertEquals(3, AlarmCallStatus.MISSED.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(AlarmCallStatus.RINGING, AlarmCallStatus.fromNumber(0));
            assertEquals(AlarmCallStatus.MISSED, AlarmCallStatus.fromNumber(3));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(AlarmCallStatus.fromNumber(99));
        }
    }

    @Nested
    class CatalogKindTest {
        @Test
        void valuesExist() {
            assertEquals(3, CatalogKind.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(0, CatalogKind.INCIDENT_KIND.getNumber());
            assertEquals(1, CatalogKind.INCIDENT_SUB_KIND.getNumber());
            assertEquals(2, CatalogKind.CHAT_MESSAGE_TEMPLATE.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(CatalogKind.INCIDENT_KIND, CatalogKind.fromNumber(0));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(CatalogKind.fromNumber(99));
        }
    }

    @Nested
    class HydrantKindsTest {
        @Test
        void valuesExist() {
            assertEquals(4, HydrantKinds.values().length);
        }

        @Test
        void toStringReturnsDescription() {
            assertEquals("Naziemny", HydrantKinds.PILLAR.toString());
            assertEquals("Podziemny", HydrantKinds.UNDERGROUND.toString());
            assertEquals("Naścienny", HydrantKinds.WALL.toString());
            assertEquals("Inny", HydrantKinds.OTHER.toString());
        }

        @Test
        void fromStringReturnsCorrectEnum() {
            assertEquals(HydrantKinds.PILLAR, HydrantKinds.fromString("Naziemny"));
            assertEquals(HydrantKinds.UNDERGROUND, HydrantKinds.fromString("Podziemny"));
        }

        @Test
        void fromStringIsCaseInsensitive() {
            assertEquals(HydrantKinds.PILLAR, HydrantKinds.fromString("naziemny"));
            assertEquals(HydrantKinds.PILLAR, HydrantKinds.fromString("NAZIEMNY"));
        }

        @Test
        void fromStringReturnsOtherForUnknown() {
            assertEquals(HydrantKinds.OTHER, HydrantKinds.fromString("unknown"));
        }

        @Test
        void fromStringReturnsOtherForNull() {
            assertEquals(HydrantKinds.OTHER, HydrantKinds.fromString(null));
        }
    }

    @Nested
    class PermissionTest {
        @Test
        void valuesExist() {
            assertEquals(7, Permission.values().length);
        }

        @Test
        void getNumberReturnsCorrectValues() {
            assertEquals(5002, Permission.ALARM_REPORT.getNumber());
            assertEquals(5011, Permission.ALARM_ADD_ALARM.getNumber());
            assertEquals(5012, Permission.ALARM_ADD_TEST.getNumber());
            assertEquals(4022, Permission.SHOW_DESCRIPTION.getNumber());
            assertEquals(7011, Permission.GALLERY_ADD.getNumber());
        }

        @Test
        void fromNumberReturnsCorrectEnum() {
            assertEquals(Permission.ALARM_REPORT, Permission.fromNumber(5002));
            assertEquals(Permission.GALLERY_ADD, Permission.fromNumber(7011));
        }

        @Test
        void fromNumberReturnsNullForUnknown() {
            assertNull(Permission.fromNumber(0));
            assertNull(Permission.fromNumber(9999));
        }
    }
}

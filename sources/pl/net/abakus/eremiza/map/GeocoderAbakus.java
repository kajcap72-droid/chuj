package pl.net.abakus.eremiza.map;

import android.location.Address;
import com.codebutchery.androidgpx.data.GPXBasePoint;
import com.google.firebase.messaging.Constants;
import java.io.IOException;
import java.io.StringReader;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.HydrantDescription;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.enums.HydrantKinds;

/* JADX INFO: loaded from: classes2.dex */
public class GeocoderAbakus {
    private static final String ABAKUS_SERVICE_URL = "https://mapa.abakus.net.pl/";
    private static final String DEGEOCODE_URL_FORMAT = "%sgeoapi/revgeocode?ounr=%s&ctx=eRemiza&lat=%f&lon=%f&distance=%d";
    private static final String GEOCODE_URL_FORMAT = "%sgeoapi/geocode?ounr=%s&ctx=eRemiza&state=%s&district=%s&commune=%s&city=%s&street=%s&number=%s";
    private static final String NEAREST_HYDRANTS_URL_FORMAT = "%sgeoapi/nearesthydrant?ounr=%s&ctx=eRemiza&inpLat=%f&inpLon=%f&inpSrid=4326&inpDist=%d&inpLimit=%d";
    private static final String QUICKEST_ROUTE_URL_FORMAT = "%sgeoapi/quickestroute?ounr=%s&ctx=eRemiza&start_lat=%f&start_lon=%f&stop_lat=%f&stop_lon=%f&epsg=4326&way=0";
    private Locale locale;
    private long ouId;
    private String serviceUrl;

    public GeocoderAbakus(User user) {
        init(user, Locale.ENGLISH);
    }

    public GeocoderAbakus(User user, Locale locale) {
        init(user, locale);
    }

    private void init(User user, Locale locale) {
        this.ouId = user != null ? user.getBsisOuId() : 0L;
        this.locale = locale;
        setService(ABAKUS_SERVICE_URL);
    }

    public void setService(String str) {
        this.serviceUrl = str;
    }

    public List<Address> getFromLocation(double d, double d2, int i) throws IOException {
        String str = String.format(this.locale, DEGEOCODE_URL_FORMAT, this.serviceUrl, Long.valueOf(this.ouId), Double.valueOf(d), Double.valueOf(d2), Integer.valueOf(i));
        String strRequestStringFromUrl = requestStringFromUrl(str);
        if (strRequestStringFromUrl == null) {
            throw new IOException("Błędna odpowiedź dla żądania: " + str);
        }
        try {
            return buildAddressList(loadXMLFromString(strRequestStringFromUrl), "revgeocode");
        } catch (Exception e) {
            throw new IOException("Błąd parsowania degeokodowania (URL: " + str + "): " + e);
        }
    }

    public List<Address> getFromLocationName(String str, String str2, String str3, String str4, String str5, String str6) throws IOException {
        String str7 = String.format(this.locale, GEOCODE_URL_FORMAT, this.serviceUrl, Long.valueOf(this.ouId), str, str2, str3, str4, str5, str6);
        String strRequestStringFromUrl = requestStringFromUrl(str7);
        if (strRequestStringFromUrl == null) {
            throw new IOException("Błędna odpowiedź dla żądania: " + str7);
        }
        try {
            return buildAddressList(loadXMLFromString(strRequestStringFromUrl), "geocode");
        } catch (Exception e) {
            throw new IOException("Błąd parsowania geokodowania (URL: " + str7 + "): " + e);
        }
    }

    public ArrayList<HydrantDescription> getNearestHydrants(double d, double d2, int i, int i2) throws IOException {
        String str = String.format(this.locale, NEAREST_HYDRANTS_URL_FORMAT, this.serviceUrl, Long.valueOf(this.ouId), Double.valueOf(d), Double.valueOf(d2), Integer.valueOf(i), Integer.valueOf(i2));
        String strRequestStringFromUrl = requestStringFromUrl(str);
        if (strRequestStringFromUrl == null) {
            throw new IOException("Błędna odpowiedź dla żądania: " + str);
        }
        try {
            return buildHydrantList(loadXMLFromString(strRequestStringFromUrl));
        } catch (Exception e) {
            throw new IOException("Błąd parsowania hydrantów (URL: " + str + "): " + e);
        }
    }

    public Long getTimeCost(double d, double d2, double d3, double d4) throws IOException {
        NodeList elementsByTagName;
        String str = String.format(this.locale, QUICKEST_ROUTE_URL_FORMAT, this.serviceUrl, Long.valueOf(this.ouId), Double.valueOf(d), Double.valueOf(d2), Double.valueOf(d3), Double.valueOf(d4));
        String strRequestStringFromUrl = requestStringFromUrl(str);
        if (strRequestStringFromUrl == null) {
            throw new IOException("Błędna odpowiedź dla żądania: " + str);
        }
        try {
            Element documentElement = loadXMLFromString(strRequestStringFromUrl).getDocumentElement();
            NodeList elementsByTagName2 = documentElement.getElementsByTagName(Constants.IPC_BUNDLE_KEY_SEND_ERROR);
            if (elementsByTagName2 != null && elementsByTagName2.getLength() > 0) {
                if (Utils.isStringNullOrEmpty(elementsByTagName2.item(0).getTextContent())) {
                    throw new IOException("Błąd wyszukiwania czasu dojazdu");
                }
                throw new IOException(elementsByTagName2.item(0).getTextContent().replace("ERROR:", "").trim());
            }
            NodeList elementsByTagName3 = documentElement.getElementsByTagName("quickestRoute");
            if (elementsByTagName3 == null || elementsByTagName3.getLength() <= 0 || (elementsByTagName = ((Element) elementsByTagName3.item(0)).getElementsByTagName("row")) == null || elementsByTagName.getLength() <= 0) {
                return null;
            }
            String nodeText = getNodeText((Element) elementsByTagName.item(0), DatabaseAdapter.COL_ALARM_TIME_COST);
            if (Utils.isStringNullOrEmpty(nodeText)) {
                return null;
            }
            return Long.valueOf(Math.round(Double.parseDouble(nodeText) * 3600.0d));
        } catch (Exception e) {
            throw new IOException("Błąd parsowania czasu dojazdu (URL: " + str + "): " + e);
        }
    }

    private Document loadXMLFromString(String str) throws ParserConfigurationException, SAXException, IOException {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(str)));
    }

    private List<Address> buildAddressList(Document document, String str) throws IOException {
        NodeList elementsByTagName;
        ArrayList arrayList = new ArrayList();
        Element documentElement = document.getDocumentElement();
        NodeList elementsByTagName2 = documentElement.getElementsByTagName(Constants.IPC_BUNDLE_KEY_SEND_ERROR);
        if (elementsByTagName2 != null && elementsByTagName2.getLength() > 0) {
            if (Utils.isStringNullOrEmpty(elementsByTagName2.item(0).getTextContent())) {
                throw new IOException("Błąd wyszukiwania adresu");
            }
            throw new IOException(elementsByTagName2.item(0).getTextContent().replace("ERROR:", "").trim());
        }
        NodeList elementsByTagName3 = documentElement.getElementsByTagName(str);
        if (elementsByTagName3 != null && elementsByTagName3.getLength() > 0 && (elementsByTagName = ((Element) elementsByTagName3.item(0)).getElementsByTagName("row")) != null && elementsByTagName.getLength() > 0) {
            for (int i = 0; i < elementsByTagName.getLength(); i++) {
                Address address = new Address(this.locale);
                fillAddress((Element) elementsByTagName.item(i), address);
                arrayList.add(address);
            }
        }
        return arrayList;
    }

    private ArrayList<HydrantDescription> buildHydrantList(Document document) throws IOException {
        NodeList elementsByTagName;
        ArrayList<HydrantDescription> arrayList = new ArrayList<>();
        Element documentElement = document.getDocumentElement();
        NodeList elementsByTagName2 = documentElement.getElementsByTagName(Constants.IPC_BUNDLE_KEY_SEND_ERROR);
        if (elementsByTagName2 != null && elementsByTagName2.getLength() > 0) {
            if (Utils.isStringNullOrEmpty(elementsByTagName2.item(0).getTextContent())) {
                throw new IOException("Błąd wyszukiwania hydrantów");
            }
            throw new IOException(elementsByTagName2.item(0).getTextContent().replace("ERROR:", "").trim());
        }
        NodeList elementsByTagName3 = documentElement.getElementsByTagName("nearestHydrant");
        if (elementsByTagName3 != null && elementsByTagName3.getLength() > 0 && (elementsByTagName = ((Element) elementsByTagName3.item(0)).getElementsByTagName("row")) != null && elementsByTagName.getLength() > 0) {
            for (int i = 0; i < elementsByTagName.getLength(); i++) {
                HydrantDescription hydrantDescription = new HydrantDescription();
                fillHydrantDescription((Element) elementsByTagName.item(i), hydrantDescription);
                arrayList.add(hydrantDescription);
            }
        }
        return arrayList;
    }

    private void fillAddress(Element element, Address address) {
        String nodeText = getNodeText(element, "country");
        if (!Utils.isStringNullOrEmpty(nodeText)) {
            if (nodeText.length() == 2 || nodeText.length() == 3) {
                address.setCountryCode(nodeText);
                address.setCountryName(("PL".equals(nodeText.trim().toUpperCase(this.locale)) || "POL".equals(nodeText.trim().toUpperCase(this.locale))) ? "Polska" : null);
            } else {
                address.setCountryName(nodeText);
                address.setCountryCode(("POLSKA".equals(nodeText.trim().toUpperCase(this.locale)) || "POLAND".equals(nodeText.trim().toUpperCase(this.locale))) ? "PL" : null);
            }
        }
        address.setFeatureName(getNodeText(element, "terc"));
        address.setAdminArea(getNodeText(element, "voivodship"));
        address.setSubAdminArea(getNodeText(element, "district"));
        address.setLocality(getNodeText(element, "borough"));
        address.setSubLocality(getNodeText(element, "city"));
        address.setPostalCode(getNodeText(element, "postcode"));
        address.setThoroughfare(getNodeText(element, DatabaseAdapter.COL_ALARM_STREET));
        address.setPremises(getNodeText(element, "housenumber"));
        String nodeText2 = getNodeText(element, "latitude");
        String nodeText3 = getNodeText(element, "longitude");
        if (!Utils.isStringNullOrEmpty(nodeText2) && !Utils.isStringNullOrEmpty(nodeText3)) {
            try {
                address.setLatitude(NumberFormat.getInstance(this.locale).parse(nodeText2).doubleValue());
                address.setLongitude(NumberFormat.getInstance(this.locale).parse(nodeText3).doubleValue());
            } catch (Exception e) {
                address.clearLatitude();
                address.clearLongitude();
                Utils.log(e, "Błąd parsowania współrzędnych adresu: ");
            }
        }
        String str = "";
        int i = 0;
        if (address.getThoroughfare() != null) {
            address.setAddressLine(0, address.getThoroughfare() + (address.getPremises() != null ? " " + address.getPremises() : ""));
            i = 1;
        }
        if (address.getPostalCode() != null) {
            address.setAddressLine(i, address.getPostalCode());
            i++;
        }
        if (address.getSubLocality() != null) {
            int i2 = i + 1;
            StringBuilder sbAppend = new StringBuilder().append(address.getSubLocality());
            if (address.getPremises() != null && address.getThoroughfare() == null) {
                str = " " + address.getPremises();
            }
            address.setAddressLine(i, sbAppend.append(str).toString());
            i = i2;
        }
        if (address.getLocality() != null && !address.getLocality().equals(address.getSubLocality())) {
            address.setAddressLine(i, address.getLocality());
            i++;
        }
        if (address.getSubAdminArea() == null || address.getSubAdminArea().equals(address.getLocality())) {
            return;
        }
        address.setAddressLine(i, address.getSubAdminArea());
    }

    private void fillHydrantDescription(Element element, HydrantDescription hydrantDescription) {
        hydrantDescription.setPosition(getNodeText(element, "position"));
        try {
            hydrantDescription.setDirection(Integer.valueOf(getNodeText(element, "direction")));
        } catch (NumberFormatException e) {
            Utils.log(e, "Błąd parsowania kierunku hydrantu: ");
        }
        try {
            hydrantDescription.setDistance(Integer.valueOf(getNodeText(element, "distance")));
        } catch (NumberFormatException e2) {
            Utils.log(e2, "Błąd parsowania odległości hydrantu: ");
        }
        try {
            hydrantDescription.setDiameter(Integer.valueOf(getNodeText(element, "diameter")));
        } catch (NumberFormatException e3) {
            Utils.log(e3, "Błąd parsowania średnicy hydrantu: ");
        }
        try {
            hydrantDescription.setKind(HydrantKinds.fromString(getNodeText(element, "type")));
        } catch (Exception e) {
            Utils.log(e, "Nieznany typ hydrantu, ustawiono OTHER: ");
            hydrantDescription.setKind(HydrantKinds.OTHER);
        }
        try {
            hydrantDescription.setLatitude(Double.valueOf(NumberFormat.getInstance(this.locale).parse(getNodeText(element, GPXBasePoint.XML.ATTR_LAT)).doubleValue()));
            hydrantDescription.setLongitude(Double.valueOf(NumberFormat.getInstance(this.locale).parse(getNodeText(element, GPXBasePoint.XML.ATTR_LON)).doubleValue()));
        } catch (Exception e4) {
            Utils.log(e4, "Błąd parsowania współrzędnych hydrantu: ");
        }
    }

    private String getNodeText(Element element, String str) {
        NodeList elementsByTagName = element.getElementsByTagName(str);
        if (elementsByTagName == null || elementsByTagName.getLength() <= 0) {
            return null;
        }
        return elementsByTagName.item(0).getTextContent();
    }

    private String requestStringFromUrl(String str) {
        HttpConnection httpConnection = new HttpConnection();
        try {
            httpConnection.open(str, HttpConnection.RequestMethod.GET, 60000);
            return httpConnection.execute() ? httpConnection.getResponse() : null;
        } catch (Exception e) {
            Utils.log(e);
            return null;
        } finally {
            httpConnection.close();
        }
    }
}

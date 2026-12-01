package citybuild.util;

import citybuild.models.Location;

public class DistanceUtils {
    private static final int EarthRadius = 6371000;
    public static double haversine(Location first, Location second) {
        double latRadian1 = Math.toRadians(first.getLatitude());
        double latRadian2 = Math.toRadians(second.getLatitude());
        double lonRadian1 = Math.toRadians(first.getLongitude());
        double lonRadian2 = Math.toRadians(second.getLongitude());
        double latDiff =  latRadian2 - latRadian1;
        double lonDiff = lonRadian2 - lonRadian1;
        double a = Math.pow(Math.sin(latDiff / 2),2) + Math.cos(latRadian1) * Math.cos(latRadian2) *
                Math.pow(Math.sin(lonDiff / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EarthRadius * c;
    }
}

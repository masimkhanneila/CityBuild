package citybuild.util;

import citybuild.models.Location;

public class DistanceTest {
    public static void main(String[] args) {
        Location l2 = new Location(43.2499, 76.8897);
        Location l1 = new Location(43.2389, 76.8897);
        double r = DistanceUtils.haversine(l1, l2);
        System.out.println(r);
    }
}

package citybuild.algorithms;

import citybuild.models.Facility;
import citybuild.models.Location;

import java.util.List;

import static citybuild.util.DistanceUtils.haversine;

public class Greedy {
    public static Location findCenter(List<Facility> cluster){
        double sumLat = 0;
        double sumLon = 0;
        for(Facility c : cluster){
            sumLat += c.getLocation().getLatitude();
            sumLon += c.getLocation().getLongitude();
        }
        double avgLat = sumLat/cluster.size();
        double avgLon = sumLon/cluster.size();
        return new Location(avgLat,avgLon);
    }
    public static Location findBestLocation(List<Location> candidadtes,List<Facility> underserved,double maxDistance){
        Location bestLocation = null;
        double maxCovarage = 0;
        for(Location c : candidadtes){
            int cnt = 0;
            for(Facility u : underserved){
                double d = haversine(c,u.getLocation());
                if(d<=maxDistance){
                    cnt++;
                }
            }
            if(cnt>maxCovarage){
                maxCovarage = cnt;
                bestLocation = c;
            }
        }
        return bestLocation;
    }
}

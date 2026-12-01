package citybuild.service;

import citybuild.algorithms.Greedy;
import citybuild.algorithms.UnionFind;
import citybuild.models.Facility;
import citybuild.models.Location;
import citybuild.util.DistanceUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {
    public List<Facility> findUnderserved(List<Facility> buildings, List<Facility> facilities, double maxDistance){
        List<Facility> underServed = new ArrayList<>();
        for(Facility b : buildings){
            boolean served =  false;
            for(Facility f : facilities){
                double distance = DistanceUtils.haversine(f.getLocation(), b.getLocation());
                if(distance<=maxDistance){
                    served = true;
                    break;
                }
            }
            if(!served){
                underServed.add(b);
            }
        }
        return underServed;
    }
    public Map<Integer, List<Facility>> clusterBuildings(List<Facility> buildings, double clusterDistance){
        UnionFind  uf = new UnionFind(buildings.size());

        for(int i = 0; i < buildings.size(); i++){
            for(int j = i+1; j < buildings.size(); j++){
                double distance = DistanceUtils.haversine(buildings.get(i).getLocation(), buildings.get(j).getLocation());
                if(distance<=clusterDistance){
                    uf.union(i,j);
                }
            }
        }
        HashMap<Integer, List<Facility>> map = new HashMap<>();
        for(int i = 0; i < buildings.size(); i++){
            int root =  uf.find(i);
            if(!map.containsKey(root)){
                map.put(root, new ArrayList<>());
            }
            map.get(root).add(buildings.get(i));
        }
        return map;
    }
    public Location recommendation(List<Facility> buildings, List<Facility> facilities
    , double maxDistance,double clusterDistance){
        List<Facility> lF = findUnderserved(buildings, facilities, maxDistance);
        if(lF.isEmpty()){
            return null;
        }
        Map<Integer, List<Facility>> map = clusterBuildings(lF,clusterDistance);
        List<Location> candidates =  new ArrayList<>();
        for(List<Facility> l : map.values()){
            Location center = Greedy.findCenter(l);
            candidates.add(center);
        }
        return Greedy.findBestLocation(candidates,lF,maxDistance);
    }
    public double calculateDemand(List<Facility> buildings, List<Facility> facilities, double maxDistance){
        if(buildings.isEmpty()){
            return 0;
        }
        List<Facility> lF = findUnderserved(buildings, facilities, maxDistance);
        double result = ((double)lF.size()/(double)buildings.size())*100;
        return result;
    }
    public String recomendedFacility(List<Facility> buildings, Map<String, List<Facility>> facilities, double maxDistance){
        String bestCategory = "";
        double bestDemand = 0;
        for(Map.Entry<String, List<Facility>> entry : facilities.entrySet()){
            String category = entry.getKey();
            List<Facility> lF = entry.getValue();
            double d = calculateDemand(buildings, lF, maxDistance);
            if(d>bestDemand){
                bestDemand = d;
                bestCategory = category;
            }
        }
        return bestCategory;
    }
}

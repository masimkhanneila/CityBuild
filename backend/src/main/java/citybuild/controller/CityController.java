package citybuild.controller;
import citybuild.models.Facility;
import citybuild.models.Location;
import citybuild.service.OverpassService;
import citybuild.service.RecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")

public class CityController {
    private final OverpassService opService;
    private final RecommendationService rService;
    public CityController(OverpassService opService, RecommendationService rService) {
        this.opService = opService;
        this.rService = rService;
    }

    @GetMapping("/health")
    public String health(){
        return "CityBuild is running";
    }

    @GetMapping("/schools")
    public List<Facility> getSchools(@RequestParam(name = "latitude") double latitude,
                                     @RequestParam(name = "longitude") double longitude,
                                     @RequestParam(name = "radius") int radius){
        List<Facility> resultSchools = opService.getFacilities("amenity","school",radius,latitude,longitude);
        return resultSchools;
    }
    @GetMapping("/kindergartens")
    public List<Facility> getKindergartens(@RequestParam(name = "latitude") double latitude,
                                           @RequestParam(name = "longitude") double longitude,
                                           @RequestParam(name = "radius") int radius){
        List<Facility> resultKindergartens = opService.getFacilities("amenity","kindergarten",radius,latitude,longitude);
        return resultKindergartens;
    }
    @GetMapping("/hospitals")
    public List<Facility> getHospitals(@RequestParam(name = "latitude") double latitude,
                                           @RequestParam(name = "longitude") double longitude,
                                           @RequestParam(name = "radius") int radius){
        List<Facility> resultHospitals = opService.getFacilities("amenity","hospital",radius,latitude,longitude);
        return resultHospitals;
    }
    @GetMapping("/pharmacies")
    public List<Facility> getPharmacies(@RequestParam(name = "latitude") double latitude,
                                           @RequestParam(name = "longitude") double longitude,
                                           @RequestParam(name = "radius") int radius){
        List<Facility> resultPharmacies = opService.getFacilities("amenity","pharmacy",radius,latitude,longitude);
        return resultPharmacies;
    }
    @GetMapping("/supermarkets")
    public List<Facility> getSupermarkets(@RequestParam(name = "latitude") double latitude,
                                        @RequestParam(name = "longitude") double longitude,
                                        @RequestParam(name = "radius") int radius){
        List<Facility> resultSupemarkets = opService.getFacilities("shop","supermarket",radius,latitude,longitude);
        return resultSupemarkets;
    }
    @GetMapping("/residential")
    public List<Facility> getBuildings(@RequestParam(name = "latitude") double latitude,
                                          @RequestParam(name = "longitude") double longitude,
                                          @RequestParam(name = "radius") int radius){
        List<Facility> resultBuildings = opService.getFacilities("building","apartments",radius,latitude,longitude);
        return resultBuildings;
    }
    @GetMapping("recommend/where")
    public Location recommendWhere(@RequestParam(name = "latitude") double latitude,
                                   @RequestParam(name = "longitude") double longitude,
                                   @RequestParam(name = "radius")  int radius,
                                   @RequestParam(name = "category") String category,
                                   @RequestParam(name = "maxDistance") double maxDistance,
                                   @RequestParam(name = "clusterDistance") double clusterDistance){

        List<Facility> buildings = opService.getFacilities("building","apartments",radius,latitude,longitude);
        String key = "";
        if(category.equals("supermarket")){
            key = "shop";
        }else if(category.equals("hospital") || category.equals("pharmacy") || category.equals("school") || category.equals("kindergarten")){
            key = "amenity";
        }
        else throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category");
        List<Facility> facilities = opService.getFacilities(key,category,radius,latitude,longitude);
        return rService.recommendation(buildings,facilities,maxDistance,clusterDistance);
    }
    @GetMapping("recommend/what")
    public String recommendWhat(@RequestParam(name = "latitude") double latitude,
                                @RequestParam(name = "longitude") double longitude,
                                @RequestParam(name = "radius")  int radius,
                                @RequestParam(name = "maxDistance") double maxDistance){
        Map<String, List<Facility>> map = opService.getAllFacilities(radius,latitude,longitude);
        List<Facility> buildings = map.get("apartments");
        map.remove("apartments");
        return rService.recomendedFacility(buildings,map,maxDistance);
    }
}

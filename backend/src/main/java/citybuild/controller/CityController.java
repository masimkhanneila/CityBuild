package citybuild.controller;
import citybuild.models.Facility;
import citybuild.models.Location;
import citybuild.service.LocalDataService;
import citybuild.service.OverpassService;
import citybuild.service.RecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")

public class CityController {
    private final LocalDataService ldService;
    private final RecommendationService rService;
    public CityController(LocalDataService opService, RecommendationService rService) {
        this.ldService = opService;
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
        List<Facility> resultSchools = ldService.getFacilities("amenity","school",radius,latitude,longitude);
        return resultSchools;
    }
    @GetMapping("/kindergartens")
    public List<Facility> getKindergartens(@RequestParam(name = "latitude") double latitude,
                                           @RequestParam(name = "longitude") double longitude,
                                           @RequestParam(name = "radius") int radius){
        List<Facility> resultKindergartens = ldService.getFacilities("amenity","kindergarten",radius,latitude,longitude);
        return resultKindergartens;
    }
    @GetMapping("/hospitals")
    public List<Facility> getHospitals(@RequestParam(name = "latitude") double latitude,
                                           @RequestParam(name = "longitude") double longitude,
                                           @RequestParam(name = "radius") int radius){
        List<Facility> resultHospitals = ldService.getFacilities("amenity","hospital",radius,latitude,longitude);
        return resultHospitals;
    }
    @GetMapping("/pharmacies")
    public List<Facility> getPharmacies(@RequestParam(name = "latitude") double latitude,
                                           @RequestParam(name = "longitude") double longitude,
                                           @RequestParam(name = "radius") int radius){
        List<Facility> resultPharmacies = ldService.getFacilities("amenity","pharmacy",radius,latitude,longitude);
        return resultPharmacies;
    }
    @GetMapping("/supermarkets")
    public List<Facility> getSupermarkets(@RequestParam(name = "latitude") double latitude,
                                        @RequestParam(name = "longitude") double longitude,
                                        @RequestParam(name = "radius") int radius){
        List<Facility> resultSupemarkets = ldService.getFacilities("shop","supermarket",radius,latitude,longitude);
        return resultSupemarkets;
    }
    @GetMapping("/residential")
    public List<Facility> getBuildings(@RequestParam(name = "latitude") double latitude,
                                          @RequestParam(name = "longitude") double longitude,
                                          @RequestParam(name = "radius") int radius){
        List<Facility> resultBuildings = ldService.getFacilities("building","apartments",radius,latitude,longitude);
        return resultBuildings;
    }
    @GetMapping("recommend/where")
    public Location recommendWhere(@RequestParam(name = "latitude") double latitude,
                                   @RequestParam(name = "longitude") double longitude,
                                   @RequestParam(name = "radius")  int radius,
                                   @RequestParam(name = "category") String category,
                                   @RequestParam(name = "maxDistance") double maxDistance,
                                   @RequestParam(name = "clusterDistance") double clusterDistance){

        List<Facility> buildings = ldService.getFacilities("building","apartments",radius,latitude,longitude);
        String key = "";
        if(category.equals("supermarket")){
            key = "shop";
        }else if(category.equals("hospital") || category.equals("pharmacy") || category.equals("school") || category.equals("kindergarten")){
            key = "amenity";
        }
        else throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category");
        List<Facility> facilities = ldService.getFacilities(key,category,radius,latitude,longitude);
        return rService.recommendation(buildings,facilities,maxDistance,clusterDistance);
    }
    @GetMapping("recommend/what")
    public String recommendWhat(@RequestParam(name = "latitude") double latitude,
                                @RequestParam(name = "longitude") double longitude,
                                @RequestParam(name = "radius")  int radius,
                                @RequestParam(name = "maxDistance") double maxDistance){
        Map<String, List<Facility>> map = ldService.getAllFacilities(radius,latitude,longitude);
        List<Facility> buildings = map.get("apartments");
        map.remove("apartments");
        return rService.recomendedFacility(buildings,map,maxDistance);
    }
}

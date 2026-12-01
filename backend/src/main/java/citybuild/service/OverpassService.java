package citybuild.service;

import citybuild.models.Facility;
import citybuild.models.Location;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class OverpassService {
    private final RestClient restClient;
    private static final String OverpassURL = "https://overpass.private.coffee/api/interpreter";
    private final ObjectMapper objectMapper;
    public OverpassService() {
        this.restClient = RestClient.create();
        this.objectMapper = new ObjectMapper();
    }
    public List<Facility> getFacilities(String key,String value, int radius,double latitude, double longitude){
        String query;
        query = String.format(Locale.US,"[out:json];\n" +
                "nwr\n" +
                "  [%s=%s]\n" +
                "  (around:%d,%f,%f);\n" +
                "out center;",key,value,radius,latitude,longitude);
        String json = restClient.get().uri(OverpassURL+"?data={query}", query).header("User-Agent", "CityBuild/1.0 (SDU educational project)")
                .retrieve().body(String.class);
        return parseFacilities(json);
    }
    private List<Facility> parseFacilities(String json){
        List<Facility> facilities = new ArrayList<>();
        try{
            JsonNode root = objectMapper.readTree(json);
            JsonNode elements = root.get("elements");
            for(JsonNode facility : elements){
                long idFac = facility.path("id").asLong();
                String type = facility.path("type").asText();
                double latitude = 0,longitude = 0;
                if(facility.has("lat") &&  facility.has("lon")) {
                    latitude = facility.path("lat").asDouble();
                    longitude = facility.path("lon").asDouble();
                }else if(facility.has("center")) {
                    JsonNode center = facility.path("center");
                    if(center.has("lat") &&  center.has("lon")) {
                        latitude = center.path("lat").asDouble();
                        longitude = center.path("lon").asDouble();
                    }
                    else continue;
                }
                else continue;
                Location locationFac = new Location(latitude, longitude);
                JsonNode tags = facility.path("tags");
                String building = tags.path("building").asText();
                String amenity = tags.path("amenity").asText();
                String shop =  tags.path("shop").asText();
                String category =  "";
                if(building.equals("apartments")) category = "apartments";
                else if(amenity.equals("hospital"))  category = "hospital";
                else if(amenity.equals("school"))  category = "school";
                else if(amenity.equals("kindergarten")) category = "kindergarten";
                else if(amenity.equals("pharmacy"))  category = "pharmacy";
                else if(shop.equals("supermarket")) category = "supermarket";
                else continue;
                String addrHousenumber = tags.path("addr:housenumber").asText();
                String addrStreet = tags.path("addr:street").asText();
                String name = tags.path("name").asText();
                Facility facilityToAdd = new Facility(idFac,name,type,addrHousenumber,addrStreet,category,locationFac);
                facilities.add(facilityToAdd);
            }
        } catch (Exception e){
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to parse Overpass data");
        }
        return facilities;
    }
    public Map<String, List<Facility>> getAllFacilities(int radius,double latitude,double longitude){
        String query;
        query = String.format(Locale.US,"[out:json];\n" +
                "(\n" +
                "    nwr[building=apartments](around:%d,%f,%f);\n" +
                "    nwr[amenity=school](around:%d,%f,%f);\n" +
                "    nwr[amenity=hospital](around:%d,%f,%f);\n" +
                "    nwr[amenity=kindergarten](around:%d,%f,%f);\n" +
                "    nwr[amenity=pharmacy](around:%d,%f,%f);\n" +
                "    nwr[shop=supermarket](around:%d,%f,%f);\n" +
                ");\n" +
                "out center;",radius,latitude,longitude,radius,latitude,longitude,
                radius,latitude,longitude,radius,latitude,longitude,
                radius,latitude,longitude,radius,latitude,longitude);
        String json = restClient.get().uri(OverpassURL+"?data={query}", query).header("User-Agent", "CityBuild/1.0 (SDU educational project)")
                .retrieve().body(String.class);
        List<Facility> result = parseFacilities(json);
        Map<String, List<Facility>> map = new HashMap<>();
        map.put("apartments", new ArrayList<>());
        map.put("school", new ArrayList<>());
        map.put("hospital", new ArrayList<>());
        map.put("kindergarten", new ArrayList<>());
        map.put("pharmacy", new ArrayList<>());
        map.put("supermarket", new ArrayList<>());
        for(int i = 0; i < result.size(); i++){
            Facility facility = result.get(i);
            String category = facility.getCategory();
            map.get(category).add(facility);
        }
        return map;
    }
}

package citybuild.service;

import citybuild.models.Facility;
import citybuild.models.Location;
import citybuild.util.DistanceUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.io.IOException;
import java.util.*;

@Service
public class LocalDataService {
    private final List<Facility> facilities = new ArrayList<>();
    private static final List<String> categories = List.of("apartments", "school", "kindergarten", "hospital", "pharmacy", "supermarket");
    public LocalDataService() {
        loadData();
    }
    private void loadData() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream input = new ClassPathResource(
                "data/almaty.json").getInputStream()) {
            JsonNode root = mapper.readTree(input);
            JsonNode elements = root.path("elements");
            if (!elements.isArray() || elements.isEmpty()) {
                throw new IllegalStateException("Dataset is empty or invalid");
            }
            for (JsonNode item : elements) {
                Location location = new Location(item.path("lat").asDouble(),item.path("lon").asDouble());
                Facility facility = new Facility(item.path("id").asLong(), item.path("name").asText(),
                        item.path("type").asText(), item.path("houseNumber").asText(),
                        item.path("street").asText(), item.path("category").asText(), location);
                facilities.add(facility);
            }
            System.out.println("Loaded facilities: " + facilities.size());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load Almaty dataset", e);
        }
    }
    public List<Facility> getFacilities(String key, String value, int radius, double latitude, double longitude) {
        Location selected = new Location(latitude, longitude);
        List<Facility> result = new ArrayList<>();
        for (Facility facility : facilities) {
            if (!facility.getCategory().equals(value)) {
                continue;
            }
            double distance = DistanceUtils.haversine(selected, facility.getLocation());
            if (distance <= radius) {
                result.add(facility);
            }
        }
        return result;
    }
    public Map<String, List<Facility>> getAllFacilities(int radius, double latitude, double longitude) {
        Map<String, List<Facility>> result = new HashMap<>();
        for (String category : categories) {
            result.put(category, new ArrayList<>());
        }
        Location selected = new Location(latitude, longitude);
        for (Facility facility : facilities) {
            double distance = DistanceUtils.haversine(selected, facility.getLocation());
            if (distance <= radius && result.containsKey(facility.getCategory())) {
                result.get(facility.getCategory()).add(facility);
            }
        }
        return result;
    }
}

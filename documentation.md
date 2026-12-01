# CityBuild — Urban Infrastructure Recommendation System

## 1.Introduction 
Problem: My home town, Almaty's one of the biggest 
problems is Traffics. The root of the problem lays in
infrastructure,because all universities and offices are
in one particular part of the city and all houses are in
the other part. I wanted to solve it using my CityBuild
app which analyzes infrastructure nearby and tells what to
build or where to build.It is B2B or B2G app actually.

I used Greedy and Union-Find algorithms which we covered
in this semester.

## 2.DataSet
* OpenStreetMap
I used it because it is free, contains real-world data
about Almaty.
* Overpass API
OpenStreetMap is the data source while i use Overpass 
to retrieve data from it.In my project it is happening 
inside OverpassService.java.

### How i get data?
##### Latitude - north-south geographical position
##### Longitude - east-west geographical position
##### Together - a geographical location.
##### Radius - how far around that location we want to search.

### Infrastructure objects
CityBuild retrieves six types of geographical objects from OpenStreetMap.
Each object is identified using a key-value pair called an OSM tag.

| Infrastructure | Key | Value |
|---|---|---|
| Schools | `amenity` | `school` |
| Hospitals | `amenity` | `hospital` |
| Kindergartens | `amenity` | `kindergarten` |
| Pharmacies | `amenity` | `pharmacy` |
| Supermarkets | `shop` | `supermarket` |
| Apartment buildings | `building` | `apartments` |

The `getFacilities()` method uses these keys and values to retrieve
specific objects through the Overpass API.

Each retrieved object is converted into a `Facility` model containing:

- Unique OSM identifier and object type
- Name
- Infrastructure category
- Address
- Latitude and longitude

Apartment buildings are used as an approximate indicator of residential
demand, while other infrastructure objects are used to evaluate
accessibility and identify underserved areas.

## Techologies
* SpringBoot

## Algorithms
1) Haversine formula
## Complexity
## Experiments - Results
## Conclusion

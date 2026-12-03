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

### 1. Haversine Formula
I used the Haversine formula to calculate the distance between two geographical 
points using their latitude and longitude. I chose this formula instead of Euclidean 
distance because the Earth is not a flat surface.
In my project, I use this formula to calculate the distance between residential buildings 
and existing facilities, identify underserved buildings and determine which buildings are 
close to each other.

### 2. Union-Find
I used Union-Find to group underserved residential buildings into clusters. At the beginning, 
every building belongs to a separate component. If the distance between two buildings is within 
the selected cluster distance, I connect them using the union operation.
I also implemented path compression and union by size to make the algorithm more efficient.
This algorithm helps me identify residential areas where new infrastructure might be needed.

### 3. Greedy Algorithm
I used the Greedy algorithm to find the most suitable location for new infrastructure.
First, I calculate the center of each cluster. Then, I check how many underserved residential 
buildings each candidate location can cover. The location that covers the largest number of buildings 
is selected as the final recommendation.
For the second functionality, “What to build?”, I calculate the percentage of underserved buildings 
for each infrastructure category and select the category with the highest percentage.

## Complexity

To analyze the complexity of my algorithms, I defined the following variables:
- N — number of residential buildings.
- M — number of existing facilities.
- U — number of underserved buildings.
- C — number of candidate locations.

| Operation | Time complexity |
|---|---|
| Haversine formula | O(1) |
| Finding underserved buildings | O(N × M) |
| Pairwise building comparisons | O(U²) |
| Union-Find operations | O(α(U)) amortized |
| Finding cluster centers | O(U) |
| Greedy algorithm | O(C × U) |

The overall time complexity for finding the recommended location is O(N × M + U²α(U) + C × U).
The auxiliary space complexity is O(N).
The most expensive part of my algorithm is clustering because I compare each underserved 
building with the other underserved buildings. However, Union-Find makes merging and finding components efficient.

## Experiments – Results
I tested my project using real geographical data from OpenStreetMap. I implemented an interactive map where users can 
select a location in Almaty and change the analysis radius, accessibility distance and cluster distance.
During testing, I successfully received geographical coordinates from the backend for a school recommendation.
I also noticed that retrieving data from the Overpass API sometimes takes a long time. This was one of the main 
challenges during the development of my project because the application depends on an external service.
Increasing the analysis radius can also increase the number of buildings that the algorithm needs to process.
In the future, I would like to store geographical data locally to reduce the response time and make the application 
more reliable.

## Conclusion

The main goal of my project was to apply the algorithms that I learned during this course to a real-world problem.
I developed CityBuild to help identify areas in Almaty that may need additional infrastructure. Using the Haversine 
formula, Union-Find and the Greedy algorithm, my application can analyze residential buildings and recommend infrastructure 
types and locations.
During this project, I learned how to work with real geographical data, implement algorithms in Java, develop a backend using 
Spring Boot and connect it to a React frontend with an interactive map.
My project still has some limitations. For example, it does not consider actual population density, traffic, construction costs 
or land availability.
Overall, this project helped me understand how algorithms can be used outside theoretical problems and applied to real-life situations.

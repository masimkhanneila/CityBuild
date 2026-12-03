import osmium
import json
from pathlib import Path
from collections import Counter

ROOT = Path(__file__).resolve().parent
INPUT = ROOT / "kazakhstan-latest.osm.pbf"
OUTPUT = ROOT / "backend/src/main/resources/data/almaty.json"

MIN_LAT = 43.15
MAX_LAT = 43.35
MIN_LON = 76.75
MAX_LON = 77.05

AMENITIES = {
    "school",
    "kindergarten",
    "hospital",
    "pharmacy"
}


class AlmatyHandler(osmium.SimpleHandler):

    def __init__(self):
        super().__init__()
        self.elements = []

    def get_category(self, tags):
        if tags.get("building") == "apartments":
            return "apartments"

        if tags.get("amenity") in AMENITIES:
            return tags.get("amenity")

        if tags.get("shop") == "supermarket":
            return "supermarket"

        return None

    def inside_almaty(self, lat, lon):
        return (
                MIN_LAT <= lat <= MAX_LAT
                and MIN_LON <= lon <= MAX_LON
        )

    def add_facility(self, obj, lat, lon, obj_type):
        category = self.get_category(obj.tags)

        if category is None:
            return

        if not self.inside_almaty(lat, lon):
            return

        self.elements.append({
            "id": obj.id,
            "type": obj_type,
            "category": category,
            "lat": lat,
            "lon": lon,
            "name": obj.tags.get("name", ""),
            "street": obj.tags.get("addr:street", ""),
            "houseNumber": obj.tags.get("addr:housenumber", "")
        })

    def node(self, n):
        if self.get_category(n.tags) is None:
            return

        if n.location.valid():
            self.add_facility(
                n, n.location.lat, n.location.lon, "node"
            )

    def way(self, w):
        if self.get_category(w.tags) is None:
            return

        points = [
            (n.location.lat, n.location.lon)
            for n in w.nodes
            if n.location.valid()
        ]

        if not points:
            return

        latitudes = [p[0] for p in points]
        longitudes = [p[1] for p in points]

        lat = (min(latitudes) + max(latitudes)) / 2
        lon = (min(longitudes) + max(longitudes)) / 2

        self.add_facility(w, lat, lon, "way")


if not INPUT.exists():
    raise FileNotFoundError(INPUT)

print("Extracting Almaty infrastructure...")

handler = AlmatyHandler()
handler.apply_file(str(INPUT), locations=True)

OUTPUT.parent.mkdir(parents=True, exist_ok=True)

with open(OUTPUT, "w", encoding="utf-8") as file:
    json.dump(
        {"elements": handler.elements},
        file,
        ensure_ascii=False,
        indent=2
    )

print("Extraction completed!")
print("Total facilities:", len(handler.elements))

counts = Counter(
    item["category"] for item in handler.elements
)

for category, count in counts.items():
    print(f"{category}: {count}")

print("Saved to:", OUTPUT)

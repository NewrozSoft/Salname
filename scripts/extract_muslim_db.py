import os
import sqlite3
import math

SOURCE_DB = os.environ["MUSLIM_DB"]
TARGET_DB = os.path.join(os.path.dirname(__file__), "rojhejmer_offline_times.db")

# Haversine distance formula
def haversine(lat1, lon1, lat2, lon2):
    R = 6371.0 # Earth radius in kilometers
    dLat = math.radians(lat2 - lat1)
    dLon = math.radians(lon2 - lon1)
    lat1 = math.radians(lat1)
    lat2 = math.radians(lat2)
    a = math.sin(dLat/2)**2 + math.cos(lat1)*math.cos(lat2)*math.sin(dLon/2)**2
    c = 2 * math.atan2(math.sqrt(a), math.sqrt(1-a))
    return R * c

def extract_database():
    conn_src = sqlite3.connect(SOURCE_DB)
    conn_src.row_factory = sqlite3.Row
    c_src = conn_src.cursor()

    print("Fetching target countries...")
    c_src.execute("SELECT _id, name FROM country WHERE name LIKE '%Iran%' OR name LIKE '%Iraq%' OR name LIKE '%Turkey%' OR name LIKE '%Syria%' OR name LIKE '%Germany%' OR name LIKE '%Sweden%' OR name LIKE '%Finland%' OR name LIKE '%Norway%' OR name LIKE '%United States%' OR name LIKE '%France%' OR name LIKE '%Switzerland%' OR name LIKE '%United Kingdom%' OR name LIKE '%Russia%' OR name LIKE '%Netherlands%' OR name LIKE '%Kazakhstan%' OR name LIKE '%Austria%' OR name LIKE '%Belgium%'")
    countries = {row['_id']: row['name'] for row in c_src.fetchall()}
    country_ids = tuple(countries.keys())

    print(f"Target countries: {list(countries.values())}")

    print("Fetching all locations in these countries...")
    c_src.execute(f"SELECT _id, name, latitude, longitude, country_id FROM location WHERE country_id IN {country_ids}")
    all_locations = [dict(row) for row in c_src.fetchall()]

    print("Finding locations that have prayer times...")
    c_src.execute(f"""
        SELECT DISTINCT l._id
        FROM prayer_time p
        JOIN location l ON p.location_id = l._id
        WHERE l.country_id IN {country_ids}
    """)
    locations_with_times_set = set(row['_id'] for row in c_src.fetchall())

    # Also fetch all cities globally that have prayer times to ensure we have good fallbacks
    c_src.execute("SELECT location_id FROM prayer_time GROUP BY location_id HAVING COUNT(_id) > 100")
    all_global_locations_with_times_set = set(row['location_id'] for row in c_src.fetchall())

    c_src.execute(f"SELECT _id, name, latitude, longitude, country_id FROM location WHERE _id IN ({','.join(map(str, all_global_locations_with_times_set))})")
    all_global_locations_with_times = [dict(row) for row in c_src.fetchall()]

    print(f"Total locations in 4 countries: {len(all_locations)}")
    print(f"Locations with exact prayer times: {len(locations_with_times_set)}")

    # Map locations without times to the nearest location WITH times
    mapped_locations = []

    for loc in all_locations:
        loc_id = loc['_id']
        lat = loc['latitude']
        lon = loc['longitude']

        if loc_id in locations_with_times_set:
            mapped_locations.append({
                'app_id': loc_id,
                'name': loc['name'],
                'lat': lat,
                'lon': lon,
                'country': countries.get(loc['country_id'], ''),
                'source_location_id': loc_id
            })
        else:
            # Find nearest globally with times
            min_dist = float('inf')
            nearest_id = None
            for g_loc in all_global_locations_with_times:
                dist = haversine(lat, lon, g_loc['latitude'], g_loc['longitude'])
                if dist < min_dist:
                    min_dist = dist
                    nearest_id = g_loc['_id']

            mapped_locations.append({
                'app_id': loc_id,
                'name': loc['name'],
                'lat': lat,
                'lon': lon,
                'country': countries.get(loc['country_id'], ''),
                'source_location_id': nearest_id
            })

    print("Creating target database...")
    conn_tgt = sqlite3.connect(TARGET_DB)
    c_tgt = conn_tgt.cursor()

    c_tgt.execute("DROP TABLE IF EXISTS cities")
    c_tgt.execute("DROP TABLE IF EXISTS prayer_times")

    c_tgt.execute('''
        CREATE TABLE cities (
            id INTEGER PRIMARY KEY,
            name TEXT,
            country TEXT,
            lat REAL,
            lon REAL,
            source_id INTEGER
        )
    ''')

    c_tgt.execute('''
        CREATE TABLE prayer_times (
            source_id INTEGER,
            date TEXT,
            fajr TEXT,
            sunrise TEXT,
            dhuhr TEXT,
            asr TEXT,
            maghrib TEXT,
            isha TEXT,
            UNIQUE(source_id, date)
        )
    ''')

    c_tgt.execute("CREATE INDEX idx_pt_source ON prayer_times(source_id)")

    # Insert cities
    for m in mapped_locations:
        c_tgt.execute(
            "INSERT INTO cities (id, name, country, lat, lon, source_id) VALUES (?, ?, ?, ?, ?, ?)",
            (m['app_id'], m['name'], m['country'], m['lat'], m['lon'], m['source_location_id'])
        )

    print("Copying prayer times for needed source IDs...")
    needed_source_ids = set(m['source_location_id'] for m in mapped_locations)

    for s_id in needed_source_ids:
        c_src.execute("SELECT date, fajr, sunrise, dhuhr, asr, maghrib, isha FROM prayer_time WHERE location_id = ?", (s_id,))
        times = c_src.fetchall()
        for t in times:
            c_tgt.execute(
                "INSERT OR IGNORE INTO prayer_times (source_id, date, fajr, sunrise, dhuhr, asr, maghrib, isha) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                (s_id, t['date'], t['fajr'], t['sunrise'], t['dhuhr'], t['asr'], t['maghrib'], t['isha'])
            )

    conn_tgt.commit()
    conn_src.close()
    conn_tgt.close()

    print(f"Database successfully saved to {TARGET_DB}")

if __name__ == "__main__":
    extract_database()

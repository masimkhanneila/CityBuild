import { useMemo, useState } from 'react'
import {
  Circle,
  CircleMarker,
  MapContainer,
  Popup,
  TileLayer,
  useMapEvents,
} from 'react-leaflet'
import 'leaflet/dist/leaflet.css'
import './App.css'

type Location = {
  latitude: number
  longitude: number
}

type Mode = 'where' | 'what'

function MapClickHandler({
                           onPick,
                         }: {
  onPick: (location: Location) => void
}) {
  useMapEvents({
    click(e) {
      onPick({
        latitude: e.latlng.lat,
        longitude: e.latlng.lng,
      })
    },
  })

  return null
}

export default function App() {
  const [mode, setMode] = useState<Mode>('where')

  const [location, setLocation] = useState<Location>({
    latitude: 43.2389,
    longitude: 76.8897,
  })

  const [category, setCategory] = useState('school')
  const [radius, setRadius] = useState(1500)
  const [maxDistance, setMaxDistance] = useState(500)
  const [clusterDistance, setClusterDistance] = useState(200)

  const [recommendedLocation, setRecommendedLocation] =
      useState<Location | null>(null)
  const [recommendedCategory, setRecommendedCategory] = useState<string | null>(null)

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  const mapCenter: [number, number] = useMemo(
      () => [location.latitude, location.longitude],
      [location]
  )

  function resetResults() {
    setRecommendedLocation(null)
    setRecommendedCategory(null)
    setError('')
    setSuccessMessage('')
  }

  function handleModeChange(newMode: Mode) {
    setMode(newMode)
    resetResults()
  }

  function handleMapPick(newLocation: Location) {
    if (loading) return
    setLocation(newLocation)
    resetResults()
  }

  async function handleAnalyze() {
    setLoading(true)
    resetResults()

    try {
      if (mode === 'where') {
        const params = new URLSearchParams({
          latitude: String(location.latitude),
          longitude: String(location.longitude),
          radius: String(radius),
          category,
          maxDistance: String(maxDistance),
          clusterDistance: String(clusterDistance),
        })

        const response = await fetch(`/api/recommend/where?${params.toString()}`)

        if (!response.ok) {
          throw new Error(`Request failed with status ${response.status}`)
        }

        const text = await response.text()

        if (!text || text.trim() === 'null') {
          setSuccessMessage('No recommendation was returned for this area.')
          return
        }

        const data = JSON.parse(text)

        setRecommendedLocation({
          latitude: data.latitude,
          longitude: data.longitude,
        })

        setSuccessMessage('Location recommendation generated successfully.')
      } else {
        const params = new URLSearchParams({
          latitude: String(location.latitude),
          longitude: String(location.longitude),
          radius: String(radius),
          maxDistance: String(maxDistance),
        })

        const response = await fetch(`/api/recommend/what?${params.toString()}`)

        if (!response.ok) {
          throw new Error(`Request failed with status ${response.status}`)
        }

        const text = await response.text()

        if (!text || text.trim() === 'null') {
          setSuccessMessage('No category recommendation was returned for this area.')
          return
        }

        setRecommendedCategory(text.trim())
        setSuccessMessage('Infrastructure recommendation generated successfully.')
      }
    } catch (err) {
      console.error(err)
      setError(
          'Analysis failed. Please check whether the backend is running and Overpass API is available.'
      )
    } finally {
      setLoading(false)
    }
  }

  function prettyCategory(value: string) {
    switch (value) {
      case 'school':
        return 'School'
      case 'hospital':
        return 'Hospital'
      case 'kindergarten':
        return 'Kindergarten'
      case 'pharmacy':
        return 'Pharmacy'
      case 'supermarket':
        return 'Supermarket'
      default:
        return value
    }
  }

  return (
      <div className="app-shell">
        <aside className="side-panel">
          <div className="brand-block">
            <p className="brand-top">CITYBUILD / ALMATY</p>
            <h1>Urban Intelligence System</h1>
            <p className="brand-subtitle">
              Real geography. Smart algorithms. Better infrastructure.
            </p>
          </div>

          <div className="glass-card">
            <div className="mode-switch">
              <button
                  className={mode === 'where' ? 'mode-btn active' : 'mode-btn'}
                  onClick={() => handleModeChange('where')}
              >
                Where to build?
              </button>
              <button
                  className={mode === 'what' ? 'mode-btn active' : 'mode-btn'}
                  onClick={() => handleModeChange('what')}
              >
                What to build?
              </button>
            </div>

            <div className="field">
              <label>Selected coordinates</label>
              <div className="coords-box">
                <span>Lat: {location.latitude.toFixed(6)}</span>
                <span>Lng: {location.longitude.toFixed(6)}</span>
              </div>
            </div>

            {mode === 'where' && (
                <div className="field">
                  <label>Infrastructure category</label>
                  <select
                      value={category}
                      onChange={(e) => setCategory(e.target.value)}
                      className="input-control"
                  >
                    <option value="school">School</option>
                    <option value="hospital">Hospital</option>
                    <option value="kindergarten">Kindergarten</option>
                    <option value="pharmacy">Pharmacy</option>
                    <option value="supermarket">Supermarket</option>
                  </select>
                </div>
            )}

            <div className="field">
              <label>Analysis radius: {radius} m</label>
              <input
                  type="range"
                  min="500"
                  max="3000"
                  step="100"
                  value={radius}
                  onChange={(e) => setRadius(Number(e.target.value))}
              />
            </div>

            <div className="field">
              <label>Accessibility distance: {maxDistance} m</label>
              <input
                  type="range"
                  min="100"
                  max="1500"
                  step="50"
                  value={maxDistance}
                  onChange={(e) => setMaxDistance(Number(e.target.value))}
              />
            </div>

            {mode === 'where' && (
                <div className="field">
                  <label>Cluster distance: {clusterDistance} m</label>
                  <input
                      type="range"
                      min="50"
                      max="1000"
                      step="50"
                      value={clusterDistance}
                      onChange={(e) => setClusterDistance(Number(e.target.value))}
                  />
                </div>
            )}

            <button
                className="analyze-btn"
                onClick={handleAnalyze}
                disabled={loading}
            >
              {loading ? 'Analyzing...' : 'Analyze selected area'}
            </button>

            <p className="hint-text">
              Click anywhere on the map to choose the analysis point.
            </p>
          </div>

          <div className="glass-card result-card">
            <h2>Recommendation</h2>

            {!recommendedLocation && !recommendedCategory && !error && !successMessage && (
                <p className="muted">
                  No results yet. Start analysis to get a recommendation.
                </p>
            )}

            {successMessage && <p className="success-msg">{successMessage}</p>}
            {error && <p className="error-msg">{error}</p>}

            {recommendedLocation && (
                <div className="result-block">
                  <p className="result-label">Recommended location</p>
                  <p className="result-main">
                    {prettyCategory(category)} zone recommendation
                  </p>
                  <p>Latitude: {recommendedLocation.latitude.toFixed(6)}</p>
                  <p>Longitude: {recommendedLocation.longitude.toFixed(6)}</p>
                </div>
            )}

            {recommendedCategory && (
                <div className="result-block">
                  <p className="result-label">Recommended infrastructure</p>
                  <p className="result-main">{prettyCategory(recommendedCategory)}</p>
                </div>
            )}
          </div>
        </aside>

        <main className="map-section">
          <div className="map-header">
            <div>
              <p className="map-tag">LIVE GEO ANALYSIS</p>
              <h2>Smart map of Almaty</h2>
            </div>
            <div className="legend">
              <span><i className="dot blue"></i> Selected area</span>
              <span><i className="dot green"></i> Recommendation</span>
            </div>
          </div>

          <div className="map-wrapper">
            <MapContainer
                center={mapCenter}
                zoom={13}
                scrollWheelZoom={true}
                className="leaflet-map"
            >
              <TileLayer
                  attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                  url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
              />

              <MapClickHandler onPick={handleMapPick} />

              <Circle
                  center={[location.latitude, location.longitude]}
                  radius={radius}
                  pathOptions={{
                    color: '#00c2ff',
                    fillColor: '#00c2ff',
                    fillOpacity: 0.12,
                    weight: 2,
                  }}
              />

              <CircleMarker
                  center={[location.latitude, location.longitude]}
                  radius={8}
                  pathOptions={{
                    color: '#00c2ff',
                    fillColor: '#00e1ff',
                    fillOpacity: 1,
                    weight: 2,
                  }}
              >
                <Popup>
                  <strong>Selected point</strong>
                  <br />
                  Lat: {location.latitude.toFixed(6)}
                  <br />
                  Lng: {location.longitude.toFixed(6)}
                </Popup>
              </CircleMarker>

              {recommendedLocation && (
                  <CircleMarker
                      center={[recommendedLocation.latitude, recommendedLocation.longitude]}
                      radius={10}
                      pathOptions={{
                        color: '#b7ff3c',
                        fillColor: '#d5fc52',
                        fillOpacity: 1,
                        weight: 3,
                      }}
                  >
                    <Popup>
                      <strong>Recommended location</strong>
                      <br />
                      {prettyCategory(category)}
                      <br />
                      Lat: {recommendedLocation.latitude.toFixed(6)}
                      <br />
                      Lng: {recommendedLocation.longitude.toFixed(6)}
                    </Popup>
                  </CircleMarker>
              )}
            </MapContainer>
          </div>
        </main>
      </div>
  )
}
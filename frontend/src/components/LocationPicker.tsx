"use client";

import { useEffect, useRef, useState } from "react";
import type { CircleMarker, Map as LeafletMap } from "leaflet";
import { StatusMessage } from "@/components/StatusMessage";
import "leaflet/dist/leaflet.css";

const ADDIS_CENTER: [number, number] = [9.03, 38.74];

export type PickedPlace = {
  latitude: number;
  longitude: number;
  streetAddress?: string;
  subCity?: string;
};

export function LocationPicker({
  latitude,
  longitude,
  onPick,
}: {
  latitude: number | null;
  longitude: number | null;
  onPick: (place: PickedPlace) => void;
}) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<LeafletMap | null>(null);
  const markerRef = useRef<CircleMarker | null>(null);
  const onPickRef = useRef(onPick);
  const [locating, setLocating] = useState(false);
  const [locationError, setLocationError] = useState<string | null>(null);

  onPickRef.current = onPick;

  useEffect(() => {
    let cancelled = false;
    const container = containerRef.current;
    if (!container) {
      return;
    }

    void import("leaflet").then((leaflet) => {
      if (cancelled || mapRef.current) {
        return;
      }
      const map = leaflet.map(container).setView(ADDIS_CENTER, 12);
      leaflet
        .tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
          attribution: "&copy; OpenStreetMap",
        })
        .addTo(map);
      map.on("click", (event) => {
        void resolvePlace(event.latlng.lat, event.latlng.lng).then((place) => onPickRef.current(place));
      });
      mapRef.current = map;
      window.setTimeout(() => map.invalidateSize(), 0);
    });

    return () => {
      cancelled = true;
      mapRef.current?.remove();
      mapRef.current = null;
      markerRef.current = null;
    };
  }, []);

  useEffect(() => {
    const map = mapRef.current;
    if (!map || latitude == null || longitude == null) {
      return;
    }
    void import("leaflet").then((leaflet) => {
      if (!mapRef.current) {
        return;
      }
      if (markerRef.current) {
        markerRef.current.setLatLng([latitude, longitude]);
      } else {
        markerRef.current = leaflet
          .circleMarker([latitude, longitude], {
            radius: 9,
            color: "#8f3a24",
            fillColor: "#8f3a24",
            fillOpacity: 0.9,
          })
          .addTo(mapRef.current);
      }
      mapRef.current.setView([latitude, longitude], Math.max(mapRef.current.getZoom(), 14));
    });
  }, [latitude, longitude]);

  const useCurrentLocation = () => {
    if (!navigator.geolocation) {
      setLocationError("This browser cannot share a location.");
      return;
    }
    setLocating(true);
    setLocationError(null);
    navigator.geolocation.getCurrentPosition(
      (position) => {
        void resolvePlace(position.coords.latitude, position.coords.longitude)
          .then((place) => onPickRef.current(place))
          .finally(() => setLocating(false));
      },
      (error) => {
        setLocating(false);
        if (error.code === error.PERMISSION_DENIED) {
          setLocationError("Location permission was denied. Click the map to choose a point instead.");
          return;
        }
        setLocationError("Could not read the current location. Click the map to choose a point instead.");
      },
      { enableHighAccuracy: true, timeout: 12000 }
    );
  };

  return (
    <div className="space-y-3">
      <div className="flex flex-wrap items-center gap-3">
        <button type="button" className="text-sm text-[var(--clay)]" onClick={useCurrentLocation} disabled={locating}>
          {locating ? "Reading location..." : "Use my location"}
        </button>
        <p className="text-xs text-[var(--muted)]">Or click the map to place the delivery point.</p>
      </div>
      {locating ? <StatusMessage kind="loading">Waiting for location permission...</StatusMessage> : null}
      {locationError ? <StatusMessage kind="error">{locationError}</StatusMessage> : null}
      <div ref={containerRef} className="h-64 w-full border border-[var(--line)]" />
      {latitude != null && longitude != null ? (
        <p className="text-xs text-[var(--muted)]">
          Selected point: {latitude.toFixed(5)}, {longitude.toFixed(5)}
        </p>
      ) : (
        <StatusMessage kind="empty">Choose a point on the map or share your current location.</StatusMessage>
      )}
    </div>
  );
}

async function resolvePlace(latitude: number, longitude: number): Promise<PickedPlace> {
  try {
    const response = await fetch(
      `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${latitude}&lon=${longitude}`,
      { headers: { Accept: "application/json" } }
    );
    if (!response.ok) {
      return { latitude, longitude };
    }
    const body = (await response.json()) as {
      display_name?: string;
      address?: { road?: string; suburb?: string; city_district?: string; neighbourhood?: string };
    };
    return {
      latitude,
      longitude,
      streetAddress: body.address?.road || body.display_name,
      subCity: body.address?.suburb || body.address?.city_district || body.address?.neighbourhood,
    };
  } catch {
    return { latitude, longitude };
  }
}

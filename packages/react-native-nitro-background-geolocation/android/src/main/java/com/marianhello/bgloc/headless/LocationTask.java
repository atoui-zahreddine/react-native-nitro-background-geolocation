package com.marianhello.bgloc.headless;

import android.os.Bundle;

import com.marianhello.bgloc.data.BackgroundLocation;

import org.json.JSONException;

public abstract class LocationTask extends Task {
    protected BackgroundLocation mLocation;

    public LocationTask(BackgroundLocation location) {
        mLocation = location;
    }

    @Override
    public String getName() {
        return "location";
    }

    @Override
    public Bundle getBundle() {
        Bundle bundle = new Bundle();
        Bundle params = new Bundle();

        // Every key of the typed JS `Location`, with the same fallbacks as ConfigMapper.toJsLocation.
        Long locationId = mLocation.getLocationId();
        Integer locationProvider = mLocation.getLocationProvider();
        String provider = mLocation.getProvider();
        params.putLong("id", locationId != null ? locationId : 0L);
        params.putString("provider", provider != null ? provider : "");
        params.putInt("locationProvider", locationProvider != null ? locationProvider : 0);
        params.putLong("time", mLocation.getTime());
        params.putDouble("latitude", mLocation.getLatitude());
        params.putDouble("longitude", mLocation.getLongitude());
        params.putFloat("accuracy", mLocation.getAccuracy());
        params.putFloat("altitudeAccuracy", mLocation.hasVerticalAccuracy() ? mLocation.getVerticalAccuracy() : 0f);
        params.putFloat("speed", mLocation.getSpeed());
        params.putDouble("altitude", mLocation.getAltitude());
        params.putFloat("bearing", mLocation.getBearing());
        params.putFloat("radius", mLocation.getRadius());
        params.putBoolean("isFromMockProvider", mLocation.isFromMockProvider());
        params.putBoolean("mockLocationsEnabled", mLocation.areMockLocationsEnabled());

        bundle.putString("name", getName());
        bundle.putBundle("params", params);

        return bundle;
    }

    @Override
    public String toString() {
        if (mLocation == null) {
            return null;
        }

        try {
            return mLocation.toJSONObject().toString();
        } catch (JSONException e) {
            onError("Error processing params: " + e.getMessage());
        }

        return null;
    }
}

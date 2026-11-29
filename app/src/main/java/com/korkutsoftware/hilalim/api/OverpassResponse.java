package com.korkutsoftware.hilalim.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class OverpassResponse {
    @SerializedName("elements")
    public List<Element> elements;

    public static class Element {
        @SerializedName("id")
        public long id;
        @SerializedName("lat")
        public Double lat;
        @SerializedName("lon")
        public Double lon;
        @SerializedName("center")
        public Center center;
        @SerializedName("tags")
        public Map<String, String> tags;

        public double resolveLat() {
            if (lat != null) return lat;
            return center != null ? center.lat : 0.0;
        }

        public double resolveLon() {
            if (lon != null) return lon;
            return center != null ? center.lon : 0.0;
        }
    }

    public static class Center {
        @SerializedName("lat")
        public double lat;
        @SerializedName("lon")
        public double lon;
    }
}

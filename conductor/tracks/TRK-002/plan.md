# TRK-002: Sensor Fusion Layer Implementation Plan

## Phase 1: Core Sensor Integration
1. [ ] Implement `SensorEventListener` for Accelerometer, Gyroscope, and Magnetometer.
2. [ ] Set up `FusedLocationProviderClient` for high-accuracy GPS.
3. [ ] Implement a Kalman Filter or Complementary Filter for smooth heading (Compass) data.

## Phase 2: Spatial Metadata Pipeline
1. [ ] Create a "Frame Metadata" data class (Timestamp, GPS, Orientation).
2. [ ] Synchronize sensor data with CameraX frame timestamps using a circular buffer.

## Phase 3: Geospatial-to-Local Mapping
1. [ ] Implement basic coordinate transformation (Haversine formula + local Cartesian projection).
2. [ ] Integrate with the TRK-003 AR Layer to anchor "Virtual Landmarks."

## Phase 4: Gemma 4 Context Injection
1. [ ] Format sensor data into the Gemma 4 prompt (e.g., "The user is facing North-East at a 10-degree incline...").
2. [ ] Validate that the model can use this spatial data for better reasoning.

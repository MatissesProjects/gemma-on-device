# TRK-002: Sensor Fusion Layer Specification

## Objective
Synchronize the camera's visual data with the Pixel 9's physical sensors (GPS, IMU, Magnetometer) to create a spatially aware "World Model."

## Requirements
- **Hardware:** Tensor G4 (for fast sensor processing), GNSS (GPS), 6-axis IMU.
- **Accuracy:** < 1-meter geospatial accuracy; < 5-degree compass heading accuracy.
- **Latency:** Real-time sensor polling (50Hz+).

## Key Components
1. **The "Spatial Hub":** A singleton service that manages the lifecycle of `SensorManager`, `LocationServices`, and the `Magnetometer`.
2. **Visual-Inertial Odometry (VIO) Lite:** A lightweight module to estimate device movement when the camera is occluded or moving fast.
3. **Geospatial Aligner:** Converts GPS coordinates into local AR coordinates for trackable object anchoring.
4. **Metadata Injector:** Attaches (Lat, Long, Heading, Pitch) to every keyframe sent to the Gemma 4 Vision Engine.

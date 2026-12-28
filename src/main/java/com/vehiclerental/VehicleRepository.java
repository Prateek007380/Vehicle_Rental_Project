package com.vehiclerental;

import java.util.List;
import java.util.Optional;

interface VehicleRepository { List<Vehicle> findVehicles(); void save(Vehicle v); Optional<Vehicle> findById(VehicleId id); }

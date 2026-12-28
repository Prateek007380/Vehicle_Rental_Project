package com.vehiclerental;

import java.util.List;

interface BookingRepository { List<Booking> findBookings(); void save(Booking b); }

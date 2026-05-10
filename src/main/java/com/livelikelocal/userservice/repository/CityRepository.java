package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CityRepository extends JpaRepository<City, UUID> {

    List<City> findByCityNameContainingIgnoreCase(String cityName);

    List<City> findByCountryIgnoreCase(String country);
}

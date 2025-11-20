package net.enjoy.springboot.registrationlogin.repository;

import net.enjoy.springboot.registrationlogin.entity.PoliceStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface PoliceStationRepository extends JpaRepository<PoliceStation, Integer> {
    // Find exact area match
    Optional<PoliceStation> findByArea(String area);
    
    // Find partial area match
    @Query("SELECT p FROM PoliceStation p WHERE LOWER(p.area) LIKE LOWER(CONCAT('%', :areaKeyword, '%'))")
    Optional<PoliceStation> findByAreaContaining(@Param("areaKeyword") String areaKeyword);
    
    // Get all stations sorted by ID (for fallback)
    List<PoliceStation> findAllByOrderByIdAsc();
    
    // Implement findNearestPoliceStation using area-based approach
    default Optional<PoliceStation> findNearestPoliceStation(double latitude, double longitude) {
        // First try exact area match if available
        Optional<PoliceStation> station = findByArea("Ongole"); // Default area
        if (station.isPresent()) {
            return station;
        }
        
        // If no match, return first available station
        List<PoliceStation> allStations = findAllByOrderByIdAsc();
        if (!allStations.isEmpty()) {
            return Optional.of(allStations.get(0));
        }
        
        return Optional.empty();
    }
}
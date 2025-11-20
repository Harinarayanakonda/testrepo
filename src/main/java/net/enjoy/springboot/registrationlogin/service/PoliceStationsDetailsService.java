package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.entity.PoliceStationsDetailsEntity;
import net.enjoy.springboot.registrationlogin.repository.PoliceStationsDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class PoliceStationsDetailsService {

    @Autowired
    private PoliceStationsDetailsRepository repository;

    public List<PoliceStationsDetailsEntity> getAllPoliceStations() {
        return repository.findAll();
    }

    public String validatePoliceStation(PoliceStationsDetailsEntity station, boolean isUpdate) {
        if (!StringUtils.hasText(station.getArea())) {
            return "Area cannot be blank";
        }
        if (!StringUtils.hasText(station.getMobileNumber())) {
            return "Mobile number cannot be blank";
        }

        if (isUpdate) {
            if (repository.existsByAreaAndIdNot(station.getArea(), station.getId())) {
                return "Area already exists";
            }
            if (repository.existsByMobileNumberAndIdNot(station.getMobileNumber(), station.getId())) {
                return "Mobile number already exists";
            }
        } else {
            if (repository.existsByArea(station.getArea())) {
                return "Area already exists";
            }
            if (repository.existsByMobileNumber(station.getMobileNumber())) {
                return "Mobile number already exists";
            }
        }
        return null;
    }

    public PoliceStationsDetailsEntity addPoliceStation(PoliceStationsDetailsEntity station) {
        String validation = validatePoliceStation(station, false);
        if (validation != null) {
            throw new IllegalArgumentException(validation);
        }
        return repository.save(station);
    }

    public PoliceStationsDetailsEntity updatePoliceStation(int id, PoliceStationsDetailsEntity station) {
        Optional<PoliceStationsDetailsEntity> existing = repository.findById(id);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Station not found");
        }
        station.setId(id);
        String validation = validatePoliceStation(station, true);
        if (validation != null) {
            throw new IllegalArgumentException(validation);
        }
        return repository.save(station);
    }

    public void deletePoliceStation(int id) {
        repository.deleteById(id);
    }
}
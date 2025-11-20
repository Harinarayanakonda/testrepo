package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.entity.PoliceStationsDetailsEntity;
import net.enjoy.springboot.registrationlogin.service.PoliceStationsDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/policestations")
public class PoliceStationsDetailsController {

    @Autowired
    private PoliceStationsDetailsService service;

    @GetMapping
    public String getAllPoliceStations(Model model) {
        List<PoliceStationsDetailsEntity> stations = service.getAllPoliceStations();
        model.addAttribute("policeStations", stations);
        return "admindashboard";
    }

    @PostMapping
    @ResponseBody
    public ResponseEntity<?> addPoliceStation(@RequestBody PoliceStationsDetailsEntity station) {
        try {
            PoliceStationsDetailsEntity savedStation = service.addPoliceStation(station);
            return ResponseEntity.ok(savedStation);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<?> updatePoliceStation(
            @PathVariable int id,
            @RequestBody PoliceStationsDetailsEntity station) {
        try {
            PoliceStationsDetailsEntity updatedStation = service.updatePoliceStation(id, station);
            return ResponseEntity.ok(updatedStation);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> deletePoliceStation(@PathVariable int id) {
        try {
            service.deletePoliceStation(id);
            return ResponseEntity.ok().build();
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Failed to delete police station");
        }
    }
}
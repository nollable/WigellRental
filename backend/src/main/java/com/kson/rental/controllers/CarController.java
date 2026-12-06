package com.kson.rental.controllers;

import com.kson.rental.entities.Car;
import com.kson.rental.services.BookingService;
import com.kson.rental.services.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cars")
public class CarController {

    private final CarService carService;
    private final BookingService bookingService;


    @Autowired
    public CarController(CarService carService , BookingService bookingService) {
        this.carService = carService;
        this.bookingService = bookingService;
    }

    /**
     * Hämtar alla bilar.
     */
    @GetMapping
    public ResponseEntity<List<Car>> getAllCars() {
        List<Car> cars = carService.getAllCars();
        return ResponseEntity.ok(cars);
    }

    /**
     * Hämtar en specifik bil baserat på id.
     * Om bilen inte hittas returneras 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Car> getCar(@PathVariable Long id) {
        return ResponseEntity.ok(carService.getCar(id));
    }

    /**
     * Uppdaterar informationen för en specifik bil.
     * Om bilen inte hittas returneras 404.
     * Om en user försöker uppdatera returneras 403.
     * Saknade eller ogiltiga fält (t.ex. price=abc) ger 400 via GlobalExceptionHandler.
     */
    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Car> updateCar(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("model") String model,
            @RequestParam("feature1") String feature1,
            @RequestParam("feature2") String feature2,
            @RequestParam("feature3") String feature3,
            @RequestParam("type") String type,
            @RequestParam("price") double price,
            @RequestParam("booked") boolean booked
    ) {
        Car car = new Car();
        car.setId(id);
        car.setName(name);
        car.setModel(model);
        car.setFeature1(feature1);
        car.setFeature2(feature2);
        car.setFeature3(feature3);
        car.setType(type);
        car.setPrice(price);
        car.setBooked(booked);

        Car updated = carService.updateCar(car);
        return ResponseEntity.ok(updated);
    }

    /**
     * Tar bort en bil baserat på id.
     * Returnerar 204 No Content om lyckat,
     * 404 Not Found om bilen inte finns.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
        carService.deleteCarById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Lägger till en ny bil med möjlighet att bifoga en bild.
     * Förväntar sig fält via formdata.
     */
    @PostMapping(path = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Car> addCar(
            @RequestParam("name") String name,
            @RequestParam("model") String model,
            @RequestParam("feature1") String feature1,
            @RequestParam("feature2") String feature2,
            @RequestParam("feature3") String feature3,
            @RequestParam("type") String type,
            @RequestParam("price") double price,
            @RequestParam("booked") boolean booked,
            @RequestParam(value="image", required=false) MultipartFile imageFile
    ) throws IOException {
        Car car = new Car(name, model, feature1, feature2, feature3, type, price, booked);
        if (imageFile != null && !imageFile.isEmpty()) {
            car.setImage(imageFile.getBytes());
        }
        Car saved = carService.addCar(car);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }



    /**
     * Hämtar bilar som är lediga under perioden (datum som ÅÅÅÅ-MM-DD).
     * 400 om ett datum saknas, har fel format eller om from ligger efter to.
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/available")
    public ResponseEntity<List<Car>> getAvailableCars(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        List<Car> availableCars = bookingService.getAvailableCars(from, to);
        return ResponseEntity.ok(availableCars);
    }

}

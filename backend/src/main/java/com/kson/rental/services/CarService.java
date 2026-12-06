package com.kson.rental.services;

import com.kson.rental.dao.CarRepo;
import com.kson.rental.entities.Car;
import com.kson.rental.exceptions.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class CarService {

    private static final Logger logger = LoggerFactory.getLogger(CarService.class);
    private final CarRepo carRepo;

    @Autowired
    public CarService(CarRepo carRepo) {
        this.carRepo = carRepo;
    }

    public List<Car> getAllCars() {
        return carRepo.findAll();
    }

    public Car addCar(Car car) {
        Car savedCar = carRepo.save(car);
        logger.info("New car added: id={}, name={}, model={}", savedCar.getId(), savedCar.getName(), savedCar.getModel());
        return savedCar;
    }

    public Car updateCar(Car updatedCar) {
        Car existingCar = getCar(updatedCar.getId());
        existingCar.setName(updatedCar.getName());
        existingCar.setModel(updatedCar.getModel());
        existingCar.setPrice(updatedCar.getPrice());
        existingCar.setType(updatedCar.getType());
        existingCar.setFeature1(updatedCar.getFeature1());
        existingCar.setFeature2(updatedCar.getFeature2());
        existingCar.setFeature3(updatedCar.getFeature3());
        existingCar.setBooked(updatedCar.isBooked());
        return carRepo.save(existingCar);
    }

    @Transactional
    public void deleteCarById(Long id) {
        if (carRepo.existsById(id)) {
            carRepo.deleteById(id);
            logger.info("Car deleted: id={}", id);
        } else {
            logger.warn("Attempted to delete non-existing car: id={}", id);
            throw new NotFoundException(carNotFound(id));
        }
    }

    /**
     * @throws NotFoundException om bilen inte finns.
     */
    public Car getCar(Long id) {
        return carRepo.findById(id)
                .orElseThrow(() -> new NotFoundException(carNotFound(id)));
    }

    private static String carNotFound(Long id) {
        return "Bil med id " + id + " hittades inte.";
    }

    /**
     * Sparar bilens bild i databasen genom att uppdatera bilens image-fält.
     *
     * @param id   bilens id
     * @param file MultipartFile med bilens bild
     */
    public void saveCarImageToDb(long id, MultipartFile file) {
        try {
            Optional<Car> optionalCar = carRepo.findById(id);
            if (optionalCar.isPresent()) {
                Car car = optionalCar.get();
                car.setImage(file.getBytes());
                carRepo.save(car);
                logger.info("Image saved in DB for car id={}", id);
            } else {
                logger.error("Car with id {} not found to save image", id);
                throw new NotFoundException(carNotFound(id));
            }
        } catch (IOException e) {
            logger.error("Error saving image to DB for car id={}: {}", id, e.getMessage());
            throw new RuntimeException("Error uploading file", e);
        }
    }
}

package com.wigell.services;

import com.wigell.dao.BookingRepo;
import com.wigell.dao.CarRepo;
import com.wigell.dao.UserRepo;
import com.wigell.dto.CreateBookingRequest;
import com.wigell.dto.UpdateBookingRequest;
import com.wigell.entities.Booking;
import com.wigell.entities.Car;
import com.wigell.entities.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.wigell.exceptions.BadRequestException;
import com.wigell.exceptions.NotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepo bookingRepo;
    private final UserRepo userRepo;
    private final CarRepo carRepo;

    public BookingService(BookingRepo bookingRepo, UserRepo userRepo, CarRepo carRepo) {
        this.bookingRepo = bookingRepo;
        this.userRepo = userRepo;
        this.carRepo = carRepo;
    }

    /**
     * Hämtar alla bokningar.
     *
     * @return Lista över alla bokningar.
     */
    public List<Booking> myOrders() {
        return bookingRepo.findAll();
    }

    /**
     * Skapar en ny bokning (order av bil).
     * Kontrollerar att både kund och bil finns innan en ny bokning görs.
     *
     * @param userId  Id för den inloggade användaren som bokar (tas från principal, aldrig från klienten).
     * @param request Bil och datum för bokningen.
     * @return Det sparade bokningsobjektet.
     * @throws NotFoundException om kund eller bil inte hittas.
     */
    @Transactional
    public Booking orderCar(Long userId, CreateBookingRequest request) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new NotFoundException("Användare med id " + userId + " hittades inte."));
        Car car = carRepo.findById(request.carId())
                .orElseThrow(() -> new NotFoundException("Bil med id " + request.carId() + " hittades inte."));

        // Uppdatera kund och bil baserat på bokningen
        user.setNoOfOrders(user.getNoOfOrders() + 1);
        car.setBooked(true);

        // Skapa ny bokning
        Booking newBooking = new Booking(request.fromDate(), request.toDate(),
                userId, request.carId(), true);

        userRepo.save(user);
        carRepo.save(car);
        bookingRepo.save(newBooking);

        logger.info("New booking created: id={}", newBooking.getId());
        return newBooking;
    }

    /**
     * Uppdaterar en befintlig bokning med de nya uppgifterna.
     *
     * @param id             ID för den bokning som ska uppdateras.
     * @param bookingDetails Innehåller de fält som ska uppdateras.
     * @return Den uppdaterade bokningen.
     * @throws NotFoundException om bokningen inte hittas.
     */
    @Transactional
    public Booking updateOrder(long id, UpdateBookingRequest bookingDetails) {
        Booking existingBooking = getBookingById(id);

        // Uppdatera endast de fält som skickas med (kontrollera eventuella null-värden)
        if (bookingDetails.fromDate() != null) {
            existingBooking.setFromDate(bookingDetails.fromDate());
        }
        if (bookingDetails.toDate() != null) {
            existingBooking.setToDate(bookingDetails.toDate());
        }
        if (bookingDetails.userId() != null && bookingDetails.userId() != 0) {
            existingBooking.setUserId(bookingDetails.userId());
        }
        if (bookingDetails.carId() != null && bookingDetails.carId() != 0) {
            existingBooking.setCarId(bookingDetails.carId());
        }
        // Uppdatera active-flaggans värde (boolean)
        existingBooking.setActive(bookingDetails.active());

        Booking updatedBooking = bookingRepo.save(existingBooking);
        logger.info("Booking updated: id={}", updatedBooking.getId());
        return updatedBooking;
    }
    /**
     * När kund returnerar en bil sätter vi bokningens isActive till false.
     * Vi sätter även active-flaggen i car-entiteten till false.
     *
     * @param bookingId             ID för den bokning som ska uppdateras.
     * @return Den uppdaterade bokningen.
     * @throws NotFoundException om bokningen eller dess bil inte hittas.
     */
    @Transactional
    public Booking returnCar(long bookingId) {
        Booking booking = getBookingById(bookingId);

        // Sätt active-flaggan till false
        booking.setActive(false);

        // Frisläpp bilen
        Car car = carRepo.findById(booking.getCarId())
                .orElseThrow(() -> new NotFoundException(
                        "Bil med id " + booking.getCarId() + " hittades inte."));
        car.setBooked(false);
        carRepo.save(car);

        // Spara och returnera
        Booking updated = bookingRepo.save(booking);
        logger.info("Returnerade bil för booking id={}. active=false satt.", bookingId);
        return updated;
    }


    /**
     * Tar bort en bokning baserat på id.
     *
     * @param id ID för bokningen som ska tas bort.
     * @throws NotFoundException om bokningen inte finns.
     */
    @Transactional
    public void deleteBookingById(Long id) {
        Booking booking = getBookingById(id);
        long userId = booking.getUserId();

        Optional<User> optionalUser = userRepo.findById(userId);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            int current = user.getNoOfOrders();
            user.setNoOfOrders(Math.max(0, current - 1));
            userRepo.save(user);
            logger.info("Decremented noOfOrders for user id={}: {} → {}",
                    userId, current, user.getNoOfOrders());
        } else {
            logger.warn("User not found when deleting booking id={}: userId={}",
                    id, userId);
        }

        bookingRepo.deleteById(id);
        logger.info("Booking deleted: id={}", id);
    }



    /**
     * Hämtar alla bokningar.
     *
     * @return Lista över alla bokningar.
     */
    public List<Booking> getAllBookings() {
        return bookingRepo.findAll();
    }

    /**
     * Hämtar en bokning baserat på dess ID.
     *
     * @param id ID för bokningen som ska hämtas.
     * @return Bokningen.
     * @throws NotFoundException om bokningen inte finns.
     */
    public Booking getBookingById(Long id) {
        return bookingRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Bokning med id " + id + " hittades inte."));
    }

    /**
     * Hämtar en bokning åt en viss anropare. Finns bokningen inte blir det 404, och först därefter
     * kontrolleras ägarskapet (403), så att en saknad bokning aldrig döljs bakom 403.
     * Innehållet i andras bokningar lämnas aldrig ut.
     *
     * @param id       ID för bokningen.
     * @param callerId Id för den inloggade användaren.
     * @param isAdmin  Om anroparen är admin; admin får se alla bokningar.
     * @throws NotFoundException     om bokningen inte finns.
     * @throws AccessDeniedException om bokningen tillhör någon annan och anroparen inte är admin.
     */
    public Booking getBookingForCaller(Long id, Long callerId, boolean isAdmin) {
        Booking booking = getBookingById(id);
        if (!isAdmin && !booking.getUserId().equals(callerId)) {
            throw new AccessDeniedException("Bokningen tillhör en annan användare.");
        }
        return booking;
    }

    public List<Booking> getActiveBookings() {
        return bookingRepo.findByActive(true);
    }

    /**
     * Hämtar alla bokningar för en viss användare.
     *
     * @param userId det id som kopplas till bokningarna
     * @return lista med bokningar för den angivna användaren
     * @throws NotFoundException om användaren inte finns
     */
    @Transactional(readOnly = true)
    public List<Booking> getMyOrders(Long userId) {
        // Kontrollera att användaren finns
        if (!userRepo.existsById(userId)) {
            throw new NotFoundException("Användare med id " + userId + " hittades inte.");
        }

        // Hämta bokningar för användarens id
        return bookingRepo.findAllByUserId(userId);

    }


    /**
     * Hämtar bilar som inte har någon aktiv bokning som överlappar perioden.
     *
     * @throws BadRequestException om from ligger efter to.
     */
    public List<Car> getAvailableCars(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BadRequestException("Startdatum får inte ligga efter slutdatum.");
        }

        List<Car> allCars = carRepo.findAll();
        List<Booking> allBookings = bookingRepo.findAll();

        return allCars.stream()
                .filter(car -> isCarAvailable(car, from, to, allBookings))
                .toList();
    }

    private boolean isCarAvailable(Car car, LocalDate from, LocalDate to, List<Booking> bookings) {

        for (Booking booking : bookings) {

            // Hoppa över bokningar som gäller en annan bil
            if (!booking.getCarId().equals(car.getId())) continue;

            // Kolla datumöverlapp
            boolean overlaps =
                    !(booking.getToDate().isBefore(from) || booking.getFromDate().isAfter(to));

            if (overlaps && booking.isActive()) {
                return false; // bilen är upptagen
            }
        }

        return true; // inga krockar
    }




}

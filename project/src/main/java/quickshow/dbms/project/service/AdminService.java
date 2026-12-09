package quickshow.dbms.project.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import quickshow.dbms.project.exception.AuthenticationFailedException;
import quickshow.dbms.project.exception.DuplicateResourceException;

import org.springframework.transaction.annotation.Transactional;
import quickshow.dbms.project.dto.*;
import quickshow.dbms.project.model.*;
import quickshow.dbms.project.repository.*;
import quickshow.dbms.project.security.JwtService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AdminBookingRepository adminBookingRepository;
    private final MovieCastRepository movieCastRepository;
    private final AdminMovieRepository adminMovieRepository;
    private final AdminPaymentRepository adminPaymentRepository;
    private final AdminScreenRepository adminScreenRepository;
    private final AdminTheatreRepository adminTheatreRepository;

    public AdminService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AdminBookingRepository adminBookingRepository,
            MovieCastRepository movieCastRepository,
            AdminMovieRepository adminMovieRepository,
            AdminPaymentRepository adminPaymentRepository,
            AdminScreenRepository adminScreenRepository,
            AdminTheatreRepository adminTheatreRepository,
            AdminShowRepository adminShowRepository


    ) {

        this.adminRepository =
                adminRepository;

        this.passwordEncoder =
                passwordEncoder;

        this.jwtService =
                jwtService;
        this.adminBookingRepository = adminBookingRepository;
        this.movieCastRepository = movieCastRepository;
        this.adminMovieRepository = adminMovieRepository;
        this.adminPaymentRepository =  adminPaymentRepository;
        this.adminTheatreRepository = adminTheatreRepository;
        this.adminScreenRepository = adminScreenRepository;
    }


    // =========================================================
    // REGISTER ADMIN
    // =========================================================

    public void register(
            AdminRegisterRequestDTO request
    ) {

        Admin existingAdmin =
                adminRepository.findByEmail(
                        request.getEmail()
                );

        if (existingAdmin != null) {

            throw new DuplicateResourceException(
                    "Admin with this email already exists"
            );
        }

        String encodedPassword =
                passwordEncoder.encode(
                        request.getPassword()
                );

        adminRepository.createAdmin(
                request.getFirstName(),
                request.getMiddleName(),
                request.getLastName(),
                "ADMIN",
                encodedPassword,
                request.getEmail()
        );
    }


    // =========================================================
    // LOGIN ADMIN
    // =========================================================

    public AdminLoginResponseDTO login(
            String email,
            String password
    ) {

        Admin admin =
                adminRepository.findByEmail(
                        email
                );

        if (admin == null) {

            throw new AuthenticationFailedException(
                    "Invalid email or password"
            );
        }

        boolean passwordMatches =
                passwordEncoder.matches(
                        password,
                        admin.getPassword()
                );

        if (!passwordMatches) {

            throw new AuthenticationFailedException(
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateAdminToken(
                admin.getAdminId(),
                admin.getEmail(),
                (admin.getRole()==null)?"ADMIN":admin.getRole()
        );

        return new AdminLoginResponseDTO(
                admin.getAdminId(),
                admin.getFirstName(),
                admin.getLastName(),
                admin.getEmail(),
                admin.getRole(),
                token,
                "Admin login successful"
        );
    }

    // =========================================================
    // GET ALL BOOKINGS
    // =========================================================

    public List<AdminBookingListDTO> getAllBookings() {

        return adminBookingRepository.findAll();
    }


    // =========================================================
    // FILTER BY MOVIE
    // =========================================================

    public List<AdminBookingListDTO> getBookingsByMovie(
            Integer movieId
    ) {

        return adminBookingRepository.findByMovie(
                movieId
        );
    }


    // =========================================================
    // FILTER BY THEATRE
    // =========================================================

    public List<AdminBookingListDTO> getBookingsByTheatre(
            Integer theatreId
    ) {

        return adminBookingRepository.findByTheatre(
                theatreId
        );
    }


    // =========================================================
    // FILTER BY MOVIE + THEATRE
    // =========================================================

    public List<AdminBookingListDTO> getBookingsByMovieAndTheatre(
            Integer movieId,
            Integer theatreId
    ) {

        return adminBookingRepository.findByMovieAndTheatre(
                movieId,
                theatreId
        );
    }



    // =========================================================
    // GET CAST
    // =========================================================

    public List<MovieCast> getMovieCast(
            Integer movieId
    ) {

        return movieCastRepository.findByMovie(movieId);
    }


    // =========================================================
    // ADD ACTOR
    // =========================================================

    public String addActor(
            Integer movieId,
            String actor
    ) {

        // Movie must exist
        if (!movieCastRepository.movieExists(movieId)) {
            return "MOVIE_NOT_FOUND";
        }

        // Actor name must not be empty
        if (actor == null || actor.trim().isEmpty()) {
            return "INVALID_ACTOR";
        }

        actor = actor.trim();

        MovieCastId id = new MovieCastId();

        id.setMovieId(movieId);
        id.setActor(actor);

        // Same actor cannot be added twice
        if (movieCastRepository.existsById(id)) {
            return "ACTOR_EXISTS";
        }

        MovieCast movieCast = new MovieCast();

        movieCast.setId(id);

        movieCastRepository.create(movieCast);

        return "CREATED";
    }


    // =========================================================
    // DELETE ACTOR
    // =========================================================

    public boolean deleteActor(
            Integer movieId,
            String actor
    ) {

        MovieCastId id = new MovieCastId();

        id.setMovieId(movieId);
        id.setActor(actor);

        if (!movieCastRepository.existsById(id)) {
            return false;
        }

        int deleted =
                movieCastRepository.deleteById(id);

        return deleted > 0;
    }


    public List<MovieListDTO> getAllMovies() {

        return adminMovieRepository.findAllMovies();
    }

    public MovieDetailsDTO getMovieById(Integer movieId) {

        MovieDetailsDTO movie =
                adminMovieRepository.findMovieDetailsById(movieId);

        if (movie == null) {
            return null;
        }

        return movie;
    }

    public Movie createMovie(Movie movie) {

        if (movie == null) {
            throw new IllegalArgumentException(
                    "Movie cannot be null"
            );
        }

        Integer movieId =
                adminMovieRepository.createMovie(movie);

        movie.setMovieId(movieId);

        return movie;
    }

    public Movie updateMovie(
            Integer movieId,
            Movie movie
    ) {

        if (!adminMovieRepository.existsById(movieId)) {
            return null;
        }

        movie.setMovieId(movieId);

        adminMovieRepository.updateMovie(movie);

        return movie;
    }

    public String deleteMovie(Integer movieId) {

        if (!adminMovieRepository.existsById(movieId)) {
            return "NOT_FOUND";
        }

        if (adminMovieRepository.hasShows(movieId)) {
            return "HAS_SHOWS";
        }

        if (adminMovieRepository.hasCast(movieId)) {
            adminMovieRepository.deleteMovieCast(movieId);
        }

        int deleted =
                adminMovieRepository.deleteMovie(movieId);

        if (deleted == 0) {
            return "NOT_FOUND";
        }

        return "DELETED";
    }


    // =========================================================
    // GET ALL PAYMENTS
    // =========================================================

    public List<AdminPaymentDTO> getAllPayments() {

        return adminPaymentRepository.findAll();
    }


    // =========================================================
    // GET PAYMENT BY ID
    // =========================================================

    public AdminPaymentDTO getPaymentById(
            Integer paymentId
    ) {

        return adminPaymentRepository.findById(
                paymentId
        );
    }


    // =========================================================
    // FILTER BY THEATRE
    // =========================================================

    public List<AdminPaymentDTO> getPaymentsByTheatre(
            Integer theatreId
    ) {

        return adminPaymentRepository.findByTheatre(
                theatreId
        );
    }


    // =========================================================
    // FILTER BY PAYMENT STATUS
    // =========================================================

    public List<AdminPaymentDTO> getPaymentsByStatus(
            String paymentStatus
    ) {

        String status =
                parsePaymentStatus(
                        paymentStatus
                );

        return adminPaymentRepository.findByStatus(
                status
        );
    }


    // =========================================================
    // FILTER BY THEATRE + PAYMENT STATUS
    // =========================================================

    public List<AdminPaymentDTO> getPaymentsByTheatreAndStatus(
            Integer theatreId,
            String paymentStatus
    ) {

        String status =
                parsePaymentStatus(
                        paymentStatus
                );

        return adminPaymentRepository
                .findByTheatreAndStatus(
                        theatreId,
                        status
                );
    }


    // =========================================================
    // VALIDATE PAYMENT STATUS
    // =========================================================

    private String parsePaymentStatus(
            String value
    ) {

        if (value == null ||
                value.isBlank()) {

            throw new IllegalArgumentException(
                    "Payment status cannot be empty"
            );
        }

        try {

            return PaymentStatus
                    .valueOf(
                            value.toUpperCase()
                    )
                    .name();

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Invalid payment status: " + value
            );
        }
    }


    // =========================================================
    // GET ALL SCREENS OF THEATRE
    // =========================================================

    public List<AdminScreenDTO> getScreensByTheatre(
            Integer theatreId
    ) {

        return adminScreenRepository.findByTheatreId(
                theatreId
        );
    }


    // =========================================================
    // GET SCREEN BY ID
    // =========================================================

    public AdminScreenDTO getScreenById(
            Integer screenId
    ) {

        return adminScreenRepository.findById(
                screenId
        );
    }


    // =========================================================
    // CREATE SCREEN + SEATS
    // =========================================================

    @Transactional
    public AdminScreenDTO createScreen(
            Integer theatreId,
            AdminScreenDTO screen
    ) {

        /*
         * Theatre must exist.
         */

        if (!adminTheatreRepository.existsById(
                theatreId
        )) {

            return null;
        }


        /*
         * Validate row configuration.
         */

        if (!isValidRows(
                screen.getRows()
        )) {

            throw new IllegalArgumentException(
                    "Invalid seat row configuration"
            );
        }


        /*
         * The total number of generated seats must
         * equal the screen capacity.
         */

        int totalSeats = 0;

        for (SeatRowConfigDTO row : screen.getRows()) {

            totalSeats += row.getSeatCount();
        }

        if (totalSeats != screen.getCapacity()) {

            throw new IllegalArgumentException(
                    "Total seats in rows must equal screen capacity"
            );
        }


        /*
         * Create the screen first.
         */

        Integer screenId =
                adminScreenRepository.createScreen(
                        theatreId,
                        screen
                );


        /*
         * Now generate all physical seats.
         */

        adminScreenRepository.createSeats(
                screenId,
                screen.getRows()
        );


        /*
         * Return created screen.
         */

        return new AdminScreenDTO(
                screenId,
                screen.getName(),
                screen.getScreenType(),
                screen.getCapacity(),
                theatreId,
                screen.getRows()
        );
    }


    // =========================================================
    // VALIDATE ROW CONFIGURATION
    // =========================================================

    private boolean isValidRows(
            List<SeatRowConfigDTO> rows
    ) {

        if (rows == null || rows.isEmpty()) {
            return false;
        }

        Set<String> rowNames = new HashSet<>();

        for (SeatRowConfigDTO row : rows) {

            if (row == null) {
                return false;
            }

            if (row.getRowNo() == null ||
                    row.getRowNo().trim().isEmpty()) {

                return false;
            }

            if (row.getSeatCount() == null ||
                    row.getSeatCount() <= 0) {

                return false;
            }

            String rowName =
                    row.getRowNo().trim();

            if (!rowNames.add(rowName)) {

                return false;
            }
        }

        return true;
    }


    // =========================================================
    // UPDATE SCREEN
    // =========================================================

    public AdminScreenDTO updateScreen(
            Integer screenId,
            AdminScreenDTO screen
    ) {

        AdminScreenDTO existing =
                adminScreenRepository.findById(
                        screenId
                );

        if (existing == null) {
            return null;
        }

        /*
         * TheatreID is deliberately not changed.
         */

        adminScreenRepository.update(
                screenId,
                screen
        );

        return new AdminScreenDTO(
                screenId,
                screen.getName(),
                screen.getScreenType(),
                screen.getCapacity(),
                existing.getTheatreId(),
                null
        );
    }


    // =========================================================
    // DELETE SCREEN
    // =========================================================

    public String deleteScreen(
            Integer screenId
    ) {

        if (!adminScreenRepository.existsById(
                screenId
        )) {

            return "NOT_FOUND";
        }


        if (adminScreenRepository.hasShows(
                screenId
        )) {

            return "HAS_SHOWS";
        }


        if (adminScreenRepository.hasSeats(
                screenId
        )) {

            return "HAS_SEATS";
        }


        int deleted =
                adminScreenRepository.delete(
                        screenId
                );

        if (deleted == 0) {
            return "NOT_FOUND";
        }

        return "DELETED";
    }
    // =========================================================
    // GET ALL
    // =========================================================

    public List<TheatreListDTO> getAllTheatres() {

        return adminTheatreRepository.findAll();
    }


    // =========================================================
    // GET BY ID
    // =========================================================

    public TheatreListDTO getTheatreById(
            Integer theatreId
    ) {

        return adminTheatreRepository.findById(
                theatreId
        );
    }


    // =========================================================
    // CREATE
    // =========================================================

    public TheatreListDTO createTheatre(
            TheatreListDTO theatre
    ) {

        Integer theatreId =
                adminTheatreRepository.create(theatre);

        /*
         * TheatreListDTO has @AllArgsConstructor but
         * no setters shown in the uploaded file.
         *
         * Therefore create a new DTO containing
         * the generated ID.
         */

        return new TheatreListDTO(
                theatreId,
                theatre.getName(),
                theatre.getBuildingName(),
                theatre.getStreet(),
                theatre.getArea(),
                theatre.getCity(),
                theatre.getState(),
                theatre.getPinCode()
        );
    }


    // =========================================================
    // UPDATE
    // =========================================================

    public TheatreListDTO updateTheatre(
            Integer theatreId,
            TheatreListDTO theatre
    ) {

        if (!adminTheatreRepository.existsById(
                theatreId
        )) {
            return null;
        }

        adminTheatreRepository.update(
                theatreId,
                theatre
        );

        return new TheatreListDTO(
                theatreId,
                theatre.getName(),
                theatre.getBuildingName(),
                theatre.getStreet(),
                theatre.getArea(),
                theatre.getCity(),
                theatre.getState(),
                theatre.getPinCode()
        );
    }


    // =========================================================
    // DELETE
    // =========================================================

    public String deleteTheatre(
            Integer theatreId
    ) {

        if (!adminTheatreRepository.existsById(
                theatreId
        )) {
            return "NOT_FOUND";
        }

        /*
         * Do not delete a theatre which still has screens.
         */

        if (adminTheatreRepository.hasScreens(
                theatreId
        )) {
            return "HAS_SCREENS";
        }

        int deleted =
                adminTheatreRepository.delete(
                        theatreId
                );

        if (deleted == 0) {
            return "NOT_FOUND";
        }

        return "DELETED";
    }









}
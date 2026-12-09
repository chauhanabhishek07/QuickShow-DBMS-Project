package quickshow.dbms.project.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import quickshow.dbms.project.dto.MovieDetailsDTO;
import quickshow.dbms.project.dto.MovieListDTO;
import quickshow.dbms.project.model.Certificate;

import java.util.ArrayList;
import java.util.List;

@Repository
public class MovieRepository {

    private final JdbcTemplate jdbcTemplate;

    public MovieRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =========================================================
    // FIND MOVIES WITHIN 30 DAYS
    // =========================================================

    public List<MovieListDTO> findMoviesWithinThirtyDays() {

        String sql = """
                SELECT
                    MovieID,
                    Title,
                    Poster,
                    Genre,
                    IMDbRating
                FROM Movie
                WHERE ReleaseDate BETWEEN
                      DATE_SUB(CURDATE(), INTERVAL 30 DAY)
                      AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
                ORDER BY ReleaseDate
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new MovieListDTO(
                        rs.getInt("MovieID"),
                        rs.getString("Title"),
                        rs.getString("Poster"),
                        rs.getString("Genre"),
                        rs.getBigDecimal("IMDbRating")
                )
        );
    }


    // =========================================================
    // SEARCH MOVIES
    // =========================================================

    public List<MovieListDTO> searchMovies(
            String title,
            String language,
            Certificate certificate,
            String genre
    ) {

        StringBuilder sql = new StringBuilder("""
                SELECT
                    MovieID,
                    Title,
                    Poster,
                    Genre,
                    IMDbRating
                FROM Movie
                WHERE ReleaseDate BETWEEN
                      DATE_SUB(CURDATE(), INTERVAL 30 DAY)
                      AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
                """);

        List<Object> parameters = new ArrayList<>();

        if (title != null && !title.isBlank()) {
            sql.append(" AND Title LIKE ?");
            parameters.add("%" + title.trim() + "%");
        }

        if (language != null && !language.isBlank()) {
            sql.append(" AND Language = ?");
            parameters.add(language.trim());
        }

        if (certificate != null) {
            sql.append(" AND Certificate = ?");
            parameters.add(certificate.name());
        }

        if (genre != null && !genre.isBlank()) {
            sql.append(" AND Genre LIKE ?");
            parameters.add("%" + genre.trim() + "%");
        }

        sql.append(" ORDER BY ReleaseDate");

        return jdbcTemplate.query(
                sql.toString(),

                // Mapper directly inside repository
                (rs, rowNum) -> new MovieListDTO(
                        rs.getInt("MovieID"),
                        rs.getString("Title"),
                        rs.getString("Poster"),
                        rs.getString("Genre"),
                        rs.getBigDecimal("IMDbRating")
                ),

                parameters.toArray()
        );
    }


    // =========================================================
    // FIND MOVIE DETAILS
    // =========================================================

    public MovieDetailsDTO findMovieDetailsById(Integer movieId) {

        String movieSql = """
                SELECT
                    MovieID,
                    Title,
                    Poster,
                    Language,
                    Genre,
                    Duration,
                    ReleaseDate,
                    IMDbRating,
                    Certificate,
                    Director,
                    Description
                FROM Movie
                WHERE MovieID = ?
                """;

        List<MovieDetailsDTO> movies = jdbcTemplate.query(
                movieSql,

                // Mapper directly inside repository
                (rs, rowNum) -> new MovieDetailsDTO(
                        rs.getInt("MovieID"),
                        rs.getString("Title"),
                        rs.getString("Poster"),
                        rs.getString("Language"),
                        rs.getString("Genre"),
                        rs.getInt("Duration"),
                        rs.getDate("ReleaseDate") != null
                                ? rs.getDate("ReleaseDate").toLocalDate()
                                : null,
                        rs.getBigDecimal("IMDbRating"),
                        rs.getString("Certificate"),
                        rs.getString("Director"),
                        rs.getString("Description"),
                        null
                ),

                movieId
        );

        if (movies.isEmpty()) {
            return null;
        }

        MovieDetailsDTO movie = movies.get(0);


        // =========================================================
        // LOAD CAST
        // =========================================================

        String castSql = """
                SELECT Actor
                FROM MovieCast
                WHERE MovieID = ?
                ORDER BY Actor
                """;

        List<String> cast = jdbcTemplate.query(
                castSql,

                // Mapper directly inside repository
                (rs, rowNum) -> rs.getString("Actor"),

                movieId
        );


        // Create final DTO with cast
        return new MovieDetailsDTO(
                movie.getMovieId(),
                movie.getTitle(),
                movie.getPoster(),
                movie.getLanguage(),
                movie.getGenre(),
                movie.getDuration(),
                movie.getReleaseDate(),
                movie.getImdbRating(),
                movie.getCertificate(),
                movie.getDirector(),
                movie.getDescription(),
                cast
        );
    }
}


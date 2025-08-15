package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.dto.ScoreDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.entities.ScoreEntity;
import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.repositories.ScoreRepository;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import com.devsuperior.dsmovie.tests.ScoreFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class ScoreServiceTests {

    @InjectMocks
    private ScoreService service;

    @Mock
    private UserService userService;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private ScoreRepository scoreRepository;

    private ScoreDTO scoreDTO;
    private MovieEntity movie;
    private UserEntity user;
    private ScoreEntity score;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        scoreDTO = ScoreFactory.createScoreDTO();

        movie = MovieFactory.createMovieEntity();

        score = ScoreFactory.createScoreEntity();
    }

    @Test
    public void saveScoreShouldReturnMovieDTO() {
        when(userService.authenticated()).thenReturn(user);
        when(movieRepository.findById(scoreDTO.getMovieId())).thenReturn(Optional.of(movie));
        when(scoreRepository.saveAndFlush(any(ScoreEntity.class))).thenReturn(score);
        when(movieRepository.save(any(MovieEntity.class))).thenReturn(movie);

        MovieDTO result = service.saveScore(scoreDTO);

        assertNotNull(result);
        assertEquals(movie.getId(), result.getId());
        verify(scoreRepository, times(1)).saveAndFlush(any(ScoreEntity.class));
        verify(movieRepository, times(1)).save(any(MovieEntity.class));
    }

    @Test
    public void saveScoreShouldThrowResourceNotFoundExceptionWhenNonExistingMovieId() {
        when(userService.authenticated()).thenReturn(user);
        when(movieRepository.findById(scoreDTO.getMovieId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveScore(scoreDTO);
        });
    }
}

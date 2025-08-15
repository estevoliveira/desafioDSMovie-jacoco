package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.services.exceptions.DatabaseException;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(SpringExtension.class)
public class MovieServiceTests {
	
	@InjectMocks
	private MovieService service;

	@Mock
	private MovieRepository movieRepository;

	private Long existentId,noExistentId, idComErro;
	private PageImpl<MovieEntity> page;
	private MovieEntity movie;
	private MovieDTO dtoMovie;

	@BeforeEach
	void setUp() {
		existentId =1L;
		noExistentId = 100L;
		idComErro =3L;

		movie = MovieFactory.createMovieEntity();
		dtoMovie = MovieFactory.createMovieDTO();

		page = new PageImpl<>(List.of(movie));

		Mockito.when(movieRepository.searchByTitle(any(), (Pageable) any())).thenReturn(page);
		Mockito.when(movieRepository.findById(existentId)).thenReturn(Optional.of(movie));
		Mockito.when(movieRepository.findById(noExistentId)).thenThrow(ResourceNotFoundException.class);
		Mockito.when(movieRepository.save(any())).thenReturn(movie);
		Mockito.when(movieRepository.getReferenceById(noExistentId)).thenThrow(ResourceNotFoundException.class);
		Mockito.when(movieRepository.getReferenceById(existentId)).thenReturn(movie);
		Mockito.when(movieRepository.existsById(noExistentId)).thenThrow(ResourceNotFoundException.class);
		Mockito.when(movieRepository.existsById(existentId)).thenReturn(true);
		Mockito.when(movieRepository.existsById(idComErro)).thenReturn(true);
		Mockito.doNothing().when(movieRepository).deleteById(existentId);
		Mockito.doThrow(DatabaseException.class).when(movieRepository).deleteById(idComErro);

	}

	@Test
	public void findAllShouldReturnPagedMovieDTO() {
		Page<MovieDTO> result = service.findAll(movie.getTitle(), PageRequest.ofSize(5));
		Assertions.assertEquals(result.getSize(),1);
		Assertions.assertEquals(result.iterator().next().getTitle(),movie.getTitle());
	}
	
	@Test
	public void findByIdShouldReturnMovieDTOWhenIdExists() {
		MovieDTO result = service.findById(existentId);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(result.getId(),existentId);
	}
	
	@Test
	public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		Assertions.assertThrows(ResourceNotFoundException.class,()->{
			service.findById(noExistentId);
		});
	}
	
	@Test
	public void insertShouldReturnMovieDTO() {
		MovieDTO dto = service.insert(dtoMovie);
		Assertions.assertNotNull(dto);
		Assertions.assertEquals(dto.getTitle(),dtoMovie.getTitle());
		Assertions.assertEquals(dto.getCount(),dtoMovie.getCount());
		Assertions.assertEquals(dto.getScore(),dtoMovie.getScore());

	}
	
	@Test
	public void updateShouldReturnMovieDTOWhenIdExists() {
		MovieDTO dto = service.update(existentId,dtoMovie);
		Assertions.assertNotNull(dto);
		Assertions.assertEquals(dto.getId(),existentId);
		Assertions.assertEquals(dto.getTitle(),dtoMovie.getTitle());
	}

	@Test
	public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		Assertions.assertThrows(ResourceNotFoundException.class,()->{
			service.update(noExistentId,dtoMovie);
		});
	}
	
	@Test
	public void deleteShouldDoNothingWhenIdExists() {

		Assertions.assertDoesNotThrow(()->{
			service.delete(existentId);
		});
	}
	
	@Test
	public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		Assertions.assertThrows(ResourceNotFoundException.class,()->{
			service.delete(noExistentId);
		});
	}
	
	@Test
	public void deleteShouldThrowDatabaseExceptionWhenDependentId() {
		Assertions.assertThrows(DatabaseException.class,()->{
			service.delete(idComErro);
		});
	}
}

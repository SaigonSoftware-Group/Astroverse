package com.content.content_service.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.content.content_service.models.GenreEntity;
import com.content.content_service.repositories.GenreRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenreService {
  private final GenreRepository genreRepository;

  public GenreEntity createGenre(GenreEntity genre) {
    return genreRepository.save(genre);
  }
  public GenreEntity getGenreById(String id) {
    return genreRepository.findOneById(id);
  }
  public List<GenreEntity> getAllGenres() {
    return genreRepository.findAll();
  }
  public void deleteAllGenres() {
    genreRepository.deleteAll();
  }

}

package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.Language;

@Repository
public interface LanguageRepository extends JpaRepository<Language,Long> {

	boolean existsByLanguageNameIgnoreCase(String languageName);

}

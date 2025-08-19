package com.ticketing.repository;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ticketing.model.ImageModel;

@Transactional
@Repository("imageRepository")
public interface ImageRepository extends JpaRepository<ImageModel, Long> {

	    ImageModel findByName(String name);
}

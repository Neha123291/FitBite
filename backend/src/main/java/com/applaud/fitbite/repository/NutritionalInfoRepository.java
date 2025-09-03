package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.NutritionalInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NutritionalInfoRepository extends JpaRepository<NutritionalInformation, Integer> {
    List<NutritionalInformation> getAllByItemId(String itemId);

    @Query("SELECT ni, mi.itemShortDesc FROM NutritionalInformation ni JOIN MenuItem mi ON ni.itemId = mi.itemId WHERE ni.itemId = :itemId")
    List<Object[]> findNutritionWithDescriptionByItemId(String itemId);
}

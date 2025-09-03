package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.NutritionalInformationDTO;
import com.applaud.fitbite.model.NutritionalInformation;
import com.applaud.fitbite.repository.NutritionalInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for handling nutritional information.
 */
@Service
public class NutritionalInfoService {

    private final NutritionalInfoRepository nutritionalInfoRepository;

    @Autowired
    public NutritionalInfoService(NutritionalInfoRepository nutritionalInfoRepository) {
        this.nutritionalInfoRepository = nutritionalInfoRepository;
    }

    /**
     * Fetch nutritional information by ID.
     *
     * @param id Nutritional information ID.
     * @return Optional of NutritionalInformation.
     */
    public Optional<NutritionalInformation> getNutritionById(Integer id) {

        return Optional.ofNullable(nutritionalInfoRepository.getById(id));
    }

    /**
     * Fetch nutritional information by item ID along with its ingredients.
     *
     * @param itemId Item ID.
     * @return Optional of NutritionalInformationDTO.
     */
    public Optional<NutritionalInformationDTO> getNutritionByItemId(String itemId) {
        if (itemId == null || itemId.isEmpty()) {
            return Optional.empty();
        }
        List<Object[]> results = nutritionalInfoRepository.findNutritionWithDescriptionByItemId(itemId);

        if (results.isEmpty()) {
            return Optional.empty();
        }

        Object[] row = results.get(0);
        NutritionalInformation nutrition = (NutritionalInformation) row[0];
        String ingredients = (String) row[1];

        NutritionalInformationDTO response = new NutritionalInformationDTO();
        response.setIngredients(ingredients);
        response.setId(nutrition.getId());
        response.setItemId(nutrition.getItemId());
        response.setCalories(nutrition.getCalories());
        response.setTotalFat(nutrition.getTotalFat());
        response.setSaturatedFat(nutrition.getSaturatedFat());
        response.setTransFat(nutrition.getTransFat());
        response.setCholesterol(nutrition.getCholesterol());
        response.setSodium(nutrition.getSodium());
        response.setTotalCarbohydrates(nutrition.getTotalCarbohydrates());
        response.setDietaryFiber(nutrition.getDietaryFiber());
        response.setSugars(nutrition.getSugars());
        response.setProtein(nutrition.getProtein());
        response.setVitaminA(nutrition.getVitaminA());
        response.setVitaminC(nutrition.getVitaminC());
        response.setCalcium(nutrition.getCalcium());
        response.setIron(nutrition.getIron());



        return Optional.of(response);
    }
}

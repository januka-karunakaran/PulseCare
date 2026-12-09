package com.hospital.backend.service.support;

import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class DietaryMealOrderService {

    public void assertMealCompatible(Set<String> patientAllergens, Set<String> mealIngredients) {
        for (String allergen : patientAllergens) {
            if (mealIngredients.contains(allergen)) {
                throw new IllegalStateException("Meal blocked due to patient allergy/restriction: " + allergen);
            }
        }
    }
}

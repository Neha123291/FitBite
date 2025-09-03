package com.applaud.fitbite.services;

import com.applaud.fitbite.dto.MealUpdateRequest;
import com.applaud.fitbite.exceptions.ResourceNotFoundException;
import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.model.UserCalorieDetails;
import com.applaud.fitbite.model.UserProfile;
import com.applaud.fitbite.repository.MenuItemRepository;
import com.applaud.fitbite.repository.UserCalorieDetailsRepository;
import com.applaud.fitbite.repository.UserProfileRepository;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.responses.MealItemsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealServiceTest {

    @InjectMocks
    private MealService mealService;

    @Mock
    private UserCalorieDetailsRepository calorieRepo;

    @Mock
    private MenuItemRepository menuRepo;

    @Mock
    private UserProfileRepository userRepo;

    private UserProfile mockUser;
    private UserCalorieDetails mockMeal;
    private MealUpdateRequest updateRequest;

    private static final long TEST_USER_ID = 1L;
    private static final long INVALID_USER_ID = 2L;
    private static final LocalDate TEST_DATE = LocalDate.of(2025, 3, 21);
    private static final String MEAL_TYPE_LUNCH = "Lunch";
    private static final String MEAL_TYPE_DINNER = "Dinner";
    private static final double CALORIE_VALUE = 600d;
    private static final List<String> TEST_ITEM_NAMES = Arrays.asList("Rice", "Salad");

    @BeforeEach
    void setUp() {
        mockUser = new UserProfile();
        mockUser.setUserId(TEST_USER_ID);

        mockMeal = new UserCalorieDetails();
        mockMeal.setUserProfile(mockUser);
        mockMeal.setDate(TEST_DATE);
        mockMeal.setMealType(MEAL_TYPE_LUNCH);

        updateRequest = new MealUpdateRequest();
        updateRequest.setUserId(TEST_USER_ID);
        updateRequest.setDate(TEST_DATE);
        updateRequest.setMealType(MEAL_TYPE_LUNCH);
        updateRequest.setTotalCalorie(CALORIE_VALUE);
        updateRequest.setItemNames(TEST_ITEM_NAMES);
    }

    @Test
    void getItemNames_ValidRequest_ShouldReturnSuccess() {
        List<String> items = Arrays.asList("Pasta", "Salad");

        when(calorieRepo.findItemNamesByUserIdAndDateAndMealType(any(), any(), any()))
                .thenReturn(items);

        GenericResponse response = mealService.getItemNames(TEST_USER_ID, LocalDate.now(), MEAL_TYPE_LUNCH);

        assertTrue(response.isSuccess());
        assertEquals("Meal records found", response.getMessage());
        assertTrue(response.getData() instanceof MealItemsResponse);
    }

    @Test
    void getItemNames_NoDataFound_ShouldReturnError() {
        when(calorieRepo.findItemNamesByUserIdAndDateAndMealType(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        GenericResponse response = mealService.getItemNames(INVALID_USER_ID, LocalDate.now(), MEAL_TYPE_DINNER);

        assertFalse(response.isSuccess());
    }

    @Test
    void updateMeal_NewMeal_ShouldCreateAndSave() {
        when(userRepo.findById(TEST_USER_ID)).thenReturn(Optional.of(mockUser));
        when(calorieRepo.findByUserIdAndDateAndMealType(any(), any(), any())).thenReturn(null);
        when(menuRepo.findDistinctByItemNames(any())).thenReturn(List.of(new MenuItem()));

        GenericResponse response = mealService.updateMeal(updateRequest);

        assertTrue(response.isSuccess());
        verify(calorieRepo, times(1)).save(any(UserCalorieDetails.class));
    }

    @Test
    void updateMeal_InvalidUser_ShouldThrowException() {
        when(userRepo.findById(TEST_USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mealService.updateMeal(updateRequest));
    }

    @Test
    void updateMeal_InvalidItems_ShouldReturnError() {
        when(userRepo.findById(TEST_USER_ID)).thenReturn(Optional.of(mockUser));
        when(calorieRepo.findByUserIdAndDateAndMealType(any(), any(), any())).thenReturn(mockMeal);
        when(menuRepo.findDistinctByItemNames(any())).thenReturn(Collections.emptyList());

        GenericResponse response = mealService.updateMeal(updateRequest);

        assertFalse(response.isSuccess());
        assertEquals("Menu Items not found for itemNames: [Rice, Salad]", response.getMessage());
    }

    @Test
    void updateMeal_EmptyItemNames_ShouldClearMenuItems() {
        updateRequest.setItemNames(new ArrayList<>());
        mockMeal.setMenuItems(new HashSet<>(List.of(new MenuItem())));

        when(userRepo.findById(TEST_USER_ID)).thenReturn(Optional.of(mockUser));
        when(calorieRepo.findByUserIdAndDateAndMealType(any(), any(), any())).thenReturn(mockMeal);

        GenericResponse response = mealService.updateMeal(updateRequest);

        assertTrue(response.isSuccess());
        assertTrue(mockMeal.getMenuItems().isEmpty());
    }
}

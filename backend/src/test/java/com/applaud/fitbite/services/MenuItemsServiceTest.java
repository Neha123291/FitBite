package com.applaud.fitbite.services;

import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.repository.MenuItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuItemsServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private MenuItemsService menuItemsService;

    private List<MenuItem> mockMenuItems;
    private MenuItem mockMenuItem;

    private static final String VALID_ITEM_ID = "1";
    private static final String INVALID_ITEM_ID = "99";
    private static final int VALID_LOC_ID = 101;
    private static final int INVALID_LOC_ID = 999;
    private static final int VALID_MEAL_PERIOD_ID = 2;
    private static final int INVALID_MEAL_PERIOD_ID = 999;
    private static final int EXPECTED_MENU_ITEM_COUNT = 2;
    private static final LocalDate TEST_DATE = LocalDate.of(2025, 3, 20);
    private static final String VALID_DATE_STRING = "2025-03-20";
    private static final String INVALID_DATE_STRING = "invalid-date";

    @BeforeEach
    void setUp() {
        mockMenuItem = new MenuItem();
        mockMenuItem.setItemId(VALID_ITEM_ID);
        mockMenuItem.setItemName("Pasta");
        mockMenuItem.setPrice(new BigDecimal("500"));

        MenuItem mockMenuItem2 = new MenuItem();
        mockMenuItem2.setItemId("2");
        mockMenuItem2.setItemName("Salad");
        mockMenuItem2.setPrice(new BigDecimal("200"));

        mockMenuItems = List.of(mockMenuItem, mockMenuItem2);
    }

    @Test
    void getAllMenuItems_ShouldReturnListOfMenuItems() {
        when(menuItemRepository.findAll()).thenReturn(mockMenuItems);

        List<MenuItem> result = menuItemsService.getAllMenuItems();

        assertNotNull(result);
        assertEquals(EXPECTED_MENU_ITEM_COUNT, result.size());
        verify(menuItemRepository, times(1)).findAll();
    }

    @Test
    void getMenuItemById_ValidId_ShouldReturnMenuItem() {
        when(menuItemRepository.getByItemId(VALID_ITEM_ID))
                .thenReturn(Optional.of(mockMenuItem));

        Optional<MenuItem> result = menuItemsService.getMenuItemById(VALID_ITEM_ID);

        assertTrue(result.isPresent());
        assertEquals("Pasta", result.get().getItemName());
        verify(menuItemRepository).getByItemId(VALID_ITEM_ID);
    }

    @Test
    void getMenuItemById_InvalidId_ShouldReturnEmpty() {
        when(menuItemRepository.getByItemId(INVALID_ITEM_ID))
                .thenReturn(Optional.empty());

        Optional<MenuItem> result = menuItemsService.getMenuItemById(INVALID_ITEM_ID);

        assertFalse(result.isPresent());
        verify(menuItemRepository).getByItemId(INVALID_ITEM_ID);
    }

    @Test
    void getMenusByLocationId_ValidLocationId_ShouldReturnMenuItems() {
        when(menuItemRepository.getAllByDiningLocation_LocationId(VALID_LOC_ID))
                .thenReturn(Optional.of(mockMenuItems));

        Optional<List<MenuItem>> result = menuItemsService.getMenusByLocationId(VALID_LOC_ID);

        assertTrue(result.isPresent());
        assertEquals(EXPECTED_MENU_ITEM_COUNT, result.get().size());
        verify(menuItemRepository).getAllByDiningLocation_LocationId(VALID_LOC_ID);
    }

    @Test
    void getMenusByLocationId_InvalidLocationId_ShouldReturnEmpty() {
        when(menuItemRepository.getAllByDiningLocation_LocationId(INVALID_LOC_ID))
                .thenReturn(Optional.empty());

        Optional<List<MenuItem>> result = menuItemsService.getMenusByLocationId(INVALID_LOC_ID);

        assertFalse(result.isPresent());
        verify(menuItemRepository).getAllByDiningLocation_LocationId(INVALID_LOC_ID);
    }

    @Test
    void getMenusByLocationIdAndDate_ValidInputs_ShouldReturnMenuItems() {
        Optional<List<MenuItem>> expectedMenuItems = Optional.of(mockMenuItems);

        when(menuItemRepository.getAllByLocationIdAndAssignedDate(
                VALID_LOC_ID,
                TEST_DATE
        )).thenReturn(expectedMenuItems);
        Optional<List<MenuItem>> result = menuItemsService
                .getMenusByLocationIdAndDate(VALID_LOC_ID, VALID_DATE_STRING);
        assertTrue(result.isPresent());
        assertEquals(EXPECTED_MENU_ITEM_COUNT, result.get().size());

        verify(menuItemRepository).getAllByLocationIdAndAssignedDate(
                VALID_LOC_ID,
                TEST_DATE
        );
    }

    @Test
    void getMenusByLocationIdAndDate_InvalidDate_ShouldReturnEmpty() {
        Optional<List<MenuItem>> result = menuItemsService
                .getMenusByLocationIdAndDate(VALID_LOC_ID, INVALID_DATE_STRING);

        assertFalse(result.isPresent());
        verify(menuItemRepository, never())
                .getAllByLocationIdAndAssignedDate(any(), any());
    }

    @Test
    void getMenusByLocationIdAndDate_NoDate_ShouldReturnMenuItems() {
        when(menuItemRepository.getAllByDiningLocation_LocationId(VALID_LOC_ID))
                .thenReturn(Optional.of(mockMenuItems));

        Optional<List<MenuItem>> result = menuItemsService
                .getMenusByLocationIdAndDate(VALID_LOC_ID, null);

        assertTrue(result.isPresent());
        assertEquals(EXPECTED_MENU_ITEM_COUNT, result.get().size());
        verify(menuItemRepository).getAllByDiningLocation_LocationId(VALID_LOC_ID);
    }

    @Test
    void getByLocationAndPeriod_Valid_ReturnsItems() {
        Optional<List<MenuItem>> expectedMenuItems = Optional.of(mockMenuItems);
        var repoCall=menuItemRepository.getAllByDiningLocation_LocationIdAndMealPeriodId(
                VALID_LOC_ID,
                VALID_MEAL_PERIOD_ID
        );
        when(repoCall).thenReturn(expectedMenuItems);
        Optional<List<MenuItem>> result = menuItemsService.getMenusByLocationAndPeriod(
                VALID_LOC_ID, VALID_MEAL_PERIOD_ID
        );
        assertTrue(result.isPresent());
        assertEquals(EXPECTED_MENU_ITEM_COUNT, result.get().size());

        verify(menuItemRepository)
                .getAllByDiningLocation_LocationIdAndMealPeriodId(
                        VALID_LOC_ID,
                        VALID_MEAL_PERIOD_ID
                );
    }

    @Test
    void getByLocationAndPeriod_Invalid_ReturnEmpty() {
        int locationId = VALID_LOC_ID;
        int mealPeriodId = INVALID_MEAL_PERIOD_ID;
        Optional<List<MenuItem>> expectedResult = Optional.empty();
        var repoCall = menuItemRepository.getAllByDiningLocation_LocationIdAndMealPeriodId(
                locationId,
                mealPeriodId
        );
        when(repoCall).thenReturn(expectedResult);
        Optional<List<MenuItem>> actualResult =
                menuItemsService.getMenusByLocationAndPeriod(locationId, mealPeriodId);
        assertFalse(actualResult.isPresent());

        verify(menuItemRepository)
                .getAllByDiningLocation_LocationIdAndMealPeriodId(locationId, mealPeriodId);
    }

    @Test
    void deleteMenuItem_ValidId_ShouldDeleteMenuItem() {
        doNothing().when(menuItemRepository).deleteById(VALID_ITEM_ID);

        menuItemsService.deleteMenuItem(VALID_ITEM_ID);

        verify(menuItemRepository).deleteById(VALID_ITEM_ID);
    }
}
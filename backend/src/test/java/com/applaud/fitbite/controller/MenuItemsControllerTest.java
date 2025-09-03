package com.applaud.fitbite.controller;

import com.applaud.fitbite.config.Scheduler;
import com.applaud.fitbite.dto.MenuItemRequest;
import com.applaud.fitbite.model.MenuItem;
import com.applaud.fitbite.services.MenuItemsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuItemsControllerTest {

    private static final Logger logger = LoggerFactory.getLogger(Scheduler.class);

    private static final Integer TEST_LOCATION_ID = 1;
    private static final String TEST_DATE_STRING = "2025-03-19";
    private static final String TEST_ITEM_ID_1 = "1";
    private static final String TEST_ITEM_ID_2 = "2";
    private static final String TEST_ITEM_NAME_1 = "Pasta";
    private static final String TEST_ITEM_NAME_2 = "Salad";
    private static final BigDecimal TEST_PRICE_1 = new BigDecimal("500");
    private static final BigDecimal TEST_PRICE_2 = new BigDecimal("200");
    private static final int EXPECTED_MENU_COUNT = 2;

    @Mock
    private MenuItemsService menuItemsService;

    @InjectMocks
    private MenuItemController menuItemController;

    private List<MenuItem> mockMenuItems;

    @BeforeEach
    void setUp() {
        MenuItem menuItem1 = new MenuItem();
        menuItem1.setItemId(TEST_ITEM_ID_1);
        menuItem1.setItemName(TEST_ITEM_NAME_1);
        menuItem1.setPrice(TEST_PRICE_1);

        MenuItem menuItem2 = new MenuItem();
        menuItem2.setItemId(TEST_ITEM_ID_2);
        menuItem2.setItemName(TEST_ITEM_NAME_2);
        menuItem2.setPrice(TEST_PRICE_2);

        mockMenuItems = List.of(menuItem1, menuItem2);
    }

    /** Test should return 200 OK with menu items when a valid location ID and date are provided */
    @Test
    void getMenusByLocationIdAndDate_ValidIdAndDate_ShouldReturnMenuItems() {
        Optional<List<MenuItem>> menuItemsOptional = Optional.of(mockMenuItems);
        when(menuItemsService.getMenusByLocationIdAndDate(TEST_LOCATION_ID, TEST_DATE_STRING))
                .thenReturn(menuItemsOptional);
        ResponseEntity<List<MenuItem>> response = getResponseForValidLocationAndDate();
        List<MenuItem> menuItems = response.getBody();
        logger.info("Response: {}", menuItems);
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(menuItems);
        assertFalse(menuItems.isEmpty());

        verify(menuItemsService, times(1))
                .getMenusByLocationIdAndDate(TEST_LOCATION_ID, TEST_DATE_STRING);
    }

    private ResponseEntity<List<MenuItem>> getResponseForValidLocationAndDate() {
        return menuItemController.getMenusByLocationIdAndDate(TEST_LOCATION_ID, TEST_DATE_STRING);
    }

    /** Test should return an empty list if no menu items are found for the given location ID and date */
    @Test
    void getMenusByLocationIdAndDate_NoMenusFound_ShouldReturnEmptyList() {
        when(menuItemsService.getMenusByLocationIdAndDate(TEST_LOCATION_ID, TEST_DATE_STRING))
                .thenReturn(Optional.empty());
        ResponseEntity<List<MenuItem>> response = getResponseForLocationAndDate();
        List<MenuItem> menuItems = response.getBody();
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(menuItems);
        assertTrue(menuItems.isEmpty());

        verify(menuItemsService, times(1))
                .getMenusByLocationIdAndDate(TEST_LOCATION_ID, TEST_DATE_STRING);
    }

    private ResponseEntity<List<MenuItem>> getResponseForLocationAndDate() {
        return menuItemController.getMenusByLocationIdAndDate(TEST_LOCATION_ID, TEST_DATE_STRING);
    }
    /** Test should return menu items when date is not provided (default behavior) */
    @Test
    void getMenusByLocationIdAndDate_NoDateProvided_ShouldReturnMenuItems() {
        when(menuItemsService.getMenusByLocationIdAndDate(TEST_LOCATION_ID, null))
                .thenReturn(Optional.of(mockMenuItems));
        ResponseEntity<List<MenuItem>> response = menuItemController
                .getMenusByLocationIdAndDate(TEST_LOCATION_ID, null);
        List<MenuItem> menuItems = response.getBody();

        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(menuItems);
        assertEquals(EXPECTED_MENU_COUNT, menuItems.size());

        verify(menuItemsService, times(1))
                .getMenusByLocationIdAndDate(TEST_LOCATION_ID, null);
    }

    /** Test should return 400 Bad Request when the location ID is null */
    @Test
    void getMenusByLocationIdAndDate_NullId_ShouldThrowException() {
        String expectedMessage = "Location ID cannot be null";
        Integer nullLocationId = null;
        Executable action = () -> menuItemController.getMenusByLocationIdAndDate(nullLocationId, TEST_DATE_STRING);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, action);
        assertEquals(expectedMessage, exception.getMessage());
        verify(menuItemsService, never()).getMenusByLocationIdAndDate(any(), any());
    }
    /** Test should return list of all menu items
     *
     */
    @Test
    void getAllMenuItems_ShouldReturnList() {
        when(menuItemsService.getAllMenuItems()).thenReturn(mockMenuItems);

        List<MenuItem> result = menuItemController.getAllMenuItems();

        assertNotNull(result);
        assertEquals(EXPECTED_MENU_COUNT, result.size());
        verify(menuItemsService, times(1)).getAllMenuItems();
    }

    /** Test should return 200 OK with menu item when a valid ID is provided
     *
     */
    @Test
    void getMenuItemById_ValidId_ShouldReturnMenuItem() {
        when(menuItemsService.getMenuItemById("1")).thenReturn(Optional.of(mockMenuItems.get(0)));

        ResponseEntity<MenuItem> response = menuItemController.getMenuItemById("1");

        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals("Pasta", response.getBody().getItemName());
        verify(menuItemsService, times(1)).getMenuItemById("1");
    }

    /** Test should return 404 Not Found when menu item ID does not exist
     *
     */
    @Test
    void getMenuItemById_InvalidId_ShouldReturnNotFound() {
        when(menuItemsService.getMenuItemById("999")).thenReturn(Optional.empty());

        ResponseEntity<MenuItem> response = menuItemController.getMenuItemById("999");

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(menuItemsService, times(1)).getMenuItemById("999");
    }

    /** Test should return 200 OK with menu items when valid location and meal period are provided
     *
     */
    @Test
    void getMenuByPeriodAndLocation_ValidRequest_ShouldReturnList() {
        MenuItemRequest request = new MenuItemRequest();
        request.setLocationId(1);
        request.setMealPeriodId(EXPECTED_MENU_COUNT);

        when(menuItemsService.getMenusByLocationAndPeriod(1, EXPECTED_MENU_COUNT)).thenReturn(Optional.of(mockMenuItems));

        ResponseEntity<List<MenuItem>> response = menuItemController.getMenuByPeriodAndLocation(request);

        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals(EXPECTED_MENU_COUNT, response.getBody().size());
        verify(menuItemsService, times(1)).getMenusByLocationAndPeriod(1, EXPECTED_MENU_COUNT);
    }

    /** Test should return the created menu item
     *
     */
    @Test
    void createMenuItem_ShouldReturnCreatedMenuItem() {
        MenuItem newItem = new MenuItem();
        newItem.setItemId("3");
        newItem.setItemName("Burger");
        newItem.setPrice(new BigDecimal("300"));

        when(menuItemsService.saveMenuItem(newItem)).thenReturn(newItem);

        MenuItem result = menuItemController.createMenuItem(newItem);

        assertEquals("Burger", result.getItemName());
        verify(menuItemsService, times(1)).saveMenuItem(newItem);
    }
    /** Test should return 204 No Content when a menu item is successfully deleted
     *
     */
    @Test
    void deleteMenuItem_ValidId_ShouldReturnNoContent() {
        doNothing().when(menuItemsService).deleteMenuItem("1");

        ResponseEntity<Void> response = menuItemController.deleteMenuItem("1");

        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatusCodeValue());
        verify(menuItemsService, times(1)).deleteMenuItem("1");
    }
}
package com.applaud.fitbite.config;

import com.applaud.fitbite.builder.*;
import com.applaud.fitbite.model.*;
import com.applaud.fitbite.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class Scheduler {

    private static final Logger logger = LoggerFactory.getLogger(Scheduler.class);
    private final DiningLocationRepository diningLocationRepository;
    private final MealPeriodRepository mealPeriodRepository;
    private final MenuItemRepository menuItemRepository;
    private final AllergenTypeRepository allergenTypeRepository;
    private final DietaryPreferenceRepository dietaryPreferenceRepository;


    //     Constructor-based Dependency Injection for Dining Location and Meal Period
    public Scheduler(DiningLocationRepository diningLocationRepository, MealPeriodRepository mealPeriodRepository, MenuItemRepository menuItemRepository, AllergenTypeRepository allergenTypeRepository, DietaryPreferenceRepository dietaryPreferenceRepository) {
        this.diningLocationRepository = diningLocationRepository;
        this.mealPeriodRepository = mealPeriodRepository;
        this.menuItemRepository = menuItemRepository;
        this.allergenTypeRepository = allergenTypeRepository;
        this.dietaryPreferenceRepository = dietaryPreferenceRepository;
    }


    private final int SECONDS_IN_MILLISECONDS = 1000;

    private final int one = 1;
    private final String url = "https://dal.campusdish.com/LocationsAndMenus";

    /**
     * Cron job triggers this method every 15 minutes from 6 AM to 10 PM.
     * The database is updated in the mentioned timeframe to persist scrapped data from <a href="https://dal.campusdish.com/en/">campdish.com</a>.
     */
    @Scheduled(cron = "0 */15 6-22 * * *")
    public void updateDatabase() {
        try {

            long currentTime = System.currentTimeMillis() / SECONDS_IN_MILLISECONDS;
            logger.info("\u001B[32m[Database Scheduler Triggered]\u001B[0m Fixed delay task - {}", currentTime);
            Document document = Jsoup.connect(this.url).get();

            Element locationList = document.getElementById("locationList");
            Element locations = locationList.getElementsByClass("locations").first();
            Elements scripts = locations.getElementsByTag("script");

            Elements elements = Objects.requireNonNull(Objects.requireNonNull(scripts));
            String data = Objects.requireNonNull(elements.first()).data();

            Pattern jsonPatternRecogniser = Pattern.compile("model:\\s*(\\{.*})");

            Matcher matcher = jsonPatternRecogniser.matcher(data);

            if (matcher.find()) {
                String jsonString = matcher.group(one);
                // Parse and format JSON properly
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(jsonString);

                // Extract "locations" array from JSON
                JsonNode locationsArray = jsonNode.get("Locations");
                List<DiningLocation> diningLocationList = DiningLocationBuilder.buildArray(locationsArray);

                // Save extracted locations to MySQL
                if (!diningLocationList.isEmpty()) {
                    diningLocationRepository.saveAll(diningLocationList);
                    logger.info("Successfully stored {} dining locations into MySQL", diningLocationList.size());
                } else {
                    logger.warn("No locations found to store in MySQL.");
                }
                // Iterate through Location URLs and call updateEntityOf()
                for (DiningLocation location : diningLocationList) {
                    String locationUrl = location.getLocationUrl();
                    if (locationUrl != null && !locationUrl.isEmpty()) {
                        try {
                            logger.info("Updating entity for Location URL: {}", locationUrl);
                            updateEntityOf(locationUrl);
                        } catch (Exception e) {
                            logger.error("Failed to fetch data for: {} - Error: {}", locationUrl, e.getMessage(), e);
                        }
                    }
                }

            }
        } catch (Exception ex) {
            logger.error("Error while updating database: {}", ex.getMessage(), ex);
        }
    }


    /**
     * Fetches and processes menu items from a given path.
     */
    public void updateEntityOf(String path) throws IOException {
        if (path.startsWith("/")) {
            /*Remove prefixing / */
            path = path.substring(1);
        }
        // Remove "LocationsAndMenus/" prefix if it exists
        path = path.replaceFirst("^LocationsAndMenus/", "");
        String url = this.url + "/" + path;
        Document document = Jsoup.connect(url).get();
        logger.info("Reading Menu item from {}", url);
        Element mainContent = Objects.requireNonNull(document.getElementById("mainContent"));
        Element rowMenus = Objects.requireNonNull(mainContent.getElementsByClass("row-menus").first());
        Elements elements = rowMenus.getElementsByTag("script");
        Element element = elements.stream().filter((item) -> item.attributes().hasKey("type")).findFirst().get();

        String data = element.data();
        Pattern jsonPatternRecogniser = Pattern.compile("model:\\s*(\\{.*})");

        Matcher matcher = jsonPatternRecogniser.matcher(data);

        if (matcher.find()) {
            String jsonString = matcher.group(one);
            // Parse and format JSON properly
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            int locationId = jsonNode.get("Menu").get("LocationId").asInt();
            DiningLocation diningLocation = this.diningLocationRepository.getByLocationId(locationId);
            // Extract "Meal Period" array from JSON
            JsonNode mealPeriodsArray = jsonNode.get("Menu").get("MenuPeriods");
            List<MealPeriod> mealPeriodList = this.mealPeriodRepository.findAll();
            if (mealPeriodList.isEmpty()) {
                logger.info("MealPeriods list is empty. Updating MealPeriods.");
                mealPeriodList = MealPeriodBuilder.buildArray(mealPeriodsArray, diningLocation);
                this.mealPeriodRepository.saveAll(mealPeriodList);
            }
            // Extract "Menu Items" array from JSON
            JsonNode menuItemsArray = jsonNode.get("Menu").get("MenuProducts");
            List<MenuItem> menuItemList = MenuItemBuilder.buildArray(menuItemsArray, diningLocation);
            if (!menuItemList.isEmpty()) {
                this.menuItemRepository.saveAll(menuItemList);
            }

            /***Extract "Allergen Types" array from JSON
             *
             */
            JsonNode allergenTypesArray = jsonNode.get("Menu").get("Allergens");
            List<AllergenType> allergenTypeList = AllergenTypeBuilder.buildArray(allergenTypesArray,new AllergenType());;
            if (!allergenTypeList.isEmpty()) {
                this.allergenTypeRepository.saveAll(allergenTypeList);
            }

            /***Extract "Dietary Preference" array from JSON
             *
             */
            JsonNode dietaryPreferenceArray = jsonNode.get("Menu").get("SpecialDiets");

            DietaryPreference defaultPreference = new DietaryPreference();
            List<DietaryPreference> dietaryPreferenceList;

            dietaryPreferenceList = DietaryPreferrenceBuilder.buildArray(
                    dietaryPreferenceArray,
                    defaultPreference
            );
            if(!dietaryPreferenceArray.isEmpty()) {
                this.dietaryPreferenceRepository.saveAll(dietaryPreferenceList);

            }


        }

    }


}

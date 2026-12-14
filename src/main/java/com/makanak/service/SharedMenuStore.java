package com.makanak.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.makanak.model.Category;
import com.makanak.model.MenuItem;

/**
 * Temporary shared in-memory catalog used by Waiter, Cashier, and Employer
 * screens until the confirmed MySQL schema is connected.
 *
 * All roles read and write this same list, so a product added by the Employer
 * appears on the staff menu after that page reloads.
 */
public final class SharedMenuStore implements MenuCatalog {

    private static final SharedMenuStore INSTANCE = new SharedMenuStore();

    private final List<Category> categories = new ArrayList<>();
    private final List<MenuItem> items = new ArrayList<>();
    private int nextCategoryId = 7;
    private int nextItemId = 146;

    private SharedMenuStore() {
        seed();
    }

    public static SharedMenuStore getInstance() {
        return INSTANCE;
    }

    @Override
    public synchronized List<Category> findActiveCategories() {
        List<Category> active = new ArrayList<>();
        for (Category category : categories) {
            if (category.isActive()) {
                active.add(category);
            }
        }
        return active;
    }

    public synchronized List<Category> findAllCategories() {
        return new ArrayList<>(categories);
    }

    @Override
    public synchronized List<MenuItem> findAllItems() {
        return new ArrayList<>(items);
    }

    public synchronized Optional<Category> findCategoryById(int id) {
        return categories.stream().filter(category -> category.getId() == id).findFirst();
    }

    public synchronized Optional<MenuItem> findItemById(int id) {
        return items.stream().filter(item -> item.getId() == id).findFirst();
    }

    public synchronized int countProducts(int categoryId) {
        int count = 0;
        for (MenuItem item : items) {
            if (item.getCategoryId() == categoryId) {
                count++;
            }
        }
        return count;
    }

    public synchronized boolean categoryNameExists(String name, Integer excludeId) {
        String needle = name.trim().toLowerCase(Locale.ROOT);
        for (Category category : categories) {
            if (excludeId != null && category.getId() == excludeId) {
                continue;
            }
            if (category.getName().trim().toLowerCase(Locale.ROOT).equals(needle)) {
                return true;
            }
        }
        return false;
    }

    public synchronized Category addCategory(String name, String description) {
        Category category = new Category(nextCategoryId++, name.trim(), description == null ? "" : description.trim(), true);
        categories.add(category);
        return category;
    }

    public synchronized void updateCategory(int id, String name, String description) {
        Category category = findCategoryById(id).orElseThrow();
        category.setName(name.trim());
        category.setDescription(description == null ? "" : description.trim());
        for (MenuItem item : items) {
            if (item.getCategoryId() == id) {
                item.setCategoryName(category.getName());
            }
        }
    }

    public synchronized void setCategoryActive(int id, boolean active) {
        findCategoryById(id).ifPresent(category -> category.setActive(active));
    }

    public synchronized MenuItem addItem(MenuItem item) {
        item.setId(nextItemId++);
        items.add(item);
        return item;
    }

    public synchronized void replaceItem(MenuItem updated) {
        for (int index = 0; index < items.size(); index++) {
            if (items.get(index).getId() == updated.getId()) {
                items.set(index, updated);
                return;
            }
        }
    }

    public synchronized void setItemAvailable(int id, boolean available) {
        findItemById(id).ifPresent(item -> item.setAvailable(available));
    }

    private void seed() {
        categories.add(new Category(1, "Hot Drinks", "Warm beverages served throughout the day.", true));
        categories.add(new Category(2, "Cold Drinks", "Iced café drinks and chilled classics.", true));
        categories.add(new Category(3, "Coffee", "Espresso-based drinks.", true));
        categories.add(new Category(4, "Tea", "Loose-leaf and café tea service.", true));
        categories.add(new Category(5, "Food & Desserts", "Bakes, cakes, and ice cream.", true));
        categories.add(new Category(6, "Juices", "Fresh juices mixed to order.", true));

        items.add(item(101, "Cappuccino", "Espresso with steamed milk and dense foam.", 3, "Coffee", "55.00", true, "cappuccino.jpg"));
        items.add(item(102, "Latte", "Smooth espresso balanced with steamed milk.", 3, "Coffee", "60.00", true, "latte.jpg"));
        items.add(item(103, "Americano", "Espresso lengthened with hot water.", 3, "Coffee", "45.00", true, "americano.jpg"));
        items.add(item(113, "Espresso", "A short, intense shot of café espresso.", 3, "Coffee", "30.00", true, "americano.jpg"));
        items.add(item(114, "Mocha", "Espresso, chocolate, and steamed milk.", 3, "Coffee", "65.00", true, "latte.jpg"));
        items.add(item(115, "Flat White", "Double espresso with velvety microfoam.", 3, "Coffee", "58.00", true, "latte.jpg"));
        items.add(item(116, "Cortado", "Espresso cut with a small amount of milk.", 3, "Coffee", "48.00", true, "cappuccino.jpg"));
        items.add(item(117, "Caramel Macchiato", "Layered milk, espresso, and caramel.", 3, "Coffee", "68.00", true, "latte.jpg"));

        items.add(item(104, "Turkish Coffee", "Finely ground coffee simmered in a cezve.", 1, "Hot Drinks", "40.00", true, "turkish-coffee.jpg"));
        items.add(item(105, "Hot Chocolate", "Rich cocoa topped with a light foam.", 1, "Hot Drinks", "50.00", true, "hot-chocolate.jpg"));
        items.add(item(118, "Hot Milk", "Steamed milk served plain or lightly sweet.", 1, "Hot Drinks", "25.00", true, "hot-chocolate.jpg"));
        items.add(item(119, "White Hot Chocolate", "White cocoa with steamed milk.", 1, "Hot Drinks", "52.00", true, "hot-chocolate.jpg"));
        items.add(item(120, "Sahlab", "Warm milk drink with orchid flour and cinnamon.", 1, "Hot Drinks", "45.00", true, "hot-chocolate.jpg"));

        items.add(item(106, "Iced Coffee", "Chilled café coffee poured over ice.", 2, "Cold Drinks", "50.00", true, "iced-coffee.jpg"));
        items.add(item(107, "Iced Matcha", "Whisked matcha with cold milk and ice.", 2, "Cold Drinks", "65.00", true, "iced-matcha.jpg"));
        items.add(item(121, "Iced Latte", "Espresso and cold milk over ice.", 2, "Cold Drinks", "60.00", true, "iced-coffee.jpg"));
        items.add(item(122, "Iced Mocha", "Chocolate espresso shaken with ice.", 2, "Cold Drinks", "65.00", true, "iced-coffee.jpg"));
        items.add(item(123, "Cold Brew", "Slow-steeped coffee served chilled.", 2, "Cold Drinks", "55.00", true, "iced-coffee.jpg"));
        items.add(item(124, "Coffee Frappé", "Blended iced coffee with foam.", 2, "Cold Drinks", "62.00", true, "iced-coffee.jpg"));
        items.add(item(125, "Iced Americano", "Espresso and cold water over ice.", 2, "Cold Drinks", "48.00", true, "iced-coffee.jpg"));

        items.add(item(108, "Mint Tea", "Fresh mint steeped and served hot.", 4, "Tea", "35.00", true, "mint-tea.jpg"));
        items.add(item(109, "Lemon Tea", "Black tea with lemon.", 4, "Tea", "35.00", false, "lemon-tea.jpg"));
        items.add(item(126, "Green Tea", "Light steamed green tea.", 4, "Tea", "32.00", true, "mint-tea.jpg"));
        items.add(item(127, "Chamomile", "Caffeine-free floral infusion.", 4, "Tea", "32.00", true, "mint-tea.jpg"));
        items.add(item(128, "English Breakfast", "Strong black tea served with or without milk.", 4, "Tea", "32.00", true, "mint-tea.jpg"));
        items.add(item(129, "Anise Tea", "Warm yansoon infusion.", 4, "Tea", "30.00", true, "mint-tea.jpg"));
        items.add(item(130, "Hibiscus Tea", "Tart karkadeh, served hot.", 4, "Tea", "32.00", true, "lemon-tea.jpg"));

        items.add(item(131, "Orange Juice", "Freshly squeezed oranges.", 6, "Juices", "45.00", true, "orange-juice.jpg"));
        items.add(item(132, "Mango Juice", "Ripe mango blended smooth.", 6, "Juices", "50.00", true, "mango-juice.jpg"));
        items.add(item(133, "Strawberry Juice", "Fresh strawberries, lightly sweetened.", 6, "Juices", "50.00", true, "mango-juice.jpg"));
        items.add(item(134, "Lemon Mint Juice", "Lemon, mint, and crushed ice.", 6, "Juices", "40.00", true, "orange-juice.jpg"));
        items.add(item(135, "Guava Juice", "Thick café-style guava.", 6, "Juices", "48.00", true, "mango-juice.jpg"));
        items.add(item(136, "Fruit Cocktail", "Mixed seasonal fruit juice.", 6, "Juices", "55.00", true, "mango-juice.jpg"));
        items.add(item(137, "Pomegranate Juice", "Pressed pomegranate, served chilled.", 6, "Juices", "55.00", true, "orange-juice.jpg"));

        items.add(item(110, "Kunafa", "Crisp pastry with sweet cheese and pistachio.", 5, "Food & Desserts", "75.00", true, "kunafa.jpg"));
        items.add(item(111, "Croissant", "Buttery laminated pastry, baked daily.", 5, "Food & Desserts", "40.00", true, "croissant.jpg"));
        items.add(item(112, "Basbousa", "Semolina cake soaked in light syrup.", 5, "Food & Desserts", "45.00", false, "basbousa.jpg"));
        items.add(item(138, "Chocolate Cake", "Layered chocolate sponge with ganache.", 5, "Food & Desserts", "70.00", true, "chocolate-cake.jpg"));
        items.add(item(139, "Cheesecake", "Baked cheesecake with a biscuit base.", 5, "Food & Desserts", "70.00", true, "chocolate-cake.jpg"));
        items.add(item(140, "Vanilla Ice Cream", "Two scoops of vanilla ice cream.", 5, "Food & Desserts", "35.00", true, "ice-cream.jpg"));
        items.add(item(141, "Chocolate Ice Cream", "Two scoops of chocolate ice cream.", 5, "Food & Desserts", "35.00", true, "ice-cream.jpg"));
        items.add(item(142, "Tiramisu", "Coffee-soaked sponge with mascarpone.", 5, "Food & Desserts", "75.00", true, "chocolate-cake.jpg"));
        items.add(item(143, "Brownie", "Warm chocolate brownie.", 5, "Food & Desserts", "45.00", true, "chocolate-cake.jpg"));
        items.add(item(144, "Waffle", "Crisp waffle served with honey or chocolate.", 5, "Food & Desserts", "55.00", true, "croissant.jpg"));
        items.add(item(145, "Date Cake", "Moist date cake with caramel notes.", 5, "Food & Desserts", "50.00", true, "chocolate-cake.jpg"));
    }

    private static MenuItem item(
            int id,
            String name,
            String description,
            int categoryId,
            String categoryName,
            String price,
            boolean available,
            String imageFileName) {
        return new MenuItem(id, name, description, categoryId, categoryName, new BigDecimal(price), available, imageFileName);
    }
}

package group39.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import group39.model.Equipment;
import group39.model.EquipmentCategory;
import group39.model.EquipmentCondition;
import group39.model.StockStatus;
import group39.util.DateUtil;
import group39.util.FileHandler;
import group39.util.IdGenerator;
import group39.util.Validator;

/**
 * Owner of equipment.txt (Person B). Stateless: every method reads the file again (no cache).
 * Used only inside the facilities package.
 */
public class EquipmentService {

    public static final String FILE = "equipment.txt";
    public static final String HEADER = "equipmentId|name|category|quantity|minStock|condition|location|lastUpdated";
    public static final String ID_PREFIX = "EQP";
    public static final int MAX_AMOUNT = 99999;

    /** Characters allowed in names and locations besides letters and digits (team agreement section 11). */
    private static final String ALLOWED_PUNCTUATION = " .,'()/&+-";

    public EquipmentService() {
        FileHandler.ensureFile(FILE, HEADER);
    }

    // =====================================================================
    // Reading
    // =====================================================================

    /** All valid items sorted by ID; broken lines are skipped and reported to System.err. */
    public List<Equipment> getAll() {
        List<Equipment> items = new ArrayList<>();
        for (String line : FileHandler.readLines(FILE)) {
            try {
                items.add(Equipment.fromFileLine(line));
            } catch (IllegalArgumentException ex) {
                System.err.println("[EquipmentService] Skipped invalid line in " + FILE + ": " + line
                        + " (" + ex.getMessage() + ")");
            }
        }
        // Sort: by equipment ID
        for (int i = 0; i < items.size() - 1; i++) {
            for (int j = i + 1; j < items.size(); j++) {
                if (items.get(i).getId().compareTo(items.get(j).getId()) > 0) {
                    Equipment temporary = items.get(i);
                    items.set(i, items.get(j));
                    items.set(j, temporary);
                }
            }
        }
        return items;
    }

    public Equipment findById(String id) {
        if (id == null) {
            return null;
        }
        for (Equipment equipment : getAll()) {
            if (equipment.getId().equals(id.trim())) {
                return equipment;
            }
        }
        return null;
    }

    /** Case-insensitive search on ID, name, category and location. An empty keyword returns all items. */
    public List<Equipment> search(String keyword) {
        String keywordLower = toLowerKeyword(keyword);
        List<Equipment> result = new ArrayList<>();
        for (Equipment equipment : getAll()) {
            if (keywordLower.isEmpty()
                    || containsKeyword(equipment.getId(), keywordLower)
                    || containsKeyword(equipment.getName(), keywordLower)
                    || containsKeyword(equipment.getCategory().name(), keywordLower)
                    || containsKeyword(equipment.getCategory().getDisplayName(), keywordLower)
                    || containsKeyword(equipment.getLocation(), keywordLower)) {
                result.add(equipment);
            }
        }
        return result;
    }

    /** Stock Report filter: every criterion is optional and they are combined with AND. */
    public List<Equipment> filterStock(String idPart, String namePart, EquipmentCategory categoryOrNull,
                                       boolean needsRestockOnly) {
        String idLower = toLowerKeyword(idPart);
        String nameLower = toLowerKeyword(namePart);
        List<Equipment> result = new ArrayList<>();
        for (Equipment equipment : getAll()) {
            if (!idLower.isEmpty() && !containsKeyword(equipment.getId(), idLower)) {
                continue;
            }
            if (!nameLower.isEmpty() && !containsKeyword(equipment.getName(), nameLower)) {
                continue;
            }
            if (categoryOrNull != null && equipment.getCategory() != categoryOrNull) {
                continue;
            }
            if (needsRestockOnly && !equipment.getStockStatus().needsRestock()) {
                continue;
            }
            result.add(equipment);
        }
        return result;
    }

    /** Totals for the Stock Report. A null list counts as an empty list. */
    public StockSummary summarize(List<Equipment> items) {
        List<Equipment> list = items;
        if (list == null) {
            list = new ArrayList<>();
        }
        int totalQuantity = 0;
        int lowCount = 0;
        int outCount = 0;
        for (Equipment equipment : list) {
            totalQuantity += equipment.getQuantity();
            if (equipment.getStockStatus() == StockStatus.LOW) {
                lowCount++;
            } else if (equipment.getStockStatus() == StockStatus.OUT) {
                outCount++;
            }
        }
        return new StockSummary(list.size(), totalQuantity, lowCount, outCount);
    }

    // =====================================================================
    // Add / update / delete
    // =====================================================================

    public Equipment add(String name, EquipmentCategory category, int quantity, int minStock,
                         EquipmentCondition condition, String location) {
        String cleanName = validateName(name);
        String cleanLocation = validateLocation(location);
        validateCommon(category, quantity, minStock, condition);
        List<Equipment> allItems = getAll();
        checkDuplicate(allItems, cleanName, cleanLocation, null);

        Equipment newItem = new Equipment(IdGenerator.next(FILE, ID_PREFIX), cleanName, category, quantity, minStock,
                condition, cleanLocation, DateUtil.today());
        allItems.add(newItem);
        saveAll(allItems);
        return newItem;
    }

    public Equipment update(String id, String name, EquipmentCategory category, int quantity, int minStock,
                            EquipmentCondition condition, String location) {
        if (Validator.isBlank(id)) {
            throw new IllegalArgumentException("Equipment ID is required.");
        }
        String cleanName = validateName(name);
        String cleanLocation = validateLocation(location);
        validateCommon(category, quantity, minStock, condition);
        List<Equipment> allItems = getAll();
        Equipment target = null;
        for (Equipment equipment : allItems) {
            if (equipment.getId().equals(id.trim())) {
                target = equipment;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Equipment " + id.trim() + " was not found.");
        }
        checkDuplicate(allItems, cleanName, cleanLocation, target.getId());

        target.setName(cleanName);
        target.setCategory(category);
        target.setQuantity(quantity);
        target.setMinStock(minStock);
        target.setCondition(condition);
        target.setLocation(cleanLocation);
        target.setLastUpdated(DateUtil.today());
        saveAll(allItems);
        return target;
    }

    /** Physical delete is allowed for equipment (rule #27): no other file refers to it. */
    public void delete(String id) {
        if (Validator.isBlank(id)) {
            throw new IllegalArgumentException("Equipment ID is required.");
        }
        List<Equipment> allItems = getAll();
        boolean removed = false;
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getId().equals(id.trim())) {
                allItems.remove(i);
                removed = true;
                break;
            }
        }
        if (!removed) {
            throw new IllegalArgumentException("Equipment " + id.trim() + " was not found.");
        }
        saveAll(allItems);
    }

    private void saveAll(List<Equipment> items) {
        List<String> lines = new ArrayList<>();
        for (Equipment equipment : items) {
            lines.add(equipment.toFileLine());
        }
        FileHandler.writeAll(FILE, HEADER, lines);
    }

    // =====================================================================
    // Validation (team agreement section 11)
    // =====================================================================

    public static String validateName(String name) {
        String value = Validator.requireText("Name", name, 2, 50);
        if (!hasAllowedCharacters(value)) {
            throw new IllegalArgumentException(
                    "Name may only contain letters, numbers, spaces and . , ' ( ) / & + -");
        }
        return value;
    }

    public static String validateLocation(String location) {
        String value = Validator.requireText("Location", location, 2, 30);
        if (!hasAllowedCharacters(value)) {
            throw new IllegalArgumentException(
                    "Location may only contain letters, numbers, spaces and . , ' ( ) / & + -");
        }
        return value;
    }

    public static void validateAmount(int value, String label) {
        if (value < 0 || value > MAX_AMOUNT) {
            throw new IllegalArgumentException(label + " must be a whole number between 0 and " + MAX_AMOUNT + ".");
        }
    }

    private static void validateCommon(EquipmentCategory category, int quantity, int minStock,
                                       EquipmentCondition condition) {
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }
        validateAmount(quantity, "Quantity");
        validateAmount(minStock, "Min stock");
        if (condition == null) {
            throw new IllegalArgumentException("Condition is required.");
        }
    }

    /** The same name at the same location (ignoring upper/lower case) may exist only once. */
    private static void checkDuplicate(List<Equipment> allItems, String name, String location, String excludeId) {
        for (Equipment equipment : allItems) {
            if (!equipment.getId().equals(excludeId) && equipment.getName().equalsIgnoreCase(name)
                    && equipment.getLocation().equalsIgnoreCase(location)) {
                throw new IllegalArgumentException("Equipment \"" + name + "\" already exists at " + location
                        + " (" + equipment.getId() + ").");
            }
        }
    }

    /** Only letters A-Z / a-z, digits 0-9 and the characters in ALLOWED_PUNCTUATION are allowed. */
    private static boolean hasAllowedCharacters(String text) {
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            boolean isLetter = (character >= 'A' && character <= 'Z') || (character >= 'a' && character <= 'z');
            boolean isDigit = character >= '0' && character <= '9';
            boolean isPunctuation = ALLOWED_PUNCTUATION.indexOf(character) >= 0;
            if (!isLetter && !isDigit && !isPunctuation) {
                return false;
            }
        }
        return true;
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    /** Trims the text and makes it lower case; null becomes "". */
    private static String toLowerKeyword(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().toLowerCase(Locale.ROOT);
    }

    /** True when the value contains the keyword (the keyword must already be lower case). */
    private static boolean containsKeyword(String value, String keywordLower) {
        if (value == null) {
            return false;
        }
        return value.toLowerCase(Locale.ROOT).contains(keywordLower);
    }
}

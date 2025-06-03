import dependency_calculation.DependencyCalculationService;
import dependency_calculation.DependencyNode;
import item_management.Item;
import item_management.ItemRepository;
import item_management.MemoryItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import recipe_management.MemoryRecipeRepository;
import recipe_management.Recipe;
import recipe_management.RecipeRepository;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DependencyCalculationServiceTest {

    int itemIdCounter;
    int recipeIdCounter;

    @BeforeEach
    void setUp() {
        itemIdCounter = 0;
        recipeIdCounter = 0;
    }

    @Test
    void baseItem() {
        Item stick = new Item(itemIdCounter++, "stick");
        ItemRepository itemRepository = new MemoryItemRepository();
        itemRepository.addItem(stick);
        itemRepository.addBaseItem(stick.itemId());
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        DependencyCalculationService service = new DependencyCalculationService(itemRepository, recipeRepository);
        DependencyNode dependencies = service.execute(stick, 1);
        assertNotNull(dependencies, "Dependencies should not be null");
        assertEquals(dependencies.item(), stick, "Item should be equal to stick");
        assertNull(dependencies.chosenRecipe(), "Chosen recipe should be null for base items");
        assertNull(dependencies.dependencies(), "Dependencies should be null for base items");
        assertEquals(1, dependencies.quantityRequired(), "Quantity required should be 1");
    }

    @Test
    void invalidArguments() {
        ItemRepository itemRepository = new MemoryItemRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        DependencyCalculationService service = new DependencyCalculationService(itemRepository, recipeRepository);
        assertThrows(IllegalArgumentException.class, () -> service.execute(null, 1), "Item should not be null");

        assertThrows(IllegalArgumentException.class, () -> service.execute(new Item(0, "Stick"), null),
                "Desired amount should not be null");

        assertThrows(IllegalArgumentException.class, () -> service.execute(new Item(0, "Stick"), 0),
                "Desired amount should not be zero");

        assertThrows(IllegalArgumentException.class, () -> service.execute(new Item(0, "Stick"), -1),
                "Desired amount should not be negative");
    }

    @Test
    void oneBranchDeepRecipe() {
        Item oakPlank = new Item(itemIdCounter++, "oak_plank");
        Item oakLog = new Item(itemIdCounter++, "oak_log");

        ItemRepository itemRepository = new MemoryItemRepository();
        itemRepository.addItem(oakPlank);
        itemRepository.addItem(oakLog);
        itemRepository.addBaseItem(oakLog.itemId());

        Map<Item, Integer> components = new HashMap<>();
        components.put(oakLog, 1);
        Recipe oakPlankRecipe = new Recipe(recipeIdCounter++, oakPlank, 4, components);

        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        recipeRepository.addRecipe(oakPlankRecipe);
        recipeRepository.addDefaultRecipe(oakPlankRecipe.recipeId());

        DependencyNode tree;
        tree = new DependencyCalculationService(itemRepository, recipeRepository).execute(oakPlank, 1);

        assertEquals(oakPlank, tree.item());
        assertTrue(tree.dependencies().stream().anyMatch(dependencies -> dependencies.item().equals(oakLog)));
    }
}
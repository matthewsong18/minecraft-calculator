import dependency_calculation.DependencyService;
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

class DependencyServiceTest {

    int itemIdCounter;
    int recipeIdCounter;

    @BeforeEach
    void setUp() {
        itemIdCounter = 0;
        recipeIdCounter = 0;
    }

    void addItems(ItemRepository itemRepository, RecipeRepository recipeRepository) {
        // Create Items
        Item item_oak_plank = new Item(itemIdCounter++, "oak_plank");
        Item item_oak_log = new Item(itemIdCounter++, "oak_log");
        Item item_redstone_dust = new Item(itemIdCounter++, "redstone_dust");
        Item item_cobblestone = new Item(itemIdCounter++, "cobblestone");
        Item item_iron_ingot = new Item(itemIdCounter++, "iron_ingot");
        Item item_piston = new Item(itemIdCounter++, "piston");

        // Adding Items to repository
        itemRepository.addItem(item_oak_plank);

        itemRepository.addItem(item_oak_log);
        itemRepository.addBaseItem(item_oak_log.itemId());

        itemRepository.addItem(item_redstone_dust);
        itemRepository.addBaseItem(item_redstone_dust.itemId());

        itemRepository.addItem(item_cobblestone);
        itemRepository.addBaseItem(item_cobblestone.itemId());

        itemRepository.addItem(item_iron_ingot);
        itemRepository.addBaseItem(item_iron_ingot.itemId());

        itemRepository.addItem(item_piston);

        // Recipes
        Map<Item, Integer> oak_plank_components = new HashMap<>();
        oak_plank_components.put(item_oak_log, 1);
        Recipe recipe_oak_plank = new Recipe(recipeIdCounter++, item_oak_plank, 4, oak_plank_components);

        Map<Item, Integer> piston_components = new HashMap<>();
        piston_components.put(item_cobblestone, 4);
        piston_components.put(item_oak_plank, 3);
        piston_components.put(item_redstone_dust, 1);
        piston_components.put(item_iron_ingot, 1);
        Recipe recipe_piston = new Recipe(recipeIdCounter++, item_piston, 1, piston_components);

        // Adding recipes to repository
        recipeRepository.addRecipe(recipe_oak_plank);
        recipeRepository.addDefaultRecipe(recipe_oak_plank.recipeId());

        recipeRepository.addRecipe(recipe_piston);
        recipeRepository.addDefaultRecipe(recipe_piston.recipeId());
    }

    @Test
    void baseItem() {
        Item stick = new Item(itemIdCounter++, "stick");
        ItemRepository itemRepository = new MemoryItemRepository();
        itemRepository.addItem(stick);
        itemRepository.addBaseItem(stick.itemId());
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        DependencyService service = new DependencyService(itemRepository, recipeRepository);
        DependencyNode dependencies = service.getDependencyTree(stick, 1);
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
        DependencyService service = new DependencyService(itemRepository, recipeRepository);
        assertThrows(IllegalArgumentException.class, () -> service.getDependencyTree(null, 1), "Item should not be null");

        assertThrows(IllegalArgumentException.class, () -> service.getDependencyTree(new Item(0, "Stick"), null),
                "Desired amount should not be null");

        assertThrows(IllegalArgumentException.class, () -> service.getDependencyTree(new Item(0, "Stick"), 0),
                "Desired amount should not be zero");

        assertThrows(IllegalArgumentException.class, () -> service.getDependencyTree(new Item(0, "Stick"), -1),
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
        tree = new DependencyService(itemRepository, recipeRepository).getDependencyTree(oakPlank, 1);

        assertEquals(oakPlank, tree.item());
        assertTrue(tree.dependencies().containsKey(oakLog));
    }

    @Test
    void flatMapRequirements() {
        // Testing a piston

        ItemRepository itemRepository = new MemoryItemRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        addItems(itemRepository, recipeRepository);

        // Calculate Dependency Tree
        DependencyService service = new DependencyService(itemRepository, recipeRepository);
        Item item_piston = itemRepository.getItemByName("piston").orElseThrow();
        DependencyNode root = service.getDependencyTree(item_piston, 3);

        // Calculate Flatmap
        Map<Item, Integer> baseItemsFlatMap = service.getBaseItemsFlatMap(root);
        assertEquals(4, baseItemsFlatMap.size());
        Item item_redstone_dust = itemRepository.getItemByName("redstone_dust").orElseThrow();
        assertEquals(3, baseItemsFlatMap.get(item_redstone_dust).intValue());
        Item item_cobblestone = itemRepository.getItemByName("cobblestone").orElseThrow();
        assertEquals(12, baseItemsFlatMap.get(item_cobblestone).intValue());
        Item item_iron_ingot = itemRepository.getItemByName("iron_ingot").orElseThrow();
        assertEquals(3, baseItemsFlatMap.get(item_iron_ingot).intValue());
        Item item_oak_log = itemRepository.getItemByName("oak_log").orElseThrow();
        assertEquals(3, baseItemsFlatMap.get(item_oak_log).intValue());
    }
}
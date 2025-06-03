import dependency_calculation.CalculationResult;
import dependency_calculation.DependencyNode;
import dependency_calculation.DependencyService;
import item_management.Item;
import item_management.ItemRepository;
import item_management.MemoryItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import recipe_management.MemoryRecipeRepository;
import recipe_management.Recipe;
import recipe_management.RecipeRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DependencyServiceTest {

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
        DependencyService service = new DependencyService(itemRepository, recipeRepository);
        DependencyNode dependencies = service.calculateDependencies(stick, 1).dependencyTree();
        assertNotNull(dependencies, "Dependencies should not be null");
        assertEquals(dependencies.item(), stick, "Item should be equal to stick");
        assertNull(dependencies.chosenRecipe(), "Chosen recipe should be null for base items");
        assertTrue(dependencies.dependencies().isEmpty(), "Dependencies should be empty for base items");
        assertEquals(1, dependencies.quantityRequired(), "Quantity required should be 1");
    }

    @Test
    void invalidArguments() {
        ItemRepository itemRepository = new MemoryItemRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        DependencyService service = new DependencyService(itemRepository, recipeRepository);
        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(null, 1),
                "Item should not be null");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(new Item(0, "Stick"), 0),
                "Desired amount should not be zero");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(new Item(0, "Stick"), -1),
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
        tree = new DependencyService(itemRepository, recipeRepository).calculateDependencies(oakPlank, 1)
                .dependencyTree();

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
        CalculationResult result = service.calculateDependencies(item_piston, 3);

        // Calculate Flatmap
        Map<Item, Integer> baseItemsFlatMap = result.baseItemsNeeded();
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
    void updatingCollectedItems() {

        ItemRepository itemRepository = new MemoryItemRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        addItems(itemRepository, recipeRepository);
        DependencyService dependencyService = new DependencyService(itemRepository, recipeRepository);

        Item item_piston = itemRepository.getItemByName("piston").orElseThrow();
        CalculationResult result = dependencyService.calculateDependencies(item_piston, 3);

        Item item_oak_plank = itemRepository.getItemByName("oak_plank").orElseThrow();

        int totalItemDependencies = totalUniqueItems(result.dependencyTree());
        assertEquals(5, totalItemDependencies);

        DependencyNode updatedTree =
                dependencyService.updateItemAmountOwned(item_oak_plank, 9, result.dependencyTree());
        int updatedTotalItemDependencies = totalUniqueItems(updatedTree);
        assertEquals(4, updatedTotalItemDependencies);
    }

    private int totalUniqueItems(DependencyNode tree) {
        Set<DependencyNode> dependencies = new HashSet<>();
        Queue<DependencyNode> queue = new LinkedList<>();
        queue.add(tree);

        while (!queue.isEmpty()) {
            DependencyNode node = queue.poll();
            boolean dependenciesAreNotEmpty = !node.dependencies().isEmpty();
            if (dependenciesAreNotEmpty) {
                queue.addAll(node.dependencies().values());
            }

            if (dependencies.contains(node)) {
                continue;
            }
            dependencies.add(node);
        }

        return dependencies.size() - 1;
    }
}
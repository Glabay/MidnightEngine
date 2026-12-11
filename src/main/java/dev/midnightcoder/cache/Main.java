package dev.midnightcoder.cache;

import dev.midnightcoder.cache.editors.*;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
    private final CacheManager cacheManager = new CacheManager();

    private TreeView<String> treeView;
    private BorderPane editorContainer;

    @Override
    public void start(Stage primaryStage) {
        cacheManager.load();
        primaryStage.setTitle("MidnightCache Editor");

        // TreeView on the left
        treeView = new TreeView<>();
        treeView.setCellFactory(_ -> new TreeCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setContextMenu(null);
                }
                else {
                    setText(item);
                    var treeItem = getTreeItem();
                    if (treeItem != null && treeItem.getParent() != null && treeItem.getParent().getValue().equals("MidnightCache")) {
                        var menu = new ContextMenu();
                        var addEntry = new MenuItem("Add New " + item.replace("_index", ""));
                            addEntry.setOnAction(_ -> addNewEntry(item));
                        menu.getItems().add(addEntry);
                        setContextMenu(menu);
                    }
                    else setContextMenu(null);
                }
            }
        });
        refreshTree();
        
        treeView.getSelectionModel().selectedItemProperty()
            .addListener((_, _, newVal) -> {
                if (newVal != null) handleSelection(newVal);
            });
        
        editorContainer = new BorderPane();
        editorContainer.setCenter(new Label("Select an item from the tree to edit"));
        
        var splitPane = new SplitPane();
            splitPane.getItems().addAll(treeView, editorContainer);
            splitPane.setDividerPositions(0.3);

        // Menu bar for adding items
        var addSprite = new MenuItem("Sprite");
            addSprite.setOnAction(_ -> addNewEntry("sprite_index"));
        
        var addItem = new MenuItem("Item");
            addItem.setOnAction(_ -> addNewEntry("item_index"));

        var addNpc = new MenuItem("NPC");
            addNpc.setOnAction(_ -> addNewEntry("npc_index"));

        var addObject = new MenuItem("GameObject");
            addObject.setOnAction(_ -> addNewEntry("gameobject_index"));

        var addMap = new MenuItem("Map");
            addMap.setOnAction(_ -> addNewEntry("map_index"));

        var addTexture = new MenuItem("Texture");
            addTexture.setOnAction(_ -> addNewEntry("texture_index"));
        
        var addSpriteSheet = new MenuItem("SpriteSheet");
            addSpriteSheet.setOnAction(_ -> addNewEntry("spritesheet_index"));

        var addAudio = new MenuItem("Audio");
            addAudio.setOnAction(_ -> addNewEntry("audio_index"));

        var addDialogue = new MenuItem("Dialogue");
            addDialogue.setOnAction(_ -> addNewEntry("dialogue_index"));

        var addMenu = new Menu("Add New");
            addMenu.getItems().addAll(addSprite, addSpriteSheet, addTexture, addItem, addNpc, addObject, addMap, addAudio, addDialogue);

        var saveItem = new MenuItem("Save Cache");
            saveItem.setOnAction(_ -> cacheManager.save());

        var fileMenu = new Menu("File");
            fileMenu.getItems().add(saveItem);

        var menuBar = new MenuBar();
            menuBar.getMenus().addAll(fileMenu, addMenu, createGameplayMenu());

        var root = new BorderPane();
            root.setCenter(splitPane);
            root.setTop(menuBar);

        var scene = new Scene(root, 1200, 800);
        EditorSettings.applyTheme(scene);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Menu createGameplayMenu() {
        var menu = new Menu("Add Gameplay");
        var entries = new String[][] {
            {"Skill Resource", "skill_resource_index"},
            {"Skill Tool", "skill_tool_index"},
            {"Skill Recipe", "skill_recipe_index"},
            {"NPC Drop", "npc_drop_index"},
            {"Fire Log", "fire_log_index"},
            {"Weapon", "weapon_index"},
            {"Ammunition", "ammunition_index"},
            {"Spell", "spell_index"},
            {"Region", "region_index"},
            {"NPC Spawn", "npc_spawn_index"},
            {"Shop", "shop_index"}
        };
        for (var entry : entries) {
            var item = new MenuItem(entry[0]);
            item.setOnAction(_ -> addNewEntry(entry[1]));
            menu.getItems().add(item);
        }
        return menu;
    }

    private void refreshTree() {
        var rootItem = new TreeItem<>("MidnightCache");
            rootItem.setExpanded(true);
            rootItem.getChildren().add(createIndexNode("texture_index", cacheManager.getTextures().size()));
            rootItem.getChildren().add(createIndexNode("item_index", cacheManager.getItems().size()));
            rootItem.getChildren().add(createIndexNode("npc_index", cacheManager.getNpcs().size()));
            rootItem.getChildren().add(createIndexNode("gameobject_index", cacheManager.getObjects().size()));
            rootItem.getChildren().add(createIndexNode("map_index", cacheManager.getMaps().size()));
            rootItem.getChildren().add(createIndexNode("audio_index", cacheManager.getAudio().size()));
            rootItem.getChildren().add(createIndexNode("dialogue_index", cacheManager.getDialogues().size()));
            rootItem.getChildren().add(createIndexNode("sprite_index", cacheManager.getSprites().size()));
            rootItem.getChildren().add(createIndexNode("spritesheet_index", cacheManager.getSpriteSheets().size()));
            rootItem.getChildren().add(createIndexNode("skill_resource_index", cacheManager.getSkillResources().size()));
            rootItem.getChildren().add(createIndexNode("skill_tool_index", cacheManager.getSkillTools().size()));
            rootItem.getChildren().add(createIndexNode("skill_recipe_index", cacheManager.getSkillRecipes().size()));
            rootItem.getChildren().add(createIndexNode("npc_drop_index", cacheManager.getNpcDrops().size()));
            rootItem.getChildren().add(createIndexNode("fire_log_index", cacheManager.getFireLogs().size()));
            rootItem.getChildren().add(createIndexNode("weapon_index", cacheManager.getWeapons().size()));
            rootItem.getChildren().add(createIndexNode("ammunition_index", cacheManager.getAmmunition().size()));
            rootItem.getChildren().add(createIndexNode("spell_index", cacheManager.getSpells().size()));
            rootItem.getChildren().add(createIndexNode("region_index", cacheManager.getRegions().size()));
            rootItem.getChildren().add(createIndexNode("npc_spawn_index", cacheManager.getNpcSpawns().size()));
            rootItem.getChildren().add(createIndexNode("shop_index", cacheManager.getShops().size()));
        treeView.setRoot(rootItem);
    }

    private TreeItem<String> createIndexNode(String name, int count) {
        var node = new TreeItem<>(name);
        for (int i = 0; i < count; i++) {
            node.getChildren().add(new TreeItem<>(name.replace("_index", "") + " " + i));
        }
        return node;
    }

    private void handleSelection(TreeItem<String> item) {
        var value = item.getValue();
        var parent = item.getParent();
        
        // Root selected
        if (parent == null) {
            editorContainer.setCenter(new Label("MidnightCache Root"));
            return;
        }

        // Index category selected
        if (parent.getValue().equals("MidnightCache")) {
            showIndexDashboard(value);
            return;
        }

        var index = parent.getChildren().indexOf(item);
        var category = parent.getValue();

        switch (category) {
            case "sprite_index" -> showSpriteEditor(index);
            case "item_index" -> showItemEditor(index);
            case "npc_index" -> showNpcEditor(index);
            case "gameobject_index" -> showObjectEditor(index);
            case "texture_index" -> showTextureEditor(index);
            case "spritesheet_index" -> showSpriteSheetEditor(index);
            case "map_index" -> showMapEditor(index);
            case "audio_index" -> showAudioEditor(index);
            case "dialogue_index" -> showDialogueEditor(index);
            case "skill_resource_index" -> editorContainer.setCenter(new SkillResourceEditor(cacheManager.getSkillResources().get(index), cacheManager).getView());
            case "skill_tool_index" -> editorContainer.setCenter(new SkillToolEditor(cacheManager.getSkillTools().get(index), cacheManager).getView());
            case "skill_recipe_index" -> editorContainer.setCenter(new SkillRecipeEditor(cacheManager.getSkillRecipes().get(index), cacheManager).getView());
            case "npc_drop_index" -> editorContainer.setCenter(new NpcDropEditor(cacheManager.getNpcDrops().get(index), cacheManager).getView());
            case "fire_log_index" -> editorContainer.setCenter(new FireLogEditor(cacheManager.getFireLogs().get(index), cacheManager).getView());
            case "weapon_index" -> editorContainer.setCenter(new WeaponEditor(cacheManager.getWeapons().get(index), cacheManager).getView());
            case "ammunition_index" -> editorContainer.setCenter(new AmmunitionEditor(cacheManager.getAmmunition().get(index), cacheManager).getView());
            case "spell_index" -> editorContainer.setCenter(new SpellEditor(cacheManager.getSpells().get(index), cacheManager).getView());
            case "region_index" -> editorContainer.setCenter(new RegionEditor(cacheManager.getRegions().get(index), cacheManager).getView());
            case "npc_spawn_index" -> editorContainer.setCenter(new NpcSpawnEditor(cacheManager.getNpcSpawns().get(index), cacheManager).getView());
            case "shop_index" -> editorContainer.setCenter(new ShopEditor(cacheManager.getShops().get(index), cacheManager).getView());
        }
    }

    private void showIndexDashboard(String category) {
        var dash = new VBox(20);
            dash.setAlignment(Pos.CENTER);
        var title = new Label("Index: " + category);
            title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        var addButton = new Button("Add New " + category.replace("_index", ""));
            addButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20 10 20;");
            addButton.setOnAction(_ -> addNewEntry(category));

        dash.getChildren().addAll(title, addButton);
        editorContainer.setCenter(dash);
    }

    private TreeItem<String> findCategoryNode(String category) {
        return treeView.getRoot().getChildren()
            .stream()
            .filter(node ->
                node.getValue().equals(category))
            .findFirst()
            .orElse(null);
    }

    private void addNewEntry(String category) {
        switch (category) {
            case "sprite_index" -> addNewSprite();
            case "item_index" -> cacheManager.addItem();
            case "npc_index" -> cacheManager.addNpc();
            case "gameobject_index" -> cacheManager.addObject();
            case "texture_index" -> cacheManager.addTexture(-1, "#FFFFFF");
            case "spritesheet_index" -> cacheManager.addSpriteSheet(-1, 1, 1, 32, 32);
            case "map_index" -> addNewMap();
            case "audio_index" -> cacheManager.addAudio("new_audio", new byte[0], 0, 0);
            case "dialogue_index" -> cacheManager.addDialogue();
            case "skill_resource_index" -> cacheManager.addSkillResource();
            case "skill_tool_index" -> cacheManager.addSkillTool();
            case "skill_recipe_index" -> cacheManager.addSkillRecipe();
            case "npc_drop_index" -> cacheManager.addNpcDrop();
            case "fire_log_index" -> cacheManager.addFireLog();
            case "weapon_index" -> cacheManager.addWeapon();
            case "ammunition_index" -> cacheManager.addAmmunition();
            case "region_index" -> cacheManager.addRegion();
            case "npc_spawn_index" -> cacheManager.addNpcSpawn();
            case "shop_index" -> cacheManager.addShop();
            case "spell_index" -> cacheManager.addSpell();
        }
        refreshTree();
        // Select the newly added item
        var categoryNode = findCategoryNode(category);
        if (categoryNode != null) {
            categoryNode.setExpanded(true);
            if (!categoryNode.getChildren().isEmpty()) {
                treeView.getSelectionModel().select(categoryNode.getChildren().getLast());
            }
        }
    }

    private void showSpriteEditor(int index) {
        editorContainer.setCenter(new SpriteEditor(cacheManager.getSprites().get(index)).getView());
    }

    private void showItemEditor(int index) {
        editorContainer.setCenter(new ItemEditor(cacheManager.getItems().get(index), cacheManager).getView());
    }

    private void showNpcEditor(int index) {
        editorContainer.setCenter(new NPCEditor(cacheManager.getNpcs().get(index), cacheManager).getView());
    }

    private void showObjectEditor(int index) {
        editorContainer.setCenter(new ObjectEditor(cacheManager.getObjects().get(index), cacheManager).getView());
    }

    private void showTextureEditor(int index) {
        editorContainer.setCenter(new TextureEditor(cacheManager.getTextures().get(index), cacheManager).getView());
    }

    private void showSpriteSheetEditor(int index) {
        editorContainer.setCenter(new SpriteSheetEditor(cacheManager.getSpriteSheets().get(index), cacheManager).getView());
    }

    private void showMapEditor(int index) {
        editorContainer.setCenter(new MapEditor(cacheManager.getMaps().get(index)).getView());
    }

    private void showAudioEditor(int index) {
        editorContainer.setCenter(new AudioEditor(cacheManager.getAudio().get(index), cacheManager).getView());
    }

    private void showDialogueEditor(int index) {
        editorContainer.setCenter(new DialogueEditor(cacheManager.getDialogues().get(index), cacheManager).getView());
    }

    private void addNewSprite() {
        cacheManager.addSprite(new byte[0], 0, 0);
    }
    
    private void addNewMap() {
        cacheManager.addMap(new byte[0]);
    }

    static void main(String[] args) {
        launch(args);
    }
}

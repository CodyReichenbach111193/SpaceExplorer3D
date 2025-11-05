package com.spaceexplorer.ai;

import com.spaceexplorer.entities.*;
import com.spaceexplorer.util.*;
import com.spaceexplorer.behavior.*;

import java.util.*;
import java.util.concurrent.*;

public class AISystem {
    
    private Map<UUID, AlienAI> alienAIs;
    private Map<UUID, WildlifeAI> wildlifeAIs;
    private Map<UUID, ColonyAI> colonyAIs;
    private Map<UUID, SpacecraftAI> spacecraftAIs;
    
    private BehaviorTreeManager behaviorTreeManager;
    private PathfindingSystem pathfindingSystem;
    private DecisionMakingSystem decisionMakingSystem;
    private LearningSystem learningSystem;
    
    private ExecutorService aiThreadPool;
    private Queue<AITask> taskQueue;
    
    public AISystem() {
        this.alienAIs = new ConcurrentHashMap<>();
        this.wildlifeAIs = new ConcurrentHashMap<>();
        this.colonyAIs = new ConcurrentHashMap<>();
        this.spacecraftAIs = new ConcurrentHashMap<>();
        
        this.behaviorTreeManager = new BehaviorTreeManager();
        this.pathfindingSystem = new PathfindingSystem();
        this.decisionMakingSystem = new DecisionMakingSystem();
        this.learningSystem = new LearningSystem();
        
        this.aiThreadPool = Executors.newFixedThreadPool(4);
        this.taskQueue = new ConcurrentLinkedQueue<>();
    }
    
    public void initialize() {
        behaviorTreeManager.loadBehaviorTrees("ai/behaviors/");
        pathfindingSystem.initialize();
        decisionMakingSystem.initialize();
        learningSystem.initialize();
    }
    
    public void initializeAlienAI(Collection<AlienCivilization> civilizations) {
        for (AlienCivilization civ : civilizations) {
            AlienAI alienAI = new AlienAI(civ);
            alienAI.initialize();
            alienAIs.put(civ.getId(), alienAI);
        }
    }
    
    public void initializeWildlifeAI(Collection<LifeForm> lifeForms) {
        for (LifeForm life : lifeForms) {
            WildlifeAI wildlifeAI = new WildlifeAI(life);
            wildlifeAI.initialize();
            wildlifeAIs.put(life.getId(), wildlifeAI);
        }
    }
    
    public void initializeColonyAI(Collection<Colony> colonies) {
        for (Colony colony : colonies) {
            ColonyAI colonyAI = new ColonyAI(colony);
            colonyAI.initialize();
            colonyAIs.put(colony.getId(), colonyAI);
        }
    }
    
    public void initializeSpacecraftAI(Collection<Spacecraft> spacecraft) {
        for (Spacecraft craft : spacecraft) {
            SpacecraftAI craftAI = new SpacecraftAI(craft);
            craftAI.initialize();
            spacecraftAIs.put(craft.getId(), craftAI);
        }
    }
    
    public void update(float deltaTime) {
        // Process AI tasks in parallel
        aiThreadPool.submit(() -> {
            updateAlienAIs(deltaTime);
            updateWildlifeAIs(deltaTime);
            updateColonyAIs(deltaTime);
            updateSpacecraftAIs(deltaTime);
        });
        
        // Process queued tasks
        processTaskQueue();
        
        // Update learning system
        learningSystem.update(deltaTime);
        
        // Update behavior tree manager
        behaviorTreeManager.update(deltaTime);
    }
    
    private void updateAlienAIs(float deltaTime) {
        for (AlienAI alienAI : alienAIs.values()) {
            alienAI.think(deltaTime);
            alienAI.makeDecisions();
            alienAI.executeActions();
        }
    }
    
    private void updateWildlifeAIs(float deltaTime) {
        for (WildlifeAI wildlifeAI : wildlifeAIs.values()) {
            wildlifeAI.think(deltaTime);
            wildlifeAI.makeDecisions();
            wildlifeAI.executeActions();
        }
    }
    
    private void updateColonyAIs(float deltaTime) {
        for (ColonyAI colonyAI : colonyAIs.values()) {
            colonyAI.think(deltaTime);
            colonyAI.makeDecisions();
            colonyAI.executeActions();
        }
    }
    
    private void updateSpacecraftAIs(float deltaTime) {
        for (SpacecraftAI craftAI : spacecraftAIs.values()) {
            craftAI.think(deltaTime);
            craftAI.makeDecisions();
            craftAI.executeActions();
        }
    }
    
    private void processTaskQueue() {
        while (!taskQueue.isEmpty()) {
            AITask task = taskQueue.poll();
            aiThreadPool.submit(task);
        }
    }
    
    public void addTask(AITask task) {
        taskQueue.add(task);
    }
    
    public AlienAI getAlienAI(UUID id) { return alienAIs.get(id); }
    public WildlifeAI getWildlifeAI(UUID id) { return wildlifeAIs.get(id); }
    public ColonyAI getColonyAI(UUID id) { return colonyAIs.get(id); }
    public SpacecraftAI getSpacecraftAI(UUID id) { return spacecraftAIs.get(id); }
}

// Physics Engine Classes

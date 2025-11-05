package com.spaceexplorer.entities;

import com.spaceexplorer.physics.*;
import com.spaceexplorer.render.*;
import com.spaceexplorer.resources.*;
import com.spaceexplorer.terrain.*;
import com.spaceexplorer.util.*;

import java.util.*;
import java.io.Serializable;

/**
 * Represents a planetary body in the space game.
 * Provides comprehensive planetary simulation including atmospheres, terrain,
 * climate systems, habitability, resources, and colonization potential.
 * Supports various planet types from gas giants to terrestrial worlds.
 *
 * @author Space Explorer Development Team
 */
public class Planet extends CelestialBody {

    // ==============================================
    // PLANET CLASSIFICATION
    // ==============================================

    /** Classification of planet type */
    protected PlanetType planetType;

    /** Planet subtype for more specific categorization */
    protected PlanetSubtype subtype;

    /** Formation mechanism */
    protected FormationType formationType;

    // ==============================================
    // PLANETARY STRUCTURE
    // ==============================================

    /** Core structure and properties */
    protected CoreStructure coreStructure;

    /** Mantle composition and behavior */
    protected MantleStructure mantleStructure;

    /** Crust composition and thickness */
    protected CrustStructure crustStructure;

    /** Magnetic field properties */
    protected MagneticField magneticField;

    // ==============================================
    // ATMOSPHERIC SYSTEM
    // ==============================================

    /** Atmospheric composition and properties */
    protected PlanetaryAtmosphere atmosphere;

    /** Weather system simulation */
    protected WeatherSystem weatherSystem;

    /** Climate patterns and zones */
    protected ClimateSystem climateSystem;

    /** Atmospheric escape and retention */
    protected AtmosphericEscape atmosphericEscape;

    // ==============================================
    // SURFACE SYSTEMS
    // ==============================================

    /** Terrain generation and features */
    protected TerrainSystem terrainSystem;

    /** Ocean and water systems */
    protected OceanSystem oceanSystem;

    /** Ice caps and glacial systems */
    protected IceSystem iceSystem;

    /** Volcanic activity and tectonics */
    protected VolcanicSystem volcanicSystem;

    /** Tectonic plate system */
    protected TectonicSystem tectonicSystem;

    // ==============================================
    // RESOURCE SYSTEMS
    // ==============================================

    /** Surface mineral deposits */
    protected List<MineralDeposit> mineralDeposits;

    /** Atmospheric resources */
    protected List<AtmosphericResource> atmosphericResources;

    /** Energy sources (solar, geothermal, etc.) */
    protected List<EnergySource> energySources;

    /** Water resources (if applicable) */
    protected WaterResource waterResource;

    // ==============================================
    // HABITABILITY AND LIFE
    // ==============================================

    /** Habitability assessment */
    protected HabitabilityAssessment habitability;

    /** Indigenous life forms */
    protected List<IndigenousLife> indigenousLife;

    /** Pre-existing civilizations */
    protected List<AlienCivilization> civilizations;

    /** Colonization potential */
    protected ColonizationAssessment colonizationPotential;

    // ==============================================
    // ORBITAL CHARACTERISTICS
    // ==============================================

    /** Natural satellites (moons) */
    protected List<Moon> moons;

    /** Ring system (if present) */
    protected RingSystem ringSystem;

    /** Trojan asteroids or co-orbital objects */
    protected List<CoOrbitalObject> coOrbitalObjects;

    // ==============================================
    // EXPLORATION AND DISCOVERY
    // ==============================================

    /** Exploration status and data */
    protected ExplorationData explorationData;

    /** Scientific discoveries */
    protected List<ScientificDiscovery> discoveries;

    /**扫描数据和地图信息 */
    protected ScanData scanData;

    // ==============================================
    // CONSTRUCTORS
    // ==============================================

    /**
     * Default constructor for Planet
     */
    public Planet() {
        super();
        this.objectType = UUIDUtil.ObjectType.PLANET;
        this.bodyType = CelestialBodyType.PLANET;
        this.planetType = PlanetType.TERRESTRIAL;
        this.subtype = PlanetSubtype.ROCKY;
        this.formationType = FormationType.ACCRETION;

        initializePlanetarySystems();
    }

    /**
     * Constructor with name and position
     */
    public Planet(String name, Vector3f position) {
        this();
        this.name = name;
        this.position = position;
    }

    /**
     * Constructor with complete planetary properties
     */
    public Planet(String name, Vector3f position, PlanetType type, float mass, float radius, Star parentStar) {
        this(name, position);
        this.planetType = type;
        this.mass = mass;
        this.radius = radius;
        this.parentStar = parentStar;

        calculatePlanetaryProperties();
        initializePlanetaryStructure();
        generateAtmosphere();
        generateResources();
    }

    /**
     * Initialize all planetary systems
     */
    private void initializePlanetarySystems() {
        this.moons = new ArrayList<>();
        this.mineralDeposits = new ArrayList<>();
        this.atmosphericResources = new ArrayList<>();
        this.energySources = new ArrayList<>();
        this.indigenousLife = new ArrayList<>();
        this.civilizations = new ArrayList<>();
        this.coOrbitalObjects = new ArrayList<>();
        this.discoveries = new ArrayList<>();

        this.explorationData = new ExplorationData();
        this.scanData = new ScanData();
    }

    /**
     * Calculate planetary properties based on mass and type
     */
    private void calculatePlanetaryProperties() {
        // Density based on planet type
        density = calculateDensityForType();

        // Surface gravity
        surfaceGravity = calculateSurfaceGravity();

        // Escape velocity
        escapeVelocity = calculateEscapeVelocity();

        // Magnetic field potential
        calculateMagneticFieldPotential();

        // Atmospheric retention
        calculateAtmosphericRetention();

        // Habitability factors
        calculateHabitability();
    }

    /**
     * Initialize planetary internal structure
     */
    private void initializePlanetaryStructure() {
        this.coreStructure = new CoreStructure(this);
        this.mantleStructure = new MantleStructure(this);
        this.crustStructure = new CrustStructure(this);
        this.magneticField = new MagneticField(this);

        // Initialize geological activity
        initializeGeologicalActivity();
    }

    // ==============================================
    // ABSTRACT METHOD IMPLEMENTATIONS
    // ==============================================

    @Override
    public void update(float deltaTime) {
        // Update planetary systems
        updateGeologicalSystems(deltaTime);
        updateAtmosphericSystems(deltaTime);
        updateSurfaceSystems(deltaTime);
        updateOrbitalSystems(deltaTime);
        updateResourceSystems(deltaTime);
        updateLifeSystems(deltaTime);
        updateColonization(deltaTime);
    }

    @Override
    public Renderable getRenderable() {
        return new PlanetRenderable(this);
    }

    @Override
    public Collider getCollider() {
        return new SphereCollider(radius);
    }

    @Override
    public float calculateMass() {
        return mass;
    }

    @Override
    public SurfaceFeatures getSurfaceFeatures() {
        return new PlanetarySurfaceFeatures(this);
    }

    @Override
    public boolean canSupportLife() {
        return habitability.canSupportLife();
    }

    @Override
    public float getHabitabilityScore() {
        return habitability.getOverallHabitabilityScore();
    }

    // ==============================================
    // PLANETARY GENERATION
    // ==============================================

    /**
     * Generate planetary characteristics based on formation parameters
     */
    public void generatePlanetaryCharacteristics(float distanceFromStar, Star parentStar, float protoplanetaryMass) {
        this.parentStar = parentStar;

        // Determine planet type based on formation location and mass
        planetType = determinePlanetType(distanceFromStar, protoplanetaryMass, parentStar);

        // Calculate physical properties
        calculatePhysicalProperties(distanceFromStar, protoplanetaryMass);

        // Generate internal structure
        generateInternalStructure();

        // Generate atmosphere
        generateAtmosphere();

        // Generate surface features
        generateSurfaceFeatures();

        // Generate resources
        generateResources();

        // Assess habitability
        assessHabitability();
    }

    /**
     * Determine planet type based on formation conditions
     */
    private PlanetType determinePlanetType(float distanceFromStar, float mass, Star parentStar) {
        // Frost line analysis
        float frostLine = calculateFrostLine(parentStar);

        // Temperature estimation
        float equilibriumTemp = calculateEquilibriumTemperature(distanceFromStar, parentStar);

        // Mass-based classification
        if (mass > 300 * EARTH_MASS) {
            return PlanetType.GAS_GIANT;
        } else if (mass > 15 * EARTH_MASS) {
            return PlanetType.ICE_GIANT;
        } else if (distanceFromStar < frostLine && mass > 0.1 * EARTH_MASS) {
            return PlanetType.SUPER_EARTH;
        } else if (distanceFromStar < frostLine) {
            return PlanetType.ROCKY;
        } else if (distanceFromStar < frostLine * 1.5) {
            return PlanetType.OCEAN_WORLD;
        } else if (equilibriumTemp < 150) {
            return PlanetType.ICE_WORLD;
        } else {
            return PlanetType.DESERT;
        }
    }

    /**
     * Calculate physical properties from mass and distance
     */
    private void calculatePhysicalProperties(float distanceFromStar, float mass) {
        this.mass = mass;

        // Radius-mass relationship varies by type
        switch (planetType) {
            case GAS_GIANT:
            case ICE_GIANT:
                radius = (float) (Math.pow(mass / EARTH_MASS, 0.27) * EARTH_RADIUS);
                break;
            case SUPER_EARTH:
                radius = (float) (Math.pow(mass / EARTH_MASS, 0.28) * EARTH_RADIUS);
                break;
            case ROCKY:
            case OCEAN_WORLD:
            case DESERT:
            case ICE_WORLD:
            default:
                radius = (float) (Math.pow(mass / EARTH_MASS, 0.27) * EARTH_RADIUS);
                break;
        }

        // Density calculation
        density = calculateDensityForType();

        // Rotation period (simplified)
        rotationalPeriod = calculateRotationPeriod();

        // Axial tilt
        axialTilt = calculateAxialTilt();

        // Update physics
        updatePhysicalProperties();
    }

    /**
     * Generate internal structure
     */
    private void generateInternalStructure() {
        if (coreStructure != null) {
            coreStructure.generateCore();
        }

        if (mantleStructure != null) {
            mantleStructure.generateMantle();
        }

        if (crustStructure != null) {
            crustStructure.generateCrust();
        }

        // Generate magnetic field if conditions allow
        if (canGenerateMagneticField()) {
            magneticField.generateField();
        }
    }

    // ==============================================
    // ATMOSPHERIC SYSTEM
    // ==============================================

    /**
     * Generate planetary atmosphere
     */
    private void generateAtmosphere() {
        this.atmosphere = new PlanetaryAtmosphere(this);

        // Determine if planet can retain atmosphere
        if (canRetainAtmosphere()) {
            atmosphere.generateAtmosphere();

            // Generate weather system
            if (atmosphere.hasWeather()) {
                this.weatherSystem = new WeatherSystem(this);
                weatherSystem.initialize();
            }

            // Generate climate system
            if (atmosphere.hasClimate()) {
                this.climateSystem = new ClimateSystem(this);
                climateSystem.initialize();
            }

            // Generate atmospheric escape
            this.atmosphericEscape = new AtmosphericEscape(this);
            atmosphericEscape.calculateEscapeRates();
        }
    }

    /**
     * Update atmospheric systems
     */
    private void updateAtmosphericSystems(float deltaTime) {
        if (atmosphere != null) {
            atmosphere.update(deltaTime);
        }

        if (weatherSystem != null) {
            weatherSystem.update(deltaTime);
        }

        if (climateSystem != null) {
            climateSystem.update(deltaTime);
        }

        if (atmosphericEscape != null) {
            atmosphericEscape.update(deltaTime);
        }
    }

    // ==============================================
    // SURFACE SYSTEMS
    // ==============================================

    /**
     * Generate surface features and terrain
     */
    private void generateSurfaceFeatures() {
        // Generate terrain system
        if (hasSurface()) {
            this.terrainSystem = new TerrainSystem(this);
            terrainSystem.generateTerrain();

            // Generate geological features
            generateGeologicalFeatures();
        }

        // Generate ocean system if applicable
        if (hasOceans()) {
            this.oceanSystem = new OceanSystem(this);
            oceanSystem.initialize();
        }

        // Generate ice system if applicable
        if (hasIce()) {
            this.iceSystem = new IceSystem(this);
            iceSystem.initialize();
        }

        // Generate volcanic and tectonic systems
        if (hasGeologicalActivity()) {
            this.volcanicSystem = new VolcanicSystem(this);
            this.tectonicSystem = new TectonicSystem(this);

            volcanicSystem.initialize();
            tectonicSystem.initialize();
        }
    }

    /**
     * Update surface systems
     */
    private void updateSurfaceSystems(float deltaTime) {
        if (terrainSystem != null) {
            terrainSystem.update(deltaTime);
        }

        if (oceanSystem != null) {
            oceanSystem.update(deltaTime);
        }

        if (iceSystem != null) {
            iceSystem.update(deltaTime);
        }

        if (volcanicSystem != null) {
            volcanicSystem.update(deltaTime);
        }

        if (tectonicSystem != null) {
            tectonicSystem.update(deltaTime);
        }
    }

    // ==============================================
    // RESOURCE SYSTEM
    // ==============================================

    /**
     * Generate resource deposits and availability
     */
    private void generateResources() {
        // Generate mineral deposits
        generateMineralDeposits();

        // Generate atmospheric resources
        generateAtmosphericResources();

        // Generate energy sources
        generateEnergySources();

        // Generate water resources
        generateWaterResources();
    }

    /**
     * Generate mineral deposits based on planet type and composition
     */
    private void generateMineralDeposits() {
        // Common minerals based on planet type
        List<MineralType> commonMinerals = getCommonMineralsForType();

        for (MineralType mineralType : commonMinerals) {
            int depositCount = calculateDepositCount(mineralType);

            for (int i = 0; i < depositCount; i++) {
                MineralDeposit deposit = new MineralDeposit(this, mineralType);
                deposit.generateDeposit();
                mineralDeposits.add(deposit);
            }
        }

        // Generate rare minerals
        generateRareMineralDeposits();
    }

    /**
     * Generate energy sources
     */
    private void generateEnergySources() {
        // Solar energy availability
        if (parentStar != null) {
            float distance = position.distance(parentStar.getPosition());
            float solarInsolation = calculateSolarInsolation(distance, parentStar);

            EnergySource solarSource = new EnergySource("Solar", EnergySourceType.SOLAR, solarInsolation);
            energySources.add(solarSource);
        }

        // Geothermal energy
        if (hasGeologicalActivity()) {
            float geothermalPotential = calculateGeothermalPotential();
            EnergySource geothermalSource = new EnergySource("Geothermal", EnergySourceType.GEOTHERMAL, geothermalPotential);
            energySources.add(geothermalSource);
        }

        // Wind energy (if atmosphere present)
        if (hasAtmosphere() && atmosphere != null) {
            float windPotential = calculateWindEnergyPotential();
            EnergySource windSource = new EnergySource("Wind", EnergySourceType.WIND, windPotential);
            energySources.add(windSource);
        }
    }

    // ==============================================
    // HABITABILITY ASSESSMENT
    // ==============================================

    /**
     * Assess habitability for different types of life
     */
    private void assessHabitability() {
        this.habitability = new HabitabilityAssessment(this);
        habitability.assessHabitability();

        // Check for existing life
        if (habitability.canSupportLife() && RandomUtil.nextFloat() < habitability.getLifeProbability()) {
            generateIndigenousLife();
        }

        // Assess colonization potential
        this.colonizationPotential = new ColonizationAssessment(this);
        colonizationPotential.assessColonizationPotential();
    }

    /**
     * Generate indigenous life forms
     */
    private void generateIndigenousLife() {
        int lifeFormCount = RandomUtil.nextInt(1, 5);

        for (int i = 0; i < lifeFormCount; i++) {
            IndigenousLife lifeForm = new IndigenousLife(this);
            lifeForm.generateLife();
            indigenousLife.add(lifeForm);
        }

        // Chance for civilization
        if (RandomUtil.nextFloat() < 0.1f) {
            generateCivilization();
        }
    }

    // ==============================================
    // ORBITAL SYSTEM
    // ==============================================

    /**
     * Generate moons for the planet
     */
    public void generateMoons() {
        int moonCount = calculateMoonCount();

        for (int i = 0; i < moonCount; i++) {
            Moon moon = new Moon(this);
            moon.generateOrbit();
            moons.add(moon);
        }
    }

    /**
     * Generate ring system if applicable
     */
    public void generateRings() {
        if (shouldHaveRings()) {
            this.ringSystem = new RingSystem(this);
            ringSystem.generateRings();
        }
    }

    /**
     * Update orbital systems
     */
    private void updateOrbitalSystems(float deltaTime) {
        // Update moons
        for (Moon moon : moons) {
            moon.update(deltaTime);
        }

        // Update ring system
        if (ringSystem != null) {
            ringSystem.update(deltaTime);
        }

        // Update co-orbital objects
        for (CoOrbitalObject coOrbital : coOrbitalObjects) {
            coOrbital.update(deltaTime);
        }
    }

    // ==============================================
    // COLONIZATION SYSTEM
    // ==============================================

    /**
     * Update colonization systems
     */
    private void updateColonization(float deltaTime) {
        // Update existing colonies
        for (Colony colony : colonizationPotential.getExistingColonies()) {
            colony.update(deltaTime);
        }

        // Check for new colonization opportunities
        if (colonizationPotential.canAcceptColonists()) {
            // Handle colonization events
            handleColonizationEvents();
        }
    }

    /**
     * Attempt to establish a colony
     */
    public boolean establishColony(ColonyType colonyType, float population) {
        if (colonizationPotential.canEstablishColony(colonyType)) {
            Colony newColony = new Colony(this, colonyType, population);
            colonizationPotential.addColony(newColony);
            return true;
        }
        return false;
    }

    // ==============================================
    // RESOURCE MANAGEMENT
    // ==============================================

    /**
     * Extract resources from the planet
     */
    public Map<ResourceType, Float> extractResources(ResourceExtractionRequest request) {
        Map<ResourceType, Float> extracted = new HashMap<>();

        // Extract from mineral deposits
        for (MineralDeposit deposit : mineralDeposits) {
            if (deposit.canExtract(request.getResourceType())) {
                float amount = deposit.extract(request.getAmount() / mineralDeposits.size());
                extracted.put(request.getResourceType(),
                    extracted.getOrDefault(request.getResourceType(), 0f) + amount);
            }
        }

        // Extract from atmosphere
        if (hasAtmosphere() && atmosphere != null) {
            Map<ResourceType, Float> atmosphericExtracted = atmosphere.extractResources(request);
            for (Map.Entry<ResourceType, Float> entry : atmosphericExtracted.entrySet()) {
                extracted.put(entry.getKey(),
                    extracted.getOrDefault(entry.getKey(), 0f) + entry.getValue());
            }
        }

        return extracted;
    }

    /**
     * Get available resources on the planet
     */
    public Map<ResourceType, Float> getAvailableResources() {
        Map<ResourceType, Float> available = new HashMap<>();

        // Count mineral deposits
        Map<ResourceType, Float> mineralResources = new HashMap<>();
        for (MineralDeposit deposit : mineralDeposits) {
            mineralResources.put(deposit.getResourceType(),
                mineralResources.getOrDefault(deposit.getResourceType(), 0f) + deposit.getRemainingAmount());
        }
        available.putAll(mineralResources);

        // Add atmospheric resources
        if (hasAtmosphere() && atmosphere != null) {
            Map<ResourceType, Float> atmosphericResources = atmosphere.getAvailableResources();
            for (Map.Entry<ResourceType, Float> entry : atmosphericResources.entrySet()) {
                available.put(entry.getKey(),
                    available.getOrDefault(entry.getKey(), 0f) + entry.getValue());
            }
        }

        return available;
    }

    // ==============================================
    // EXPLORATION SYSTEM
    // ==============================================

    /**
     * Perform planetary scan
     */
    public ScanResult performScan(ScanType scanType, float scanResolution) {
        ScanResult result = new ScanResult(this, scanType);

        switch (scanType) {
            case BASIC:
                performBasicScan(result);
                break;
            case DETAILED:
                performDetailedScan(result, scanResolution);
                break;
            case COMPREHENSIVE:
                performComprehensiveScan(result, scanResolution);
                break;
        }

        // Update exploration data
        explorationData.updateWithScanResult(result);
        return result;
    }

    /**
     * Update scanning data
     */
    private void updateScanData(ScanResult result) {
        scanData.addScanResult(result);
    }

    // ==============================================
    // CALCULATION METHODS
    // ==============================================

    private float calculateDensityForType() {
        switch (planetType) {
            case GAS_GIANT: return 1300f; // kg/m³
            case ICE_GIANT: return 1300f;
            case SUPER_EARTH: return 5500f;
            case ROCKY: return 5500f;
            case OCEAN_WORLD: return 1500f;
            case DESERT: return 4000f;
            case ICE_WORLD: return 2000f;
            default: return 5500f;
        }
    }

    private float calculateRotationPeriod() {
        // Simplified rotation period calculation
        switch (planetType) {
            case GAS_GIANT: return 10f; // hours
            case ICE_GIANT: return 17f;
            case SUPER_EARTH: return 20f;
            case ROCKY: return 24f;
            case OCEAN_WORLD: return 25f;
            case DESERT: return 30f;
            case ICE_WORLD: return 40f;
            default: return 24f;
        }
    }

    private float calculateAxialTilt() {
        // Random axial tilt based on planet type
        switch (planetType) {
            case GAS_GIANT: return RandomUtil.nextUniformFloat(0f, 5f);
            case ICE_GIANT: return RandomUtil.nextUniformFloat(0f, 10f);
            case ROCKY: return RandomUtil.nextUniformFloat(0f, 45f);
            case OCEAN_WORLD: return RandomUtil.nextUniformFloat(0f, 30f);
            case DESERT: return RandomUtil.nextUniformFloat(0f, 60f);
            case ICE_WORLD: return RandomUtil.nextUniformFloat(0f, 90f);
            default: return RandomUtil.nextUniformFloat(0f, 45f);
        }
    }

    private float calculateFrostLine(Star parentStar) {
        // Frost line is approximately 2-3 AU from the star
        return 2.5f * ASTRONOMICAL_UNIT;
    }

    private float calculateEquilibriumTemperature(float distanceFromStar, Star parentStar) {
        float solarConstant = parentStar.getLuminosity() * 3.828e26f / (4 * Math.PI * distanceFromStar * distanceFromStar);
        float albedo = getAlbedo();
        return (float) Math.pow(solarConstant * (1 - albedo) / (16 * Math.PI * 5.670374419e-8), 0.25);
    }

    private boolean canRetainAtmosphere() {
        return escapeVelocity > 5000f; // Simplified atmospheric retention criterion
    }

    private boolean hasSurface() {
        return planetType.hasSurface();
    }

    private boolean hasOceans() {
        return planetType == PlanetType.OCEAN_WORLD ||
               (planetType == PlanetType.TERRESTRIAL && hasWater());
    }

    private boolean hasIce() {
        return planetType == PlanetType.ICE_WORLD || temperature < 273f;
    }

    private boolean hasGeologicalActivity() {
        return mass > 0.1 * EARTH_MASS && (planetType == PlanetType.ROCKY || planetType == PlanetType.SUPER_EARTH);
    }

    private boolean canGenerateMagneticField() {
        return mass > 0.1 * EARTH_MASS && hasMoltenCore();
    }

    private boolean hasMoltenCore() {
        // Simplified - most rocky planets above 0.1 Earth masses likely have molten cores
        return mass > 0.1 * EARTH_MASS;
    }

    private float calculateSolarInsolation(float distance, Star parentStar) {
        float solarConstant = parentStar.getLuminosity() * 3.828e26f / (4 * Math.PI * distance * distance);
        return solarConstant / 1000f; // Convert to kW/m²
    }

    private float calculateGeothermalPotential() {
        // Simplified geothermal potential
        return hasGeologicalActivity() ? 1.0f : 0.0f;
    }

    private float calculateWindEnergyPotential() {
        // Simplified wind energy potential
        return hasAtmosphere() ? 0.5f : 0.0f;
    }

    private int calculateMoonCount() {
        // Moon count based on planet type and mass
        switch (planetType) {
            case GAS_GIANT: return RandomUtil.nextInt(20, 80);
            case ICE_GIANT: return RandomUtil.nextInt(5, 25);
            case SUPER_EARTH: return RandomUtil.nextInt(1, 5);
            case ROCKY: return RandomUtil.nextInt(0, 3);
            case OCEAN_WORLD: return RandomUtil.nextInt(0, 4);
            case DESERT: return RandomUtil.nextInt(0, 2);
            case ICE_WORLD: return RandomUtil.nextInt(0, 2);
            default: return RandomUtil.nextInt(0, 2);
        }
    }

    private boolean shouldHaveRings() {
        // Gas giants and some ice giants can have rings
        return (planetType == PlanetType.GAS_GIANT || planetType == PlanetType.ICE_GIANT) &&
               RandomUtil.nextFloat() < 0.7f;
    }

    private float calculateHabitability() {
        // Calculate basic habitability factors
        float temperature = getSurfaceTemperature();
        float pressure = getSurfacePressure();
        float distanceFromStar = parentStar != null ?
            position.distance(parentStar.getPosition()) / ASTRONOMICAL_UNIT : 0f;

        // Simplified habitability calculation
        float tempScore = 1.0f - Math.abs(temperature - 288f) / 100f; // Optimal at ~15°C
        float pressureScore = pressure > 0.1f ? 1.0f : 0.0f; // Minimum pressure requirement
        float distanceScore = 1.0f - Math.abs(distanceFromStar - 1.0f); // Optimal at 1 AU

        return Math.max(0, Math.min(1, (tempScore + pressureScore + distanceScore) / 3.0f));
    }

    // ==============================================
    // UTILITY METHODS
    // ==============================================

    public float getSurfaceTemperature() {
        if (atmosphere != null) {
            return atmosphere.getSurfaceTemperature();
        }
        // Calculate equilibrium temperature if no atmosphere
        return calculateEquilibriumTemperature(position.distance(parentStar.getPosition()), parentStar);
    }

    public float getSurfacePressure() {
        return atmosphere != null ? atmosphere.getSurfacePressure() : 0f;
    }

    public float getAlbedo() {
        // Base albedo based on planet type
        switch (planetType) {
            case GAS_GIANT: return 0.5f;
            case ICE_GIANT: return 0.5f;
            case OCEAN_WORLD: return 0.3f;
            case ICE_WORLD: return 0.6f;
            case DESERT: return 0.4f;
            case ROCKY: return 0.3f;
            case SUPER_EARTH: return 0.3f;
            default: return 0.3f;
        }
    }

    public float getTerraformingIndex() {
        // Assessment of how easy it would be to terraform this planet
        float difficulty = 1.0f;

        // Atmospheric factors
        if (!hasAtmosphere()) difficulty *= 2.0f;
        else if (atmosphere.getSurfacePressure() < 0.1f) difficulty *= 1.5f;

        // Temperature factors
        float temperature = getSurfaceTemperature();
        if (temperature < 200f || temperature > 400f) difficulty *= 2.0f;

        // Magnetic field factors
        if (!hasMagneticField()) difficulty *= 1.3f;

        return 1.0f / difficulty;
    }

    // ==============================================
    // GETTERS AND SETTERS
    // ==============================================

    public PlanetType getPlanetType() { return planetType; }
    public void setPlanetType(PlanetType planetType) {
        this.planetType = planetType;
        markForUpdate();
    }

    public PlanetSubtype getSubtype() { return subtype; }
    public void setSubtype(PlanetSubtype subtype) { this.subtype = subtype; }

    public FormationType getFormationType() { return formationType; }
    public void setFormationType(FormationType formationType) { this.formationType = formationType; }

    public CoreStructure getCoreStructure() { return coreStructure; }
    public MantleStructure getMantleStructure() { return mantleStructure; }
    public CrustStructure getCrustStructure() { return crustStructure; }
    public MagneticField getMagneticField() { return magneticField; }

    public PlanetaryAtmosphere getAtmosphere() { return atmosphere; }
    public WeatherSystem getWeatherSystem() { return weatherSystem; }
    public ClimateSystem getClimateSystem() { return climateSystem; }
    public AtmosphericEscape getAtmosphericEscape() { return atmosphericEscape; }

    public TerrainSystem getTerrainSystem() { return terrainSystem; }
    public OceanSystem getOceanSystem() { return oceanSystem; }
    public IceSystem getIceSystem() { return iceSystem; }
    public VolcanicSystem getVolcanicSystem() { return volcanicSystem; }
    public TectonicSystem getTectonicSystem() { return tectonicSystem; }

    public List<MineralDeposit> getMineralDeposits() { return mineralDeposits; }
    public List<AtmosphericResource> getAtmosphericResources() { return atmosphericResources; }
    public List<EnergySource> getEnergySources() { return energySources; }
    public WaterResource getWaterResource() { return waterResource; }

    public HabitabilityAssessment getHabitability() { return habitability; }
    public List<IndigenousLife> getIndigenousLife() { return indigenousLife; }
    public List<AlienCivilization> getCivilizations() { return civilizations; }
    public ColonizationAssessment getColonizationPotential() { return colonizationPotential; }

    public List<Moon> getMoons() { return moons; }
    public RingSystem getRingSystem() { return ringSystem; }
    public List<CoOrbitalObject> getCoOrbitalObjects() { return coOrbitalObjects; }

    public ExplorationData getExplorationData() { return explorationData; }
    public List<ScientificDiscovery> getDiscoveries() { return discoveries; }
    public ScanData getScanData() { return scanData; }

    public boolean hasMagneticField() {
        return magneticField != null && magneticField.isGenerated();
    }

    public boolean hasWater() {
        return oceanSystem != null || iceSystem != null;
    }

    public Star getParentStar() { return (Star) parent; }
    public void setParentStar(Star parentStar) {
        this.parent = parentStar;
        markForUpdate();
    }

    // ==============================================
    // ENUMS AND NESTED CLASSES
    // ==============================================

    /**
     * Planet classification types
     */
    public enum PlanetType {
        GAS_GIANT(false, true, false, true, false, false, 0.1f, 0.0f),
        ICE_GIANT(false, true, false, true, false, false, 0.1f, 0.0f),
        SUPER_EARTH(true, true, true, true, true, true, 0.8f, 0.5f),
        ROCKY(true, true, false, true, true, true, 0.7f, 0.3f),
        OCEAN_WORLD(true, true, true, true, false, true, 0.9f, 0.4f),
        DESERT(true, false, false, true, false, true, 0.3f, 0.1f),
        ICE_WORLD(true, false, false, true, false, true, 0.1f, 0.0f);

        public final boolean hasSurface;
        public final boolean canHaveAtmosphere;
        public final boolean canHaveWater;
        public final boolean canHaveMagneticField;
        public final boolean canHaveVolcanoes;
        public final boolean canHaveTectonics;
        public final float baseHabitability;
        public final float baseTerraformingDifficulty;

        PlanetType(boolean hasSurface, boolean canHaveAtmosphere, boolean canHaveWater,
                  boolean canHaveMagneticField, boolean canHaveVolcanoes, boolean canHaveTectonics,
                  float baseHabitability, float baseTerraformingDifficulty) {
            this.hasSurface = hasSurface;
            this.canHaveAtmosphere = canHaveAtmosphere;
            this.canHaveWater = canHaveWater;
            this.canHaveMagneticField = canHaveMagneticField;
            this.canHaveVolcanoes = canHaveVolcanoes;
            this.canHaveTectonics = canHaveTectonics;
            this.baseHabitability = baseHabitability;
            this.baseTerraformingDifficulty = baseTerraformingDifficulty;
        }

        public boolean hasSurface() { return hasSurface; }
        public boolean canHaveAtmosphere() { return canHaveAtmosphere; }
        public boolean canHaveWater() { return canHaveWater; }
        public boolean canHaveMagneticField() { return canHaveMagneticField; }
        public boolean canHaveVolcanoes() { return canHaveVolcanoes; }
        public boolean canHaveTectonics() { return canHaveTectonics; }
        public boolean isHabitable() { return baseHabitability > 0.3f; }
        public boolean isColonizable() { return baseHabitability > 0.2f; }
        public float getTerrainComplexity() { return baseTerraformingDifficulty; }
    }

    public enum PlanetSubtype {
        ROCKY, DESERT, OCEAN, ICE, GAS, ICE_GIANT, SUPER_EARTH, MINI_NEPTUNE
    }

    public enum FormationType {
        ACCRETION, CAPTURED, COLLISIONAL, PROTOPLANETARY
    }

    // ==============================================
    // DEBUG AND STRING REPRESENTATION
    // ==============================================

    @Override
    public String toString() {
        return String.format("Planet[%s - %s, Mass: %.2f M⊕, Radius: %.2f R⊕, Distance: %.2f AU]",
                           name, planetType, mass / EARTH_MASS, radius / EARTH_RADIUS,
                           parentStar != null ? position.distance(parentStar.getPosition()) / ASTRONOMICAL_UNIT : 0);
    }

    /**
     * Get detailed planetary information
     */
    public String getPlanetaryInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== ").append(name).append(" ===\n");
        info.append("Type: ").append(planetType).append(" (").append(subtype).append(")\n");
        info.append("Mass: ").append(String.format("%.2f M⊕ (%.2e kg)", mass / EARTH_MASS, mass)).append("\n");
        info.append("Radius: ").append(String.format("%.2f R⊕ (%.2e m)", radius / EARTH_RADIUS, radius)).append("\n");
        info.append("Density: ").append(String.format("%.1f kg/m³", density)).append("\n");
        info.append("Surface Gravity: ").append(String.format("%.2f m/s²", surfaceGravity)).append("\n");
        info.append("Escape Velocity: ").append(String.format("%.2f km/s", escapeVelocity / 1000)).append("\n");
        info.append("Rotation Period: ").append(String.format("%.1f hours", rotationalPeriod)).append("\n");
        info.append("Axial Tilt: ").append(String.format("%.1f°", axialTilt)).append("\n");

        if (parentStar != null) {
            float distance = position.distance(parentStar.getPosition()) / ASTRONOMICAL_UNIT;
            info.append("Distance from Star: ").append(String.format("%.2f AU", distance)).append("\n");
        }

        if (hasAtmosphere() && atmosphere != null) {
            info.append("Has Atmosphere: Yes\n");
            info.append("Surface Temperature: ").append(String.format("%.1f K", getSurfaceTemperature())).append("\n");
            info.append("Surface Pressure: ").append(String.format("%.2f bar", getSurfacePressure() / 100000)).append("\n");
        } else {
            info.append("Has Atmosphere: No\n");
        }

        info.append("Surface Temperature: ").append(String.format("%.1f K", getSurfaceTemperature())).append("\n");
        info.append("Terraforming Index: ").append(String.format("%.2f", getTerraformingIndex())).append("\n");
        info.append("Habitability Score: ").append(String.format("%.2f", getHabitabilityScore())).append("\n");

        info.append("Moons: ").append(moons.size()).append("\n");
        if (ringSystem != null) {
            info.append("Has Rings: Yes\n");
        }

        if (hasResources()) {
            info.append("Has Resources: Yes\n");
            info.append("Available Resources: ").append(getAvailableResources().size()).append(" types\n");
        }

        if (!indigenousLife.isEmpty()) {
            info.append("Indigenous Life: ").append(indigenousLife.size()).append(" forms\n");
        }

        if (!civilizations.isEmpty()) {
            info.append("Civilizations: ").append(civilizations.size()).append("\n");
        }

        info.append("Exploration Level: ").append(String.format("%.1f%%", explorationData.getExplorationLevel() * 100)).append("\n");

        return info.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        if (!super.equals(obj)) return false;

        Planet planet = (Planet) obj;
        return planetType == planet.planetType &&
               Float.compare(mass, planet.mass) == 0 &&
               Float.compare(radius, planet.radius) == 0;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (planetType != null ? planetType.hashCode() : 0);
        result = 31 * result + Float.hashCode(mass);
        result = 31 * result + Float.hashCode(radius);
        return result;
    }

    // ==============================================
    // PLACEHOLDER INNER CLASSES
    // ==============================================

    // These would be fully implemented in separate files in a complete system
    public static class CoreStructure {
        private final Planet planet;
        public CoreStructure(Planet planet) { this.planet = planet; }
        public void generateCore() {}
    }
    public static class MantleStructure {
        private final Planet planet;
        public MantleStructure(Planet planet) { this.planet = planet; }
        public void generateMantle() {}
    }
    public static class CrustStructure {
        private final Planet planet;
        public CrustStructure(Planet planet) { this.planet = planet; }
        public void generateCrust() {}
    }
    public static class MagneticField {
        private final Planet planet;
        private boolean generated = false;
        public MagneticField(Planet planet) { this.planet = planet; }
        public void generateField() { generated = true; }
        public boolean isGenerated() { return generated; }
    }
    public static class PlanetaryAtmosphere {
        private final Planet planet;
        public PlanetaryAtmosphere(Planet planet) { this.planet = planet; }
        public void generateAtmosphere() {}
        public void update(float deltaTime) {}
        public boolean hasWeather() { return true; }
        public boolean hasClimate() { return true; }
        public float getSurfaceTemperature() { return 288f; }
        public float getSurfacePressure() { return 101325f; }
        public Map<ResourceType, Float> extractResources(ResourceExtractionRequest request) { return new HashMap<>(); }
        public Map<ResourceType, Float> getAvailableResources() { return new HashMap<>(); }
    }
    public static class WeatherSystem {
        private final Planet planet;
        public WeatherSystem(Planet planet) { this.planet = planet; }
        public void initialize() {}
        public void update(float deltaTime) {}
        public void updateAtmosphericConditions(PlanetaryAtmosphere atmosphere) {}
        public void updateClimateInfluence(ClimateSystem climate) {}
    }
    public static class ClimateSystem {
        private final Planet planet;
        public ClimateSystem(Planet planet) { this.planet = planet; }
        public void initialize() {}
        public void update(float deltaTime) {}
    }
    public static class AtmosphericEscape {
        private final Planet planet;
        public AtmosphericEscape(Planet planet) { this.planet = planet; }
        public void calculateEscapeRates() {}
        public void update(float deltaTime) {}
    }
    public static class TerrainSystem {
        private final Planet planet;
        public TerrainSystem(Planet planet) { this.planet = planet; }
        public void generateTerrain() {}
        public void update(float deltaTime) {}
    }
    public static class OceanSystem {
        private final Planet planet;
        public OceanSystem(Planet planet) { this.planet = planet; }
        public void initialize() {}
        public void update(float deltaTime) {}
    }
    public static class IceSystem {
        private final Planet planet;
        public IceSystem(Planet planet) { this.planet = planet; }
        public void initialize() {}
        public void update(float deltaTime) {}
    }
    public static class VolcanicSystem {
        private final Planet planet;
        public VolcanicSystem(Planet planet) { this.planet = planet; }
        public void initialize() {}
        public void update(float deltaTime) {}
        public void triggerVolcanicActivity() {}
    }
    public static class TectonicSystem {
        private final Planet planet;
        public TectonicSystem(Planet planet) { this.planet = planet; }
        public void initialize() {}
        public void update(float deltaTime) {}
        public boolean isPlateColliding() { return false; }
    }
    public static class MineralDeposit {
        private final Planet planet;
        private final MineralType resourceType;
        private float remainingAmount;
        public MineralDeposit(Planet planet, MineralType resourceType) {
            this.planet = planet;
            this.resourceType = resourceType;
            this.remainingAmount = 1000f;
        }
        public void generateDeposit() {}
        public boolean canExtract(ResourceType type) { return resourceType == type; }
        public float extract(float amount) {
            float extracted = Math.min(amount, remainingAmount);
            remainingAmount -= extracted;
            return extracted;
        }
        public MineralType getResourceType() { return resourceType; }
        public float getRemainingAmount() { return remainingAmount; }
    }
    public static class AtmosphericResource {
        private final ResourceType type;
        private final float concentration;
        public AtmosphericResource(ResourceType type, float concentration) {
            this.type = type;
            this.concentration = concentration;
        }
    }
    public static class EnergySource {
        private final String name;
        private final EnergySourceType type;
        private final float potential;
        public EnergySource(String name, EnergySourceType type, float potential) {
            this.name = name;
            this.type = type;
            this.potential = potential;
        }
    }
    public static class WaterResource {
        public enum WaterType { SURFACE, SUBSURFACE, ICE }
    }
    public static class HabitabilityAssessment {
        private final Planet planet;
        private float overallScore;
        public HabitabilityAssessment(Planet planet) { this.planet = planet; }
        public void assessHabitability() { overallScore = 0.5f; }
        public boolean canSupportLife() { return overallScore > 0.3f; }
        public float getOverallHabitabilityScore() { return overallScore; }
        public float getLifeProbability() { return overallScore; }
    }
    public static class IndigenousLife {
        private final Planet planet;
        public IndigenousLife(Planet planet) { this.planet = planet; }
        public void generateLife() {}
    }
    public static class AlienCivilization {
        private final Planet planet;
        public AlienCivilization(Planet planet) { this.planet = planet; }
    }
    public static class ColonizationAssessment {
        private final Planet planet;
        private List<Colony> colonies = new ArrayList<>();
        public ColonizationAssessment(Planet planet) { this.planet = planet; }
        public void assessColonizationPotential() {}
        public boolean canEstablishColony(ColonyType type) { return true; }
        public void addColony(Colony colony) { colonies.add(colony); }
        public List<Colony> getExistingColonies() { return colonies; }
        public boolean canAcceptColonists() { return true; }
    }
    public static class Moon extends CelestialBody {
        private final Planet parentPlanet;
        public Moon(Planet parentPlanet) {
            super();
            this.parentPlanet = parentPlanet;
            this.objectType = UUIDUtil.ObjectType.MOON;
            this.bodyType = CelestialBodyType.MOON;
        }
        public void generateOrbit() {}
        public void update(float deltaTime) {}
    }
    public static class RingSystem {
        private final Planet planet;
        public RingSystem(Planet planet) { this.planet = planet; }
        public void generateRings() {}
        public void update(float deltaTime) {}
    }
    public static class CoOrbitalObject {
        public void update(float deltaTime) {}
    }
    public static class Colony {
        private final Planet planet;
        private final ColonyType type;
        private final float population;
        public Colony(Planet planet, ColonyType type, float population) {
            this.planet = planet;
            this.type = type;
            this.population = population;
        }
        public void update(float deltaTime) {}
    }
    public static class ExplorationData {
        private float explorationLevel = 0f;
        public float getExplorationLevel() { return explorationLevel; }
        public void updateWithScanResult(ScanResult result) { explorationLevel = Math.min(1.0f, explorationLevel + 0.1f); }
    }
    public static class ScientificDiscovery {
        private final String name;
        public ScientificDiscovery(String name) { this.name = name; }
    }
    public static class ScanData {
        public void addScanResult(ScanResult result) {}
    }
    public static class ScanResult {
        private final Planet planet;
        private final ScanType type;
        public ScanResult(Planet planet, ScanType type) { this.planet = planet; this.type = type; }
    }

    // Enum placeholders
    public enum MineralType { IRON, COPPER, GOLD, RARE_EARTH }
    public enum ResourceType { IRON, COPPER, GOLD, RARE_EARTH, OXYGEN, NITROGEN }
    public enum ResourceExtractionRequest {
        private ResourceType type;
        private float amount;
        public ResourceExtractionRequest(ResourceType type, float amount) { this.type = type; this.amount = amount; }
        public ResourceType getResourceType() { return type; }
        public float getAmount() { return amount; }
    }
    public enum EnergySourceType { SOLAR, GEOTHERMAL, WIND, TIDAL }
    public enum ScanType { BASIC, DETAILED, COMPREHENSIVE }
    public enum ColonyType { RESEARCH, MINING, SETTLEMENT, MILITARY }

    // These methods would be implemented in the actual system
    private void updateGeologicalSystems(float deltaTime) {}
    private void updateResourceSystems(float deltaTime) {}
    private void updateLifeSystems(float deltaTime) {}
    private void calculateMagneticFieldPotential() {}
    private void calculateAtmosphericRetention() {}
    private void generateInternalStructure() {}
    private void generateSurfaceFeatures() {}
    private void generateGeologicalFeatures() {}
    private void initializeGeologicalActivity() {}
    private void generateMineralDeposits() {}
    private void generateRareMineralDeposits() {}
    private void generateAtmosphericResources() {}
    private void generateWaterResources() {}
    private void generateCivilization() {}
    private void handleColonizationEvents() {}
    private void performBasicScan(ScanResult result) {}
    private void performDetailedScan(ScanResult result, float resolution) {}
    private void performComprehensiveScan(ScanResult result, float resolution) {}
    private List<MineralType> getCommonMineralsForType() { return Arrays.asList(MineralType.IRON, MineralType.COPPER); }
    private int calculateDepositCount(MineralType type) { return RandomUtil.nextInt(1, 5); }

    // Constants
    public static final float EARTH_MASS = 5.972e24f;
    public static final float EARTH_RADIUS = 6.371e6f;
    public static final float ASTRONOMICAL_UNIT = 1.496e11f;
}

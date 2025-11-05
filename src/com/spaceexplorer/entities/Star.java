package com.spaceexplorer.entities;

import com.spaceexplorer.physics.*;
import com.spaceexplorer.render.*;
import com.spaceexplorer.util.*;

/**
 * Represents a stellar object (star) in the space game.
 * Provides light, heat, gravitational influence, and serves as the primary
 * energy source for planetary systems. Handles stellar evolution, nuclear
 * fusion, solar wind, and various stellar phenomena.
 *
 * @author Space Explorer Development Team
 */
public class Star extends CelestialBody {

    // ==============================================
    // STELLAR PROPERTIES
    // ==============================================

    /** Stellar classification (O, B, A, F, G, K, M types) */
    protected StellarClassification classification;

    /** Stellar surface temperature in Kelvin */
    protected float surfaceTemperature;

    /** Stellar luminosity relative to the Sun (L☉) */
    protected float luminosity;

    /** Stellar age in years */
    protected float stellarAge;

    /** Remaining main sequence lifetime in years */
    protected float remainingLifetime;

    /** Stellar radius relative to the Sun (R☉) */
    protected float radiusSolar;

    /** Stellar mass relative to the Sun (M☉) */
    protected float massSolar;

    /** Core temperature in Kelvin */
    protected float coreTemperature;

    /** Stellar wind strength */
    protected float solarWindStrength;

    /** Magnetic field strength in Tesla */
    protected float magneticFieldStrength;

    // ==============================================
    // STELLAR PROCESSES
    // ==============================================

    /** Nuclear fusion reaction rate */
    protected float fusionRate;

    /** Energy output per second (Watts) */
    protected double energyOutput;

    /** Stellar flare activity level */
    protected float flareActivity;

    /** Rotation period at equator in days */
    protected float rotationalPeriodDays;

    /** Stellar metallicity (metal content) */
    protected float metallicity;

    // ==============================================
    // STELLAR PHENOMENA
    // ==============================================

    /** Active solar flares */
    protected SolarFlare[] activeFlares;

    /** Stellar coronas and prominences */
    protected Corona corona;

    /** Stellar wind particles */
    protected ParticleSystem solarWind;

    /** Light emission characteristics */
    protected LightEmission lightEmission;

    // ==============================================
    // STELLAR EVOLUTION
    // ==============================================

    /** Current evolutionary stage */
    protected StellarEvolutionStage evolutionStage;

    /** Hydrogen fuel fraction remaining */
    protected float hydrogenFraction;

    /** Helium fuel fraction */
    protected float heliumFraction;

    /** Heavy metal fraction */
    protected float metalFraction;

    /** Red giant expansion factor */
    protected float redGiantExpansionFactor;

    // ==============================================
    // CONSTRUCTORS
    // ==============================================

    /**
     * Default constructor for Star
     */
    public Star() {
        super();
        this.objectType = UUIDUtil.ObjectType.STAR;
        this.bodyType = CelestialBodyType.STAR;
        this.classification = StellarClassification.G;
        this.surfaceTemperature = 5778.0f; // Sun-like temperature
        this.luminosity = 1.0f; // Solar luminosity
        this.stellarAge = 4.6e9f; // 4.6 billion years (Sun's age)
        this.remainingLifetime = 5.0e9f; // Remaining main sequence lifetime
        this.radiusSolar = 1.0f; // Solar radii
        this.massSolar = 1.0f; // Solar masses
        this.coreTemperature = 15e6f; // 15 million K
        this.solarWindStrength = 1.0f;
        this.magneticFieldStrength = 0.1f; // Tesla
        this.fusionRate = 1.0f;
        this.energyOutput = 3.828e26; // Solar constant in Watts
        this.flareActivity = 0.1f;
        this.rotationalPeriodDays = 25.0f;
        this.metallicity = 0.02f; // Solar metallicity
        this.evolutionStage = StellarEvolutionStage.MAIN_SEQUENCE;
        this.hydrogenFraction = 0.70f;
        this.heliumFraction = 0.28f;
        this.metalFraction = 0.02f;
        this.redGiantExpansionFactor = 1.0f;

        initializeStar();
    }

    /**
     * Constructor with name and position
     */
    public Star(String name, Vector3f position) {
        this();
        this.name = name;
        this.position = position;
        calculateStellarProperties();
    }

    /**
     * Constructor with complete stellar properties
     */
    public Star(String name, Vector3f position, StellarClassification classification,
                float massSolar, float radiusSolar, float temperature) {
        this(name, position);
        this.classification = classification;
        this.massSolar = massSolar;
        this.radiusSolar = radiusSolar;
        this.surfaceTemperature = temperature;

        calculateStellarProperties();
        setPhysicalProperties();
    }

    /**
     * Initialize star-specific components
     */
    private void initializeStar() {
        // Initialize light emission
        this.lightEmission = new LightEmission(this);

        // Initialize solar wind
        this.solarWind = new ParticleSystem("SolarWind");
        solarWind.setEmissionRate(solarWindStrength * 1e10f);
        solarWind.setParticleLifetime(3600.0f); // 1 hour

        // Initialize corona
        this.corona = new Corona(this);

        // Initialize flare system
        this.activeFlares = new SolarFlare[5];

        // Initialize stellar physics
        updateEnergyOutput();
        updateEvolutionStage();
    }

    /**
     * Calculate stellar properties based on mass and classification
     */
    private void calculateStellarProperties() {
        // Mass-luminosity relationship: L ∝ M^3.5 (approximate)
        luminosity = (float) Math.pow(massSolar, 3.5);

        // Mass-radius relationship varies by mass
        if (massSolar <= 0.43) {
            // Low mass stars
            radiusSolar = (float) Math.pow(massSolar, 0.8);
        } else if (massSolar <= 2.0) {
            // Sun-like stars
            radiusSolar = (float) Math.pow(massSolar, 0.8);
        } else {
            // High mass stars
            radiusSolar = (float) Math.pow(massSolar, 0.6);
        }

        // Temperature-luminosity relationship
        surfaceTemperature = 5778.0f * (float) Math.pow(luminosity / (radiusSolar * radiusSolar), 0.25f);

        // Lifetime scales with mass^-2.5
        float mainSequenceLifetime = 1.0e10f * (float) Math.pow(massSolar, -2.5);
        remainingLifetime = mainSequenceLifetime - stellarAge;

        // Solar wind scales with luminosity
        solarWindStrength = luminosity * 0.5f;

        // Magnetic field scales inversely with rotation period
        magneticFieldStrength = 0.1f * (25.0f / rotationalPeriodDays);

        // Core temperature scales with mass
        coreTemperature = 15e6f * (float) Math.pow(massSolar, 0.25f);

        // Fusion rate scales with luminosity
        fusionRate = luminosity;

        updatePhysicalProperties();
    }

    /**
     * Set physical properties based on solar units
     */
    private void setPhysicalProperties() {
        // Convert solar units to SI units
        this.mass = massSolar * 1.989e30f; // kg
        this.radius = radiusSolar * 6.96e8f; // m
        this.temperature = surfaceTemperature;
        this.color = getStellarColor();
        this.emissivity = 1.0f; // Stars are perfect radiators

        // Calculate derived properties
        this.density = calculateDensity();
        this.surfaceGravity = calculateSurfaceGravity();
        this.escapeVelocity = calculateEscapeVelocity();
        this.gravitationalParameter = GRAVITATIONAL_CONSTANT * mass;

        // Update physics
        if (rigidBody != null) {
            rigidBody.setMass(mass);
            rigidBody.setPosition(position);
        }

        updateEnergyOutput();
    }

    /**
     * Update physical properties based on current state
     */
    private void updatePhysicalProperties() {
        // Update density
        density = calculateDensity();

        // Update surface gravity
        surfaceGravity = GRAVITATIONAL_CONSTANT * mass / (radius * radius);

        // Update escape velocity
        escapeVelocity = (float) Math.sqrt(2 * GRAVITATIONAL_CONSTANT * mass / radius);

        // Update gravitational parameter
        gravitationalParameter = GRAVITATIONAL_CONSTANT * mass;
    }

    // ==============================================
    // ABSTRACT METHOD IMPLEMENTATIONS
    // ==============================================

    @Override
    public void update(float deltaTime) {
        // Update stellar evolution
        updateStellarEvolution(deltaTime);

        // Update nuclear fusion
        updateFusion(deltaTime);

        // Update solar flares
        updateSolarFlares(deltaTime);

        // Update stellar wind
        updateSolarWind(deltaTime);

        // Update corona
        if (corona != null) {
            corona.update(deltaTime);
        }

        // Update rotation
        updateStellarRotation(deltaTime);

        // Update magnetic field
        updateMagneticField(deltaTime);

        // Update light emission
        if (lightEmission != null) {
            lightEmission.update(deltaTime);
        }
    }

    @Override
    public Renderable getRenderable() {
        // Create star-specific renderable
        return new StarRenderable(this);
    }

    @Override
    public Collider getCollider() {
        return new SphereCollider(radius);
    }

    @Override
    public float calculateMass() {
        return massSolar * 1.989e30f; // Convert to kg
    }

    @Override
    public SurfaceFeatures getSurfaceFeatures() {
        return new StellarSurfaceFeatures(this);
    }

    @Override
    public boolean canSupportLife() {
        // Stars themselves cannot support life, but their systems might
        return false;
    }

    @Override
    public float getHabitabilityScore() {
        // Stars have no habitability
        return 0.0f;
    }

    // ==============================================
    // STELLAR EVOLUTION
    // ==============================================

    /**
     * Update stellar evolution over time
     */
    private void updateStellarEvolution(float deltaTime) {
        float deltaYears = deltaTime * 3.168876e-8f; // Convert seconds to years

        stellarAge += deltaYears;

        // Update fuel fractions
        float fuelBurnRate = (float) (massSolar * massSolar / (stellarAge + remainingLifetime));
        hydrogenFraction = Math.max(0, 1.0f - (stellarAge / (stellarAge + remainingLifetime)));
        heliumFraction = 0.28f + (1.0f - hydrogenFraction) * 0.7f;
        metalFraction = 0.02f + (1.0f - hydrogenFraction) * 0.3f;

        // Check evolution stage transitions
        updateEvolutionStage();

        // Handle red giant expansion
        if (evolutionStage == StellarEvolutionStage.RED_GIANT ||
            evolutionStage == StellarEvolutionStage.HORIZONTAL_BRANCH) {
            redGiantExpansionFactor = 1.0f + (stellarAge / (stellarAge + remainingLifetime)) * 50.0f;
            radius = radiusSolar * redGiantExpansionFactor * 6.96e8f;
        }

        // Update physical properties
        updatePhysicalProperties();
    }

    /**
     * Update the stellar evolution stage
     */
    private void updateEvolutionStage() {
        float lifeFraction = stellarAge / (stellarAge + remainingLifetime);

        if (lifeFraction < 0.1) {
            evolutionStage = StellarEvolutionStage.PROTO_STAR;
        } else if (lifeFraction < 0.9) {
            evolutionStage = StellarEvolutionStage.MAIN_SEQUENCE;
        } else if (lifeFraction < 0.95) {
            evolutionStage = StellarEvolutionStage.SUBGIANT;
        } else if (lifeFraction < 0.99) {
            evolutionStage = StellarEvolutionStage.RED_GIANT;
        } else if (lifeFraction < 0.999) {
            evolutionStage = StellarEvolutionStage.HORIZONTAL_BRANCH;
        } else {
            evolutionStage = StellarEvolutionStage.WHITE_DWARF;
        }
    }

    // ==============================================
    // NUCLEAR FUSION
    // ==============================================

    /**
     * Update nuclear fusion processes
     */
    private void updateFusion(float deltaTime) {
        // Fusion occurs in the core
        float coreVolume = (4.0f / 3.0f) * Math.PI * (radius * 0.25f) * (radius * 0.25f) * (radius * 0.25f);
        float coreDensity = mass / coreVolume;

        // Simplified fusion rate calculation
        float fusionEfficiency = 0.007f; // 0.7% mass-to-energy conversion efficiency
        fusionRate = coreDensity * coreTemperature * 1e-30f; // Simplified physics
        energyOutput = fusionRate * fusionEfficiency * SPEED_OF_LIGHT * SPEED_OF_LIGHT;

        // Update stellar temperature based on energy output
        float stefanBoltzmannConstant = 5.670374419e-8f;
        float surfaceArea = 4.0f * Math.PI * radius * radius;
        float radiatedPower = stefanBoltzmannConstant * surfaceArea * (float) Math.pow(surfaceTemperature, 4);

        // Adjust temperature based on energy balance
        if (energyOutput > radiatedPower) {
            surfaceTemperature *= 1.00001f; // Slight heating
        } else if (energyOutput < radiatedPower * 0.99) {
            surfaceTemperature *= 0.99999f; // Slight cooling
        }

        // Update color based on temperature
        color = getStellarColor();
    }

    /**
     * Update energy output calculations
     */
    private void updateEnergyOutput() {
        // Convert luminosity to energy output in Watts
        energyOutput = luminosity * 3.828e26; // Solar constant
        fusionRate = energyOutput / (SPEED_OF_LIGHT * SPEED_OF_LIGHT * 0.007f);
    }

    // ==============================================
    // SOLAR FLARES
    // ==============================================

    /**
     * Update solar flare activity
     */
    private void updateSolarFlares(float deltaTime) {
        // Random flare generation based on activity level
        if (Math.random() < flareActivity * deltaTime * 0.01f) {
            triggerSolarFlare();
        }

        // Update existing flares
        for (int i = 0; i < activeFlares.length; i++) {
            if (activeFlares[i] != null) {
                activeFlares[i].update(deltaTime);
                if (activeFlares[i].isFinished()) {
                    activeFlares[i] = null;
                }
            }
        }
    }

    /**
     * Trigger a new solar flare
     */
    private void triggerSolarFlare() {
        // Find empty slot for new flare
        for (int i = 0; i < activeFlares.length; i++) {
            if (activeFlares[i] == null) {
                float intensity = (float) Math.random() * flareActivity * 10.0f;
                float duration = 100.0f + (float) Math.random() * 3600.0f; // 100s to 1h
                activeFlares[i] = new SolarFlare(this, intensity, duration);
                break;
            }
        }
    }

    // ==============================================
    // STELLAR WIND
    // ==============================================

    /**
     * Update stellar wind emission
     */
    private void updateSolarWind(float deltaTime) {
        if (solarWind != null) {
            // Update emission rate based on stellar activity
            float baseEmissionRate = solarWindStrength * 1e10f;
            float activityModifier = 1.0f + flareActivity * 5.0f;

            solarWind.setEmissionRate(baseEmissionRate * activityModifier);
            solarWind.setParticleVelocity(getStellarWindVelocity());
            solarWind.setParticleColor(getStellarWindColor());
            solarWind.update(deltaTime);
        }
    }

    /**
     * Get stellar wind velocity
     */
    private float getStellarWindVelocity() {
        // Stellar wind velocity scales with temperature and mass
        return (float) (Math.sqrt(GRAVITATIONAL_CONSTANT * mass / radius) * 0.1);
    }

    /**
     * Get stellar wind color
     */
    private Color getStellarWindColor() {
        return new Color(color.r, color.g, color.b, 0.3f);
    }

    // ==============================================
    // STELLAR ROTATION
    // ==============================================

    /**
     * Update stellar rotation
     */
    private void updateStellarRotation(float deltaTime) {
        if (rotationalPeriodDays > 0) {
            float angularVelocity = (float) (2 * Math.PI / (rotationalPeriodDays * 86400.0)); // rad/s
            Quaternion rotationDelta = new Quaternion(rotationAxis, angularVelocity * deltaTime);
            rotation = rotationDelta.multiply(rotation).normalizeLocal();

            // Magnetic field generation through dynamo effect
            if (stellarAge > 1.0e6f) { // After 1 million years
                magneticFieldStrength = 0.1f * (rotationalPeriodDays / 25.0f) * (massSolar / 1.0f);
            }
        }
    }

    /**
     * Update magnetic field effects
     */
    private void updateMagneticField(float deltaTime) {
        // Magnetic field affects solar wind and flare activity
        flareActivity = magneticFieldStrength * 0.5f + (float) Math.random() * 0.1f;

        // Modulate solar wind based on magnetic field
        if (solarWind != null) {
            float magneticModulation = 1.0f - (magneticFieldStrength * 0.1f);
            solarWind.setEmissionRate(solarWindStrength * magneticModulation);
        }
    }

    // ==============================================
    // STELLAR PROPERTIES CALCULATIONS
    // ==============================================

    /**
     * Get stellar color based on surface temperature
     */
    private Color getStellarColor() {
        float temperature = surfaceTemperature;

        // Approximate blackbody color calculation
        if (temperature > 30000) {
            return Color.HOT_STAR_BLUE; // O and B type stars
        } else if (temperature > 10000) {
            return new Color(0.7f, 0.8f, 1.0f); // A type stars
        } else if (temperature > 7500) {
            return Color.STAR_WHITE; // F type stars
        } else if (temperature > 6000) {
            return Color.SUN_YELLOW; // G type stars (like our Sun)
        } else if (temperature > 5000) {
            return Color.ORANGE_STAR; // K type stars
        } else {
            return Color.RED_STAR; // M type stars
        }
    }

    /**
     * Calculate luminosity in solar units
     */
    public float calculateLuminosity() {
        // L = 4πR²σT⁴
        float stefanBoltzmannConstant = 5.670374419e-8f;
        float surfaceArea = 4.0f * (float) Math.PI * radius * radius;
        double luminosityWatts = stefanBoltzmannConstant * surfaceArea * Math.pow(surfaceTemperature, 4);
        return (float) (luminosityWatts / 3.828e26); // Convert to solar units
    }

    /**
     * Calculate habitable zone boundaries
     */
    public float[] getHabitableZone() {
        // Habitable zone: 0.95 * sqrt(L) to 1.37 * sqrt(L) AU
        float sqrtLuminosity = (float) Math.sqrt(luminosity);
        float innerEdge = 0.95f * sqrtLuminosity;
        float outerEdge = 1.37f * sqrtLuminosity;
        return new float[]{innerEdge, outerEdge};
    }

    /**
     * Calculate stellar lifetime
     */
    public float calculateLifetime() {
        // Main sequence lifetime scales with mass^-2.5
        return 1.0e10f * (float) Math.pow(massSolar, -2.5f);
    }

    // ==============================================
    // INTERACTION WITH OTHER BODIES
    // ==============================================

    /**
     * Get illumination info for a given position
     */
    public LightInfo getIlluminationInfo(Vector3f targetPosition) {
        Vector3f direction = position.subtract(targetPosition).normalize();
        float distance = position.distance(targetPosition);

        // Inverse square law for light intensity
        float intensity = luminosity * 3.828e26f / (4.0f * Math.PI * distance * distance);

        // Account for stellar flares
        intensity *= (1.0f + flareActivity * 0.1f);

        LightInfo info = new LightInfo();
        info.intensity = intensity;
        info.color = color;
        info.direction = direction;
        info.isPointLight = true;
        info.attenuation = 1.0f / (distance * distance);

        return info;
    }

    /**
     * Apply stellar wind pressure to nearby objects
     */
    public float getStellarWindPressure(float distance) {
        // Solar wind pressure decreases with distance squared
        float basePressure = solarWindStrength * 1e-6f; // Simplified
        return basePressure / (distance * distance);
    }

    /**
     * Check if a position is within the star's influence
     */
    public boolean isWithinInfluence(Vector3f position) {
        float distance = position.distance(this.position);
        return distance < (hillSphere * 0.1f); // Within 10% of Hill sphere
    }

    // ==============================================
    // GETTERS AND SETTERS
    // ==============================================

    // Stellar properties
    public StellarClassification getClassification() { return classification; }
    public void setClassification(StellarClassification classification) {
        this.classification = classification;
        calculateStellarProperties();
        setPhysicalProperties();
    }

    public float getSurfaceTemperature() { return surfaceTemperature; }
    public void setSurfaceTemperature(float temperature) {
        this.surfaceTemperature = temperature;
        color = getStellarColor();
        updatePhysicalProperties();
    }

    public float getLuminosity() { return luminosity; }
    public void setLuminosity(float luminosity) {
        this.luminosity = luminosity;
        calculateStellarProperties();
        updatePhysicalProperties();
    }

    public float getStellarAge() { return stellarAge; }
    public void setStellarAge(float age) {
        this.stellarAge = age;
        updateEvolutionStage();
        updatePhysicalProperties();
    }

    public float getRemainingLifetime() { return remainingLifetime; }
    public float getMassSolar() { return massSolar; }
    public void setMassSolar(float massSolar) {
        this.massSolar = massSolar;
        calculateStellarProperties();
        setPhysicalProperties();
    }

    public float getRadiusSolar() { return radiusSolar; }
    public void setRadiusSolar(float radiusSolar) {
        this.radiusSolar = radiusSolar;
        this.radius = radiusSolar * 6.96e8f; // Convert to meters
        updatePhysicalProperties();
    }

    public float getCoreTemperature() { return coreTemperature; }
    public void setCoreTemperature(float temperature) {
        this.coreTemperature = temperature;
        updateFusion(0); // Trigger fusion recalculation
    }

    public float getSolarWindStrength() { return solarWindStrength; }
    public void setSolarWindStrength(float strength) {
        this.solarWindStrength = strength;
        updateSolarWind(0);
    }

    public float getMagneticFieldStrength() { return magneticFieldStrength; }
    public void setMagneticFieldStrength(float strength) {
        this.magneticFieldStrength = strength;
        updateMagneticField(0);
    }

    // Nuclear processes
    public float getFusionRate() { return fusionRate; }
    public double getEnergyOutput() { return energyOutput; }
    public float getFlareActivity() { return flareActivity; }
    public void setFlareActivity(float activity) {
        this.flareActivity = Math.max(0, Math.min(1, activity));
    }

    public float getRotationalPeriodDays() { return rotationalPeriodDays; }
    public void setRotationalPeriodDays(float period) {
        this.rotationalPeriodDays = period;
        updateMagneticField(0);
    }

    public float getMetallicity() { return metallicity; }
    public void setMetallicity(float metallicity) {
        this.metallicity = Math.max(0, Math.min(1, metallicity));
    }

    // Evolution
    public StellarEvolutionStage getEvolutionStage() { return evolutionStage; }
    public float getHydrogenFraction() { return hydrogenFraction; }
    public float getHeliumFraction() { return heliumFraction; }
    public float getMetalFraction() { return metalFraction; }
    public float getRedGiantExpansionFactor() { return redGiantExpansionFactor; }

    // Components
    public LightEmission getLightEmission() { return lightEmission; }
    public ParticleSystem getSolarWind() { return solarWind; }
    public Corona getCorona() { return corona; }
    public SolarFlare[] getActiveFlares() { return activeFlares; }

    // ==============================================
    // NESTED CLASSES AND ENUMS
    // ==============================================

    /**
     * Stellar classification types
     */
    public enum StellarClassification {
        O("Blue", 30000, 150, 15, 0.00003),
        B("Blue-White", 15000, 6, 4, 0.13),
        A("White", 8500, 2, 2, 0.6),
        F("Yellow-White", 6500, 1.3, 1.1, 3),
        G("Yellow", 5500, 1.0, 1.0, 7.6),
        K("Orange", 4500, 0.8, 0.9, 12.1),
        M("Red", 3200, 0.4, 0.7, 76.45);

        public final String colorName;
        public final float temperature;
        public final float mass;
        public final float radius;
        public final float abundance;

        StellarClassification(String colorName, float temperature, float mass, float radius, float abundance) {
            this.colorName = colorName;
            this.temperature = temperature;
            this.mass = mass;
            this.radius = radius;
            this.abundance = abundance;
        }
    }

    /**
     * Stellar evolution stages
     */
    public enum StellarEvolutionStage {
        PROTO_STAR,
        MAIN_SEQUENCE,
        SUBGIANT,
        RED_GIANT,
        HORIZONTAL_BRANCH,
        ASYMPTOTIC_GIANT_BRANCH,
        WHITE_DWARF,
        NEUTRON_STAR,
        BLACK_HOLE
    }

    // ==============================================
    // UTILITY METHODS
    // ==============================================

    @Override
    public String toString() {
        return String.format("Star[%s - %s, Mass: %.2f M☉, Radius: %.2f R☉, Temperature: %.0f K, Luminosity: %.2f L☉]",
                           name, classification, massSolar, radiusSolar, surfaceTemperature, luminosity);
    }

    /**
     * Get detailed stellar information
     */
    public String getStellarInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== ").append(name).append(" ===\n");
        info.append("Classification: ").append(classification).append(" (").append(classification.colorName).append(")\n");
        info.append("Mass: ").append(String.format("%.2f M☉ (%.2e kg)", massSolar, mass)).append("\n");
        info.append("Radius: ").append(String.format("%.2f R☉ (%.2e m)", radiusSolar, radius)).append("\n");
        info.append("Surface Temperature: ").append(String.format("%.0f K", surfaceTemperature)).append("\n");
        info.append("Core Temperature: ").append(String.format("%.0f K", coreTemperature)).append("\n");
        info.append("Luminosity: ").append(String.format("%.2f L☉", luminosity)).append("\n");
        info.append("Energy Output: ").append(String.format("%.2e W", energyOutput)).append("\n");
        info.append("Age: ").append(String.format("%.2e years", stellarAge)).append("\n");
        info.append("Remaining Lifetime: ").append(String.format("%.2e years", remainingLifetime)).append("\n");
        info.append("Evolution Stage: ").append(evolutionStage).append("\n");
        info.append("Rotational Period: ").append(String.format("%.1f days", rotationalPeriodDays)).append("\n");
        info.append("Magnetic Field: ").append(String.format("%.3f Tesla", magneticFieldStrength)).append("\n");
        info.append("Solar Wind: ").append(String.format("%.2f", solarWindStrength)).append("\n");
        info.append("Flare Activity: ").append(String.format("%.3f", flareActivity)).append("\n");
        info.append("Metallicity: ").append(String.format("%.3f", metallicity)).append("\n");

        // Habitable zone
        float[] habitableZone = getHabitableZone();
        info.append("Habitable Zone: ").append(String.format("%.2f - %.2f AU", habitableZone[0], habitableZone[1])).append("\n");

        // Fuel composition
        info.append("Fuel Composition:\n");
        info.append("  Hydrogen: ").append(String.format("%.1f%%", hydrogenFraction * 100)).append("\n");
        info.append("  Helium: ").append(String.format("%.1f%%", heliumFraction * 100)).append("\n");
        info.append("  Metals: ").append(String.format("%.1f%%", metalFraction * 100)).append("\n");

        // Active flares
        int activeFlareCount = 0;
        for (SolarFlare flare : activeFlares) {
            if (flare != null) activeFlareCount++;
        }
        info.append("Active Solar Flares: ").append(activeFlareCount).append("\n");

        return info.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        if (!super.equals(obj)) return false;

        Star star = (Star) obj;
        return classification == star.classification &&
               Float.compare(stellarAge, star.stellarAge) == 0 &&
               Float.compare(massSolar, star.massSolar) == 0 &&
               Float.compare(radiusSolar, star.radiusSolar) == 0;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (classification != null ? classification.hashCode() : 0);
        result = 31 * result + Float.hashCode(stellarAge);
        result = 31 * result + Float.hashCode(massSolar);
        result = 31 * result + Float.hashCode(radiusSolar);
        return result;
    }

    // ==============================================
    // INNER CLASSES
    // ==============================================

    /**
     * Solar flare representation
     */
    public static class SolarFlare {
        private final Star source;
        private final float intensity;
        private final float duration;
        private float timeRemaining;
        private final Vector3f position;

        public SolarFlare(Star source, float intensity, float duration) {
            this.source = source;
            this.intensity = intensity;
            this.duration = duration;
            this.timeRemaining = duration;
            this.position = source.position.clone();
        }

        public void update(float deltaTime) {
            timeRemaining -= deltaTime;
        }

        public boolean isFinished() {
            return timeRemaining <= 0;
        }

        public float getIntensity() {
            return intensity * (timeRemaining / duration);
        }

        public Vector3f getPosition() {
            return position;
        }
    }

    /**
     * Stellar corona representation
     */
    public static class Corona {
        private final Star star;
        private final float baseTemperature;
        private final float baseDensity;

        public Corona(Star star) {
            this.star = star;
            this.baseTemperature = star.surfaceTemperature * 100; // Corona is much hotter
            this.baseDensity = 1e15; // particles per m³
        }

        public void update(float deltaTime) {
            // Corona evolution would go here
        }

        public float getTemperature() {
            return baseTemperature;
        }

        public float getDensity() {
            return baseDensity;
        }
    }
}

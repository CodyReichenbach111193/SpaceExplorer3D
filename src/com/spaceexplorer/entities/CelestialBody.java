package com.spaceexplorer.entities;

import com.spaceexplorer.physics.*;
import com.spaceexplorer.render.*;
import com.spaceexplorer.util.*;
import com.spaceexplorer.resources.*;

import java.util.*;
import java.io.Serializable;

/**
 * Abstract base class for all celestial bodies in the space game.
 * Provides fundamental properties and behaviors for stars, planets, moons, asteroids,
 * and other space objects. Handles physics simulation, orbital mechanics, rendering,
 * and interactions between celestial objects.
 *
 * @author Space Explorer Development Team
 */
public abstract class CelestialBody implements Serializable, Cloneable {

    // ==============================================
    // CORE PROPERTIES
    // ==============================================

    /** Unique identifier for this celestial body */
    protected UUIDUtil.ObjectType objectType;

    /** Unique identifier for this celestial body */
    protected final String uuid;

    /** Human-readable name of the celestial body */
    protected String name;

    /** Type of celestial body (star, planet, moon, asteroid, etc.) */
    protected CelestialBodyType bodyType;

    /** Physical properties */
    protected float mass;              // Mass in kilograms
    protected float radius;            // Radius in meters
    protected float density;           // Density in kg/m³
    protected float surfaceGravity;    // Surface gravity in m/s²
    protected float escapeVelocity;    // Escape velocity in m/s
    protected float rotationalPeriod;  // Rotation period in hours
    protected Vector3f rotationAxis;   // Axis of rotation

    /** Position and movement */
    protected Vector3f position;       // Position in space (meters)
    protected Vector3f velocity;       // Velocity (meters/second)
    protected Vector3f acceleration;   // Acceleration (meters/second²)
    protected Quaternion rotation;     // Current rotation
    protected Quaternion angularVelocity; // Angular velocity

    /** Orbital properties */
    protected CelestialBody parent;    // Parent body for orbital mechanics
    protected OrbitalElements orbit;   // Orbital elements
    protected boolean isPrimary;       // Whether this is a primary (non-orbiting) body

    /** Physical composition */
    protected Composition composition; // Material composition
    protected float temperature;       // Average temperature (Kelvin)
    protected float magneticField;     // Magnetic field strength (Tesla)
    protected Atmosphere atmosphere;   // Atmospheric properties (if any)

    /** Visual properties */
    protected Color color;             // Base color for rendering
    protected float albedo;            // Reflectivity (0-1)
    protected float emissivity;        // Self-illumination (0-1)

    /** Simulation flags */
    protected boolean active;          // Whether this body is active in simulation
    protected boolean visible;         // Whether this body is visible
    protected boolean collidable;      // Whether this body participates in collisions
    protected boolean affectedByGravity; // Whether affected by gravitational forces

    /** Performance and rendering */
    protected float renderDistance;    // Distance at which this body is rendered
    protected int priority;            // Rendering/calculation priority
    protected boolean staticObject;    // Whether this object doesn't move

    // ==============================================
    // PHYSICS AND INTERACTIONS
    // ==============================================

    /** Physics components */
    protected RigidBody rigidBody;     // Physics rigid body
    protected Collider collider;       // Collision shape
    protected ForceGenerator forceGenerator; // Force generator for gravitational effects

    /** Gravitational properties */
    protected float gravitationalParameter; // GM (gravitational parameter)
    protected float hillSphere;        // Hill sphere radius
    protected float sphereOfInfluence; // Sphere of influence

    /** Resources and materials */
    protected ResourceNode[] resourceNodes; // Resource extraction points
    protected boolean hasResources;    // Whether this body has extractable resources

    // ==============================================
    // RENDERING AND EFFECTS
    // ==============================================

    /** Visual effects */
    protected ParticleSystem[] particleSystems; // Atmospheric effects, etc.
    protected LightSource lightSource; // If this body emits light
    protected Material material;       // Surface material properties

    /** Animation and dynamics */
    protected float animationTime;     // Time for animations
    protected boolean rotating;        // Whether currently rotating
    protected boolean orbiting;        // Whether currently orbiting

    // ==============================================
    // GAME SYSTEMS INTEGRATION
    // ==============================================

    /** Game world integration */
    protected Universe universe;       // Reference to the parent universe
    protected long lastUpdateTime;     // Last time this body was updated
    protected float lastDeltaTime;     // Last delta time used for updates

    /** Performance tracking */
    protected int updateCount;         // Number of updates performed
    protected float averageDeltaTime;  // Average delta time
    protected boolean needsUpdate;     // Whether this body needs updates

    // ==============================================
    // CONSTRUCTORS
    // ==============================================

    /**
     * Default constructor for CelestialBody
     */
    public CelestialBody() {
        this.uuid = UUIDUtil.randomV4().toString();
        this.name = "Unknown Celestial Body";
        this.bodyType = CelestialBodyType.ASTEROID;
        this.position = new Vector3f(0, 0, 0);
        this.velocity = new Vector3f(0, 0, 0);
        this.acceleration = new Vector3f(0, 0, 0);
        this.rotation = Quaternion.identity();
        this.angularVelocity = Quaternion.identity();
        this.rotationAxis = Vector3f.UNIT_Y;
        this.color = Color.GRAY;
        this.active = true;
        this.visible = true;
        this.collidable = true;
        this.affectedByGravity = true;
        this.renderDistance = 1000000.0f; // 1000 km
        this.priority = 0;
        this.staticObject = false;
        this.rotating = true;
        this.orbiting = false;
        this.lastUpdateTime = System.currentTimeMillis();
        this.updateCount = 0;
        this.needsUpdate = true;

        initializePhysics();
    }

    /**
     * Constructor with name and position
     */
    public CelestialBody(String name, CelestialBodyType type, Vector3f position) {
        this();
        this.name = name;
        this.bodyType = type;
        this.position = position;
        this.objectType = getObjectTypeFromBodyType(type);
    }

    /**
     * Full constructor with complete properties
     */
    public CelestialBody(String name, CelestialBodyType type, Vector3f position,
                        float mass, float radius, Color color) {
        this(name, type, position);
        this.mass = mass;
        this.radius = radius;
        this.color = color;
        this.density = calculateDensity();
        this.surfaceGravity = calculateSurfaceGravity();
        this.escapeVelocity = calculateEscapeVelocity();
        this.gravitationalParameter = GRAVITATIONAL_CONSTANT * mass;
    }

    // ==============================================
    // ABSTRACT METHODS - MUST BE IMPLEMENTED BY SUBCLASSES
    // ==============================================

    /**
     * Update the celestial body (physics, rotation, orbit, etc.)
     * @param deltaTime Time elapsed since last update in seconds
     */
    public abstract void update(float deltaTime);

    /**
     * Get the render mesh or model for this celestial body
     */
    public abstract Renderable getRenderable();

    /**
     * Get the collision shape for this celestial body
     */
    public abstract Collider getCollider();

    /**
     * Calculate the mass based on type and properties
     */
    public abstract float calculateMass();

    /**
     * Get the surface features or terrain for this body
     */
    public abstract SurfaceFeatures getSurfaceFeatures();

    /**
     * Check if this body can support life
     */
    public abstract boolean canSupportLife();

    /**
     * Get the habitability score (0.0 - 1.0) for this body
     */
    public abstract float getHabitabilityScore();

    // ==============================================
    // PHYSICS SIMULATION
    // ==============================================

    /**
     * Initialize physics components
     */
    protected void initializePhysics() {
        this.rigidBody = new RigidBody();
        this.collider = createCollider();
        this.forceGenerator = new GravitationalForceGenerator();
    }

    /**
     * Create appropriate collision shape based on body type
     */
    protected Collider createCollider() {
        switch (bodyType) {
            case STAR:
                return new SphereCollider(radius);
            case PLANET:
                return new SphereCollider(radius);
            case MOON:
                return new SphereCollider(radius);
            case ASTEROID:
                return new AABBCollider(radius * 2, radius * 2, radius * 2);
            case COMET:
                return new SphereCollider(radius);
            case BLACK_HOLE:
                return new SphereCollider(radius);
            case NEBULA:
                return new AABBCollider(radius * 4, radius * 2, radius * 4);
            default:
                return new SphereCollider(radius);
        }
    }

    /**
     * Apply gravitational forces from other bodies
     */
    protected void applyGravitationalForces(List<CelestialBody> bodies) {
        if (!affectedByGravity) return;

        for (CelestialBody other : bodies) {
            if (other == this) continue;

            Vector3f direction = other.position.subtract(position);
            float distance = direction.length();

            if (distance > MathUtil.EPSILON) {
                direction.normalizeLocal();

                // Calculate gravitational force: F = G * m1 * m2 / r²
                float forceMagnitude = GRAVITATIONAL_CONSTANT * mass * other.mass / (distance * distance);
                Vector3f force = direction.multiply(forceMagnitude);

                applyForce(force);
            }
        }
    }

    /**
     * Apply a force to this body
     */
    public void applyForce(Vector3f force) {
        if (rigidBody != null) {
            rigidBody.applyForce(force);
        }
    }

    /**
     * Apply torque to this body
     */
    public void applyTorque(Vector3f torque) {
        if (rigidBody != null) {
            rigidBody.applyTorque(torque);
        }
    }

    /**
     * Update physics simulation
     */
    protected void updatePhysics(float deltaTime) {
        if (rigidBody != null) {
            rigidBody.update(deltaTime);

            // Update position and velocity from physics
            position = rigidBody.getPosition();
            velocity = rigidBody.getVelocity();
            rotation = rigidBody.getRotation();
        }

        // Update rotational physics
        if (rotating && !staticObject) {
            updateRotation(deltaTime);
        }

        // Update orbital mechanics
        if (orbiting && parent != null) {
            updateOrbit(deltaTime);
        }
    }

    /**
     * Update rotational motion
     */
    protected void updateRotation(float deltaTime) {
        if (rotationalPeriod > 0) {
            float angularVelocity = TWO_PI * 3600.0f / rotationalPeriod; // radians per second
            Quaternion rotationDelta = new Quaternion(rotationAxis, angularVelocity * deltaTime);
            rotation = rotationDelta.multiply(rotation).normalizeLocal();
        }
    }

    /**
     * Update orbital mechanics
     */
    protected void updateOrbit(float deltaTime) {
        if (orbit != null && parent != null) {
            orbit.update(deltaTime);
            Vector3f orbitalPosition = orbit.getPosition();
            position = parent.position.add(orbitalPosition);
        }
    }

    // ==============================================
    // ORBITAL MECHANICS
    // ==============================================

    /**
     * Set orbital elements for this body
     */
    public void setOrbit(CelestialBody parent, OrbitalElements orbitalElements) {
        this.parent = parent;
        this.orbit = orbitalElements;
        this.orbiting = true;
        this.isPrimary = false;
    }

    /**
     * Create circular orbit around parent
     */
    public void createCircularOrbit(CelestialBody parent, float orbitalRadius) {
        float orbitalVelocity = (float) Math.sqrt(GRAVITATIONAL_CONSTANT * parent.mass / orbitalRadius);
        float orbitalPeriod = (float) (TWO_PI * orbitalRadius / orbitalVelocity);

        OrbitalElements elements = new OrbitalElements();
        elements.semiMajorAxis = orbitalRadius;
        elements.eccentricity = 0.0f;
        elements.inclination = 0.0f;
        elements.longitudeOfAscendingNode = 0.0f;
        elements.argumentOfPeriapsis = 0.0f;
        elements.meanAnomaly = 0.0f;
        elements.orbitalPeriod = orbitalPeriod;

        setOrbit(parent, elements);

        // Set initial velocity for circular orbit
        this.velocity = parent.velocity.add(
            parent.position.subtract(position).normalize().multiply(orbitalVelocity)
        );
    }

    /**
     * Create elliptical orbit
     */
    public void createEllipticalOrbit(CelestialBody parent, float semiMajorAxis,
                                    float eccentricity, float inclination) {
        float orbitalVelocity = (float) Math.sqrt(GRAVITATIONAL_CONSTANT * parent.mass / semiMajorAxis);
        float orbitalPeriod = TWO_PI * (float) Math.sqrt(Math.pow(semiMajorAxis, 3) /
                                    (GRAVITATIONAL_CONSTANT * parent.mass));

        OrbitalElements elements = new OrbitalElements();
        elements.semiMajorAxis = semiMajorAxis;
        elements.eccentricity = eccentricity;
        elements.inclination = inclination;
        elements.longitudeOfAscendingNode = 0.0f;
        elements.argumentOfPeriapsis = 0.0f;
        elements.meanAnomaly = 0.0f;
        elements.orbitalPeriod = orbitalPeriod;

        setOrbit(parent, elements);
    }

    /**
     * Calculate velocity needed for stable orbit at given distance
     */
    public float calculateOrbitalVelocity(float distance) {
        return (float) Math.sqrt(GRAVITATIONAL_CONSTANT * parent.mass / distance);
    }

    /**
     * Calculate escape velocity from current position
     */
    public float calculateEscapeVelocity() {
        if (parent == null) return 0;
        float distance = position.distance(parent.position);
        return (float) Math.sqrt(2 * GRAVITATIONAL_CONSTANT * parent.mass / distance);
    }

    /**
     * Calculate current orbital period
     */
    public float calculateOrbitalPeriod() {
        if (orbit == null || parent == null) return 0;
        return orbit.orbitalPeriod;
    }

    // ==============================================
    // PHYSICS CALCULATIONS
    // ==============================================

    /**
     * Calculate density from mass and radius
     */
    protected float calculateDensity() {
        float volume = (4.0f / 3.0f) * MathUtil.PI * radius * radius * radius;
        return mass / volume;
    }

    /**
     * Calculate surface gravity
     */
    protected float calculateSurfaceGravity() {
        return GRAVITATIONAL_CONSTANT * mass / (radius * radius);
    }

    /**
     * Calculate escape velocity from surface
     */
    protected float calculateEscapeVelocity() {
        return (float) Math.sqrt(2 * GRAVITATIONAL_CONSTANT * mass / radius);
    }

    /**
     * Calculate Hill sphere radius
     */
    public float calculateHillSphere() {
        if (parent == null) return 0;
        float distance = position.distance(parent.position);
        return distance * (float) Math.pow(mass / (3.0f * parent.mass), 1.0f / 3.0f);
    }

    /**
     * Calculate sphere of influence
     */
    public float calculateSphereOfInfluence() {
        if (parent == null) return 0;
        float distance = position.distance(parent.position);
        return distance * (float) Math.pow(mass / parent.mass, 2.0f / 5.0f);
    }

    // ==============================================
    // COLLISION DETECTION
    // ==============================================

    /**
     * Check if this body is colliding with another
     */
    public boolean isCollidingWith(CelestialBody other) {
        if (!collidable || !other.collidable) return false;

        float distance = position.distance(other.position);
        return distance < (radius + other.radius);
    }

    /**
     * Resolve collision with another body
     */
    public void resolveCollision(CelestialBody other) {
        if (!collidable || !other.collidable) return;

        Vector3f collisionNormal = other.position.subtract(position).normalize();
        float overlap = (radius + other.radius) - position.distance(other.position);

        if (overlap > 0) {
            // Separate the bodies
            float totalMass = mass + other.mass;
            float thisSeparation = overlap * (other.mass / totalMass);
            float otherSeparation = overlap * (mass / totalMass);

            position.subtractLocal(collisionNormal.multiply(thisSeparation));
            other.position.addLocal(collisionNormal.multiply(otherSeparation));

            // Calculate and apply elastic collision response
            Vector3f relativeVelocity = velocity.subtract(other.velocity);
            float velocityAlongNormal = relativeVelocity.dot(collisionNormal);

            if (velocityAlongNormal < 0) {
                float restitution = 0.8f; // Bounciness
                float impulse = -(1 + restitution) * velocityAlongNormal;
                impulse /= (1 / mass + 1 / other.mass);

                Vector3f impulseVector = collisionNormal.multiply(impulse);
                velocity.addLocal(impulseVector.multiply(1 / mass));
                other.velocity.subtractLocal(impulseVector.multiply(1 / other.mass));
            }
        }
    }

    // ==============================================
    // SURFACE AND ENVIRONMENT
    // ==============================================

    /**
     * Get temperature at given altitude above surface
     */
    public float getTemperatureAtAltitude(float altitude) {
        if (atmosphere == null) {
            return temperature - (altitude * 0.0065f); // Lapse rate
        }
        return atmosphere.getTemperatureAtAltitude(altitude);
    }

    /**
     * Get atmospheric pressure at given altitude
     */
    public float getPressureAtAltitude(float altitude) {
        if (atmosphere == null) return 0;
        return atmosphere.getPressureAtAltitude(altitude);
    }

    /**
     * Get atmospheric density at given altitude
     */
    public float getDensityAtAltitude(float altitude) {
        if (atmosphere == null) return 0;
        return atmosphere.getDensityAtAltitude(altitude);
    }

    /**
     * Check if position is within atmospheric bounds
     */
    public boolean isWithinAtmosphere(Vector3f worldPosition) {
        if (atmosphere == null) return false;
        float distance = worldPosition.distance(position);
        return distance <= (radius + atmosphere.getHeight());
    }

    /**
     * Check if body has an atmosphere
     */
    public boolean hasAtmosphere() {
        return atmosphere != null;
    }

    /**
     * Check if surface is habitable
     */
    public boolean isHabitable() {
        return canSupportLife() && getHabitabilityScore() > 0.3f;
    }

    // ==============================================
    // RENDERING AND VISUALS
    // ==============================================

    /**
     * Get the color at given coordinates
     */
    public Color getColorAtCoordinates(Vector3f coordinates) {
        // Default implementation - override for more complex surface coloring
        return color;
    }

    /**
     * Get lighting information for this body
     */
    public LightInfo getLightingInfo(Vector3f observerPosition) {
        LightInfo info = new LightInfo();

        // Calculate light intensity from star (if this is a light source)
        if (lightSource != null && lightSource.getIntensity() > 0) {
            Vector3f direction = position.subtract(observerPosition).normalize();
            float distance = position.distance(observerPosition);
            float intensity = lightSource.getIntensity() / (distance * distance);

            info.intensity = intensity;
            info.color = lightSource.getColor();
            info.direction = direction;
            info.isPointLight = true;
        }

        return info;
    }

    /**
     * Get surface normal at given coordinates
     */
    public Vector3f getSurfaceNormal(Vector3f coordinates) {
        return coordinates.subtract(position).normalize();
    }

    /**
     * Check if this body is visible from given position
     */
    public boolean isVisibleFrom(Vector3f observerPosition) {
        if (!visible) return false;

        float distance = position.distance(observerPosition);
        return distance <= renderDistance;
    }

    // ==============================================
    // RESOURCE MANAGEMENT
    // ==============================================

    /**
     * Check if this body has extractable resources
     */
    public boolean hasResources() {
        return hasResources && resourceNodes != null && resourceNodes.length > 0;
    }

    /**
     * Get resource nodes available for extraction
     */
    public ResourceNode[] getResourceNodes() {
        return resourceNodes;
    }

    /**
     * Extract resources from this body
     */
    public Map<String, Float> extractResources(String resourceType, float amount) {
        Map<String, Float> extracted = new HashMap<>();

        if (hasResources() && resourceNodes != null) {
            for (ResourceNode node : resourceNodes) {
                if (node.canExtract(resourceType)) {
                    float extractedAmount = node.extract(amount);
                    extracted.put(resourceType, extractedAmount);
                }
            }
        }

        return extracted;
    }

    // ==============================================
    // UPDATE AND SIMULATION
    // ==============================================

    /**
     * Main update method called every frame
     */
    public void updateSimulation(float deltaTime) {
        long currentTime = System.currentTimeMillis();
        this.lastDeltaTime = deltaTime;
        this.lastUpdateTime = currentTime;
        this.updateCount++;

        // Update average delta time
        averageDeltaTime = (averageDeltaTime * (updateCount - 1) + deltaTime) / updateCount;

        if (active) {
            updatePhysics(deltaTime);
            update(deltaTime);
        }

        // Update visual effects
        updateEffects(deltaTime);

        this.needsUpdate = false;
    }

    /**
     * Update visual and particle effects
     */
    protected void updateEffects(float deltaTime) {
        animationTime += deltaTime;

        if (particleSystems != null) {
            for (ParticleSystem system : particleSystems) {
                if (system != null) {
                    system.update(deltaTime);
                }
            }
        }
    }

    /**
     * Force an update on the next frame
     */
    public void markForUpdate() {
        this.needsUpdate = true;
    }

    // ==============================================
    // GETTERS AND SETTERS
    // ==============================================

    // Basic properties
    public String getUuid() { return uuid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CelestialBodyType getBodyType() { return bodyType; }
    public void setBodyType(CelestialBodyType type) { this.bodyType = type; }

    public UUIDUtil.ObjectType getObjectType() { return objectType; }

    // Physical properties
    public float getMass() { return mass; }
    public void setMass(float mass) { this.mass = mass; markForUpdate(); }

    public float getRadius() { return radius; }
    public void setRadius(float radius) { this.radius = radius; markForUpdate(); }

    public float getDensity() { return density; }
    public float getSurfaceGravity() { return surfaceGravity; }
    public float getEscapeVelocity() { return escapeVelocity; }
    public float getRotationalPeriod() { return rotationalPeriod; }
    public void setRotationalPeriod(float period) { this.rotationalPeriod = period; }

    // Position and movement
    public Vector3f getPosition() { return position; }
    public void setPosition(Vector3f position) { this.position = position; markForUpdate(); }

    public Vector3f getVelocity() { return velocity; }
    public void setVelocity(Vector3f velocity) { this.velocity = velocity; markForUpdate(); }

    public Vector3f getAcceleration() { return acceleration; }
    public void setAcceleration(Vector3f acceleration) { this.acceleration = acceleration; }

    public Quaternion getRotation() { return rotation; }
    public void setRotation(Quaternion rotation) { this.rotation = rotation; markForUpdate(); }

    // Orbital properties
    public CelestialBody getParent() { return parent; }
    public void setParent(CelestialBody parent) { this.parent = parent; markForUpdate(); }

    public OrbitalElements getOrbit() { return orbit; }
    public void setOrbit(OrbitalElements orbit) { this.orbit = orbit; markForUpdate(); }

    public boolean isPrimary() { return isPrimary; }
    public void setIsPrimary(boolean isPrimary) { this.isPrimary = isPrimary; }

    // Physical state
    public Composition getComposition() { return composition; }
    public void setComposition(Composition composition) { this.composition = composition; }

    public float getTemperature() { return temperature; }
    public void setTemperature(float temperature) { this.temperature = temperature; }

    public float getMagneticField() { return magneticField; }
    public void setMagneticField(float magneticField) { this.magneticField = magneticField; }

    public Atmosphere getAtmosphere() { return atmosphere; }
    public void setAtmosphere(Atmosphere atmosphere) { this.atmosphere = atmosphere; }

    // Visual properties
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; markForUpdate(); }

    public float getAlbedo() { return albedo; }
    public void setAlbedo(float albedo) { this.albedo = albedo; }

    public float getEmissivity() { return emissivity; }
    public void setEmissivity(float emissivity) { this.emissivity = emissivity; }

    // Simulation flags
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public boolean isCollidable() { return collidable; }
    public void setCollidable(boolean collidable) { this.collidable = collidable; }

    public boolean isAffectedByGravity() { return affectedByGravity; }
    public void setAffectedByGravity(boolean affected) { this.affectedByGravity = affected; }

    public float getRenderDistance() { return renderDistance; }
    public void setRenderDistance(float distance) { this.renderDistance = distance; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public boolean isStaticObject() { return staticObject; }
    public void setStaticObject(boolean staticObject) { this.staticObject = staticObject; }

    public boolean isRotating() { return rotating; }
    public void setRotating(boolean rotating) { this.rotating = rotating; }

    public boolean isOrbiting() { return orbiting; }
    public void setOrbiting(boolean orbiting) { this.orbiting = orbiting; }

    // Physics components
    public RigidBody getRigidBody() { return rigidBody; }
    public Collider getCollider() { return collider; }
    public ForceGenerator getForceGenerator() { return forceGenerator; }

    // Gravitational properties
    public float getGravitationalParameter() { return gravitationalParameter; }
    public float getHillSphere() { return hillSphere; }
    public float getSphereOfInfluence() { return sphereOfInfluence; }

    // Performance and debugging
    public long getLastUpdateTime() { return lastUpdateTime; }
    public float getLastDeltaTime() { return lastDeltaTime; }
    public int getUpdateCount() { return updateCount; }
    public float getAverageDeltaTime() { return averageDeltaTime; }
    public boolean needsUpdate() { return needsUpdate; }

    // ==============================================
    // UTILITY METHODS
    // ==============================================

    /**
     * Calculate distance to another celestial body
     */
    public float distanceTo(CelestialBody other) {
        return position.distance(other.position);
    }

    /**
     * Calculate angular size as seen from a position
     */
    public float getAngularSize(Vector3f observerPosition) {
        float distance = position.distance(observerPosition);
        return (float) (2 * Math.atan2(radius, distance)); // in radians
    }

    /**
     * Get the direction from this body to another
     */
    public Vector3f getDirectionTo(CelestialBody other) {
        return other.position.subtract(position).normalize();
    }

    /**
     * Check if this body is in the same system as another
     */
    public boolean isInSameSystem(CelestialBody other) {
        if (parent == null || other.parent == null) {
            return parent == other.parent;
        }
        return parent == other.parent || parent.isInSameSystem(other.parent);
    }

    /**
     * Get object type based on celestial body type
     */
    private UUIDUtil.ObjectType getObjectTypeFromBodyType(CelestialBodyType bodyType) {
        switch (bodyType) {
            case STAR: return UUIDUtil.ObjectType.STAR;
            case PLANET: return UUIDUtil.ObjectType.PLANET;
            case MOON: return UUIDUtil.ObjectType.MOON;
            case ASTEROID: return UUIDUtil.ObjectType.ASTEROID;
            case COMET: return UUIDUtil.ObjectType.COMET;
            case BLACK_HOLE: return UUIDUtil.ObjectType.BLACK_HOLE;
            case NEBULA: return UUIDUtil.ObjectType.NEBULA;
            default: return UUIDUtil.ObjectType.ASTEROID;
        }
    }

    // ==============================================
    // CLONING AND SERIALIZATION
    // ==============================================

    /**
     * Create a deep copy of this celestial body
     */
    @Override
    public CelestialBody clone() {
        try {
            CelestialBody copy = (CelestialBody) super.clone();

            // Deep copy mutable fields
            copy.position = position.clone();
            copy.velocity = velocity.clone();
            copy.acceleration = acceleration.clone();
            copy.rotation = rotation.clone();
            copy.rotationAxis = rotationAxis.clone();
            copy.color = color.clone();

            if (orbit != null) {
                copy.orbit = orbit.clone();
            }

            if (rigidBody != null) {
                copy.rigidBody = rigidBody.clone();
            }

            // Note: Some fields like collider, forceGenerator, particle systems
            // may need specialized copying depending on implementation

            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Failed to clone celestial body", e);
        }
    }

    // ==============================================
    // CONSTANTS
    // ==============================================

    public static final float GRAVITATIONAL_CONSTANT = 6.67430e-11f;
    public static final float TWO_PI = 2.0f * (float) Math.PI;

    // ==============================================
    // NESTED CLASSES AND INTERFACES
    // ==============================================

    /**
     * Types of celestial bodies
     */
    public enum CelestialBodyType {
        STAR,
        PLANET,
        MOON,
        ASTEROID,
        COMET,
        BLACK_HOLE,
        NEBULA,
        SPACE_STATION,
        SPACECRAFT,
        ARTIFICIAL_SATELLITE
    }

    /**
     * Orbital elements for orbital mechanics
     */
    public static class OrbitalElements implements Cloneable {
        public float semiMajorAxis;    // Semi-major axis (meters)
        public float eccentricity;     // Eccentricity (0 = circular, <1 = elliptical)
        public float inclination;      // Inclination (radians)
        public float longitudeOfAscendingNode; // Longitude of ascending node (radians)
        public float argumentOfPeriapsis;      // Argument of periapsis (radians)
        public float meanAnomaly;      // Mean anomaly at epoch (radians)
        public float orbitalPeriod;    // Orbital period (seconds)
        public float epoch;            // Epoch time (milliseconds)

        public void update(float deltaTime) {
            // Update mean anomaly based on orbital period
            if (orbitalPeriod > 0) {
                float meanMotion = TWO_PI / orbitalPeriod; // radians per second
                meanAnomaly += meanMotion * deltaTime;

                // Normalize to [0, 2π)
                meanAnomaly = meanAnomaly % TWO_PI;
                if (meanAnomaly < 0) meanAnomaly += TWO_PI;
            }
        }

        public Vector3f getPosition() {
            // Calculate position from orbital elements
            float radius = semiMajorAxis * (1 - eccentricity * eccentricity) /
                          (1 + eccentricity * (float) Math.cos(meanAnomaly));

            // Calculate position in orbital plane
            float x = radius * (float) Math.cos(meanAnomaly);
            float y = radius * (float) Math.sin(meanAnomaly);
            float z = 0;

            // Apply rotations to get 3D position
            // This is simplified - proper implementation would use full 3D rotation matrices
            return new Vector3f(x, y, z);
        }

        @Override
        public OrbitalElements clone() {
            try {
                return (OrbitalElements) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new RuntimeException("Failed to clone orbital elements", e);
            }
        }
    }

    /**
     * Surface composition of the celestial body
     */
    public static class Composition {
        public float iron;        // Iron content (0-1)
        public float silicon;     // Silicon content (0-1)
        public float oxygen;      // Oxygen content (0-1)
        public float carbon;      // Carbon content (0-1)
        public float water;       // Water content (0-1)
        public float ice;         // Ice content (0-1)
        public float metals;      // Metal content (0-1)
        public float rock;        // Rock content (0-1)
        public float gas;         // Gas content (0-1)

        public float getTotal() {
            return iron + silicon + oxygen + carbon + water + ice + metals + rock + gas;
        }

        public boolean isValid() {
            float total = getTotal();
            return total > 0.95f && total < 1.05f; // Allow small floating point errors
        }
    }

    /**
     * Atmospheric properties
     */
    public static class Atmosphere {
        public float height;           // Atmosphere height (meters)
        public float surfacePressure;  // Surface pressure (Pa)
        public float surfaceTemperature; // Surface temperature (K)
        public float[] composition;    // Atmospheric composition (various gases)
        public String[] gasNames;      // Names of gases

        public float getTemperatureAtAltitude(float altitude) {
            if (altitude > height) return 0;
            float lapseRate = 0.0065f; // K/m (simplified)
            return surfaceTemperature - (altitude * lapseRate);
        }

        public float getPressureAtAltitude(float altitude) {
            if (altitude > height) return 0;
            float scaleHeight = surfaceTemperature / (9.81f * 0.02896f / (8.314f)); // Simplified
            return surfacePressure * (float) Math.exp(-altitude / scaleHeight);
        }

        public float getDensityAtAltitude(float altitude) {
            float pressure = getPressureAtAltitude(altitude);
            float temperature = getTemperatureAtAltitude(altitude);
            return pressure / (8.314f * temperature / 0.02896f); // Ideal gas law
        }
    }

    // ==============================================
    // DEBUG AND STRING REPRESENTATION
    // ==============================================

    @Override
    public String toString() {
        return String.format("CelestialBody[%s - %s, Mass: %.2e kg, Radius: %.2e m, Position: %s]",
                           name, bodyType, mass, radius, position);
    }

    /**
     * Get detailed information about this celestial body
     */
    public String getDetailedInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== ").append(name).append(" ===\n");
        info.append("Type: ").append(bodyType).append("\n");
        info.append("Mass: ").append(MathUtil.formatMass(mass)).append("\n");
        info.append("Radius: ").append(MathUtil.formatDistance(radius)).append("\n");
        info.append("Density: ").append(String.format("%.2f kg/m³", density)).append("\n");
        info.append("Surface Gravity: ").append(String.format("%.2f m/s²", surfaceGravity)).append("\n");
        info.append("Escape Velocity: ").append(MathUtil.formatVelocity(escapeVelocity)).append("\n");
        info.append("Temperature: ").append(String.format("%.1f K", temperature)).append("\n");
        info.append("Position: ").append(String.format("(%.2e, %.2e, %.2e)", position.getX(), position.getY(), position.getZ())).append("\n");
        info.append("Velocity: ").append(MathUtil.formatVelocity(velocity.length())).append("\n");

        if (hasAtmosphere()) {
            info.append("Has Atmosphere: Yes\n");
            info.append("Surface Pressure: ").append(String.format("%.2f kPa", surfacePressure / 1000)).append("\n");
        } else {
            info.append("Has Atmosphere: No\n");
        }

        if (hasResources()) {
            info.append("Has Resources: Yes\n");
        }

        if (isHabitable()) {
            info.append("Habitable: Yes\n");
        }

        return info.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        CelestialBody that = (CelestialBody) obj;
        return uuid.equals(that.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }
}

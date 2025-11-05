package com.spaceexplorer.physics;

import com.spaceexplorer.entities.*;
import com.spaceexplorer.util.*;

import java.util.*;
import java.util.concurrent.*;

public class PhysicsEngine {
    
    private PhysicsWorld world;
    private ContactResolver contactResolver;
    private ForceGenerator forceGenerator;
    private Integrator integrator;
    private CollisionDetector collisionDetector;
    private ConstraintSolver constraintSolver;
    
    private List<RigidBody> rigidBodies;
    private List<Particle> particles;
    private List<Constraint> constraints;
    
    private ThreadPoolExecutor physicsThreadPool;
    private Vector3f gravity;
    private float timeScale;
    
    public PhysicsEngine() {
        this.world = new PhysicsWorld();
        this.contactResolver = new ContactResolver();
        this.forceGenerator = new ForceGenerator();
        this.integrator = new Integrator();
        this.collisionDetector = new CollisionDetector();
        this.constraintSolver = new ConstraintSolver();
        
        this.rigidBodies = new CopyOnWriteArrayList<>();
        this.particles = new CopyOnWriteArrayList<>();
        this.constraints = new CopyOnWriteArrayList<>();
        
        this.physicsThreadPool = (ThreadPoolExecutor) Executors.newFixedThreadPool(4);
        this.gravity = new Vector3f(0.0f, -9.81f, 0.0f);
        this.timeScale = 1.0f;
    }
    
    public void initialize() {
        world.initialize();
        contactResolver.initialize();
        forceGenerator.initialize();
        integrator.initialize();
        collisionDetector.initialize();
        constraintSolver.initialize();
    }
    
    public void update(float deltaTime) {
        float scaledDelta = deltaTime * timeScale;
        
        // Generate forces
        forceGenerator.generateForces(rigidBodies, scaledDelta);
        
        // Integrate motion
        integrateMotion(scaledDelta);
        
        // Detect collisions
        List<Contact> contacts = collisionDetector.detectCollisions(rigidBodies);
        
        // Resolve contacts
        contactResolver.resolveContacts(contacts);
        
        // Solve constraints
        constraintSolver.solveConstraints(constraints, scaledDelta);
        
        // Update particles
        updateParticles(scaledDelta);
        
        // Update world state
        world.update(scaledDelta);
    }
    
    private void integrateMotion(float deltaTime) {
        physicsThreadPool.submit(() -> {
            for (RigidBody body : rigidBodies) {
                if (body.isDynamic()) {
                    integrator.integrate(body, deltaTime);
                }
            }
        });
    }
    
    private void updateParticles(float deltaTime) {
        physicsThreadPool.submit(() -> {
            for (Particle particle : particles) {
                particle.update(deltaTime);
            }
        });
    }
    
    public void addRigidBody(RigidBody body) {
        rigidBodies.add(body);
        world.addBody(body);
    }
    
    public void removeRigidBody(RigidBody body) {
        rigidBodies.remove(body);
        world.removeBody(body);
    }
    
    public void addParticle(Particle particle) {
        particles.add(particle);
        world.addParticle(particle);
    }
    
    public void addConstraint(Constraint constraint) {
        constraints.add(constraint);
        world.addConstraint(constraint);
    }
    
    public void setGravity(Vector3f gravity) { this.gravity = gravity; }
    public void setTimeScale(float timeScale) { this.timeScale = timeScale; }
    
    public List<RigidBody> getRigidBodies() { return new ArrayList<>(rigidBodies); }
    public List<Particle> getParticles() { return new ArrayList<>(particles); }
    
    public void cleanup() {
        physicsThreadPool.shutdown();
        world.cleanup();
    }
}
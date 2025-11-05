package com.spaceexplorer.util;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Comprehensive geometry utility class for spatial calculations, collision detection,
 * and geometric operations. Provides optimized algorithms for 2D and 3D geometry
 * including ray casting, shape intersection, distance calculations, and spatial
 * partitioning utilities optimized for space game physics and rendering.
 *
 * @author Space Explorer Development Team
 */
public class GeometryUtil {

    // Geometric intersection results
    public static class IntersectionResult {
        public final boolean intersects;
        public final float distance;
        public final Vector3f point;
        public final Vector3f normal;
        public final Vector3f uv; // Texture coordinates

        public IntersectionResult(boolean intersects) {
            this(intersects, 0, null, null, null);
        }

        public IntersectionResult(boolean intersects, float distance) {
            this(intersects, distance, null, null, null);
        }

        public IntersectionResult(boolean intersects, float distance, Vector3f point, Vector3f normal, Vector3f uv) {
            this.intersects = intersects;
            this.distance = distance;
            this.point = point;
            this.normal = normal;
            this.uv = uv;
        }

        public boolean hasPoint() { return point != null; }
        public boolean hasNormal() { return normal != null; }
        public boolean hasUV() { return uv != null; }
    }

    // Ray structure for raycasting
    public static class Ray {
        public final Vector3f origin;
        public final Vector3f direction;
        public final float length;

        public Ray(Vector3f origin, Vector3f direction) {
            this(origin, direction, Float.POSITIVE_INFINITY);
        }

        public Ray(Vector3f origin, Vector3f direction, float length) {
            this.origin = origin;
            this.direction = direction.normalize();
            this.length = length;
        }

        public Vector3f getPoint(float t) {
            return origin.add(direction.multiply(t));
        }

        public Ray offset(Vector3f offset) {
            return new Ray(origin.add(offset), direction, length);
        }

        public Ray scaled(float scale) {
            return new Ray(origin, direction, length * scale);
        }
    }

    // Bounding volumes
    public static class AABB {
        public final Vector3f min;
        public final Vector3f max;

        public AABB(Vector3f min, Vector3f max) {
            this.min = min;
            this.max = max;
        }

        public AABB(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
            this.min = new Vector3f(minX, minY, minZ);
            this.max = new Vector3f(maxX, maxY, maxZ);
        }

        public boolean contains(Vector3f point) {
            return point.getX() >= min.getX() && point.getX() <= max.getX() &&
                   point.getY() >= min.getY() && point.getY() <= max.getY() &&
                   point.getZ() >= min.getZ() && point.getZ() <= max.getZ();
        }

        public boolean intersects(AABB other) {
            return !(max.getX() < other.min.getX() || min.getX() > other.max.getX() ||
                     max.getY() < other.min.getY() || min.getY() > other.max.getY() ||
                     max.getZ() < other.min.getZ() || min.getZ() > other.max.getZ());
        }

        public Vector3f getCenter() {
            return min.add(max).multiply(0.5f);
        }

        public Vector3f getSize() {
            return max.subtract(min);
        }

        public float getVolume() {
            Vector3f size = getSize();
            return size.getX() * size.getY() * size.getZ();
        }

        public float getSurfaceArea() {
            Vector3f size = getSize();
            return 2 * (size.getX() * size.getY() + size.getX() * size.getZ() + size.getY() * size.getZ());
        }

        public AABB expand(float amount) {
            Vector3f expansion = new Vector3f(amount, amount, amount);
            return new AABB(min.subtract(expansion), max.add(expansion));
        }

        public AABB expand(Vector3f amount) {
            return new AABB(min.subtract(amount), max.add(amount));
        }

        public AABB merge(AABB other) {
            return new AABB(
                new Vector3f(Math.min(min.getX(), other.min.getX()),
                           Math.min(min.getY(), other.min.getY()),
                           Math.min(min.getZ(), other.min.getZ())),
                new Vector3f(Math.max(max.getX(), other.max.getX()),
                           Math.max(max.getY(), other.max.getY()),
                           Math.max(max.getZ(), other.max.getZ()))
            );
        }
    }

    public static class Sphere {
        public final Vector3f center;
        public final float radius;

        public Sphere(Vector3f center, float radius) {
            this.center = center;
            this.radius = radius;
        }

        public boolean contains(Vector3f point) {
            return center.distance(point) <= radius;
        }

        public boolean intersects(Sphere other) {
            return center.distance(other.center) <= radius + other.radius;
        }

        public boolean intersects(AABB aabb) {
            float squaredDistance = squaredDistanceToAABB(aabb);
            return squaredDistance <= radius * radius;
        }

        private float squaredDistanceToAABB(AABB aabb) {
            float dx = 0, dy = 0, dz = 0;

            if (center.getX() < aabb.min.getX()) dx = aabb.min.getX() - center.getX();
            else if (center.getX() > aabb.max.getX()) dx = center.getX() - aabb.max.getX();

            if (center.getY() < aabb.min.getY()) dy = aabb.min.getY() - center.getY();
            else if (center.getY() > aabb.max.getY()) dy = center.getY() - aabb.max.getY();

            if (center.getZ() < aabb.min.getZ()) dz = aabb.min.getZ() - center.getZ();
            else if (center.getZ() > aabb.max.getZ()) dz = center.getZ() - aabb.max.getZ();

            return dx * dx + dy * dy + dz * dz;
        }

        public float getVolume() {
            return 4.0f * MathUtil.PI * radius * radius * radius / 3.0f;
        }

        public float getSurfaceArea() {
            return 4.0f * MathUtil.PI * radius * radius;
        }

        public Sphere expand(float amount) {
            return new Sphere(center, radius + amount);
        }
    }

    // Triangle structure for mesh operations
    public static class Triangle {
        public final Vector3f a, b, c;
        public final Vector3f normal;
        public final float area;

        public Triangle(Vector3f a, Vector3f b, Vector3f c) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.normal = calculateNormal(a, b, c);
            this.area = calculateArea(a, b, c);
        }

        private static Vector3f calculateNormal(Vector3f a, Vector3f b, Vector3f c) {
            Vector3f edge1 = b.subtract(a);
            Vector3f edge2 = c.subtract(a);
            return edge1.cross(edge2).normalize();
        }

        private static float calculateArea(Vector3f a, Vector3f b, Vector3f c) {
            Vector3f edge1 = b.subtract(a);
            Vector3f edge2 = c.subtract(a);
            return edge1.cross(edge2).length() * 0.5f;
        }

        public boolean containsPoint(Vector3f point) {
            // Barycentric coordinate test
            Vector3f v0 = c.subtract(a);
            Vector3f v1 = b.subtract(a);
            Vector3f v2 = point.subtract(a);

            float dot00 = v0.dot(v0);
            float dot01 = v0.dot(v1);
            float dot02 = v0.dot(v2);
            float dot11 = v1.dot(v1);
            float dot12 = v1.dot(v2);

            float denom = dot00 * dot11 - dot01 * dot01;
            if (Math.abs(denom) < MathUtil.EPSILON) return false;

            float invDenom = 1.0f / denom;
            float u = (dot11 * dot02 - dot01 * dot12) * invDenom;
            float v = (dot00 * dot12 - dot01 * dot02) * invDenom;

            return u >= 0 && v >= 0 && (u + v) <= 1;
        }

        public Vector3f getCentroid() {
            return new Vector3f(
                (a.getX() + b.getX() + c.getX()) / 3.0f,
                (a.getY() + b.getY() + c.getY()) / 3.0f,
                (a.getZ() + b.getZ() + c.getZ()) / 3.0f
            );
        }

        public float[] getBarycentricCoordinates(Vector3f point) {
            return MathUtil.barycentricCoordinates(point, a, b, c);
        }
    }

    // ==============================================
    // BASIC GEOMETRIC OPERATIONS
    // ==============================================

    /**
     * Calculate the distance from a point to a line segment
     */
    public static float distancePointToLineSegment(Vector3f point, Vector3f lineStart, Vector3f lineEnd) {
        return (float) Math.sqrt(squaredDistancePointToLineSegment(point, lineStart, lineEnd));
    }

    public static float squaredDistancePointToLineSegment(Vector3f point, Vector3f lineStart, Vector3f lineEnd) {
        Vector3f lineVec = lineEnd.subtract(lineStart);
        Vector3f pointVec = point.subtract(lineStart);

        float lineLengthSq = lineVec.lengthSquared();
        if (lineLengthSq == 0) {
            return pointVec.lengthSquared();
        }

        float t = MathUtil.clamp(pointVec.dot(lineVec) / lineLengthSq, 0, 1);
        Vector3f projection = lineStart.add(lineVec.multiply(t));
        return point.distanceSquared(projection);
    }

    /**
     * Calculate distance from point to plane
     */
    public static float distancePointToPlane(Vector3f point, Vector3f planePoint, Vector3f planeNormal) {
        return planeNormal.normalize().dot(point.subtract(planePoint));
    }

    /**
     * Check if point is on the same side of a line as another point (2D)
     */
    public static boolean sameSide2D(Vector3f p1, Vector3f p2, Vector3f a, Vector3f b) {
        Vector3f cp1 = b.subtract(a).cross(p1.subtract(a));
        Vector3f cp2 = b.subtract(a).cross(p2.subtract(a));
        return cp1.dot(cp2) >= 0;
    }

    // ==============================================
    // RAY CASTING AND INTERSECTION
    // ==============================================

    /**
     * Ray-sphere intersection
     */
    public static IntersectionResult raySphere(Ray ray, Sphere sphere) {
        Vector3f oc = ray.origin.subtract(sphere.center);
        float a = ray.direction.dot(ray.direction);
        float b = 2.0f * oc.dot(ray.direction);
        float c = oc.dot(oc) - sphere.radius * sphere.radius;
        float discriminant = b * b - 4 * a * c;

        if (discriminant < 0) {
            return new IntersectionResult(false);
        }

        float t = (-b - (float) Math.sqrt(discriminant)) / (2 * a);
        if (t < 0 || t > ray.length) {
            t = (-b + (float) Math.sqrt(discriminant)) / (2 * a);
            if (t < 0 || t > ray.length) {
                return new IntersectionResult(false);
            }
        }

        Vector3f point = ray.getPoint(t);
        Vector3f normal = point.subtract(sphere.center).normalize();
        return new IntersectionResult(true, t, point, normal, null);
    }

    /**
     * Ray-AABB intersection using slab method
     */
    public static IntersectionResult rayAABB(Ray ray, AABB aabb) {
        float tmin = 0;
        float tmax = ray.length;

        // X slab
        if (Math.abs(ray.direction.getX()) < MathUtil.EPSILON) {
            if (ray.origin.getX() < aabb.min.getX() || ray.origin.getX() > aabb.max.getX()) {
                return new IntersectionResult(false);
            }
        } else {
            float t1 = (aabb.min.getX() - ray.origin.getX()) / ray.direction.getX();
            float t2 = (aabb.max.getX() - ray.origin.getX()) / ray.direction.getX();
            float tNear = Math.min(t1, t2);
            float tFar = Math.max(t1, t2);

            tmin = Math.max(tmin, tNear);
            tmax = Math.min(tmax, tFar);

            if (tmin > tmax) return new IntersectionResult(false);
        }

        // Y slab
        if (Math.abs(ray.direction.getY()) < MathUtil.EPSILON) {
            if (ray.origin.getY() < aabb.min.getY() || ray.origin.getY() > aabb.max.getY()) {
                return new IntersectionResult(false);
            }
        } else {
            float t1 = (aabb.min.getY() - ray.origin.getY()) / ray.direction.getY();
            float t2 = (aabb.max.getY() - ray.origin.getY()) / ray.direction.getY();
            float tNear = Math.min(t1, t2);
            float tFar = Math.max(t1, t2);

            tmin = Math.max(tmin, tNear);
            tmax = Math.min(tmax, tFar);

            if (tmin > tmax) return new IntersectionResult(false);
        }

        // Z slab
        if (Math.abs(ray.direction.getZ()) < MathUtil.EPSILON) {
            if (ray.origin.getZ() < aabb.min.getZ() || ray.origin.getZ() > aabb.max.getZ()) {
                return new IntersectionResult(false);
            }
        } else {
            float t1 = (aabb.min.getZ() - ray.origin.getZ()) / ray.direction.getZ();
            float t2 = (aabb.max.getZ() - ray.origin.getZ()) / ray.direction.getZ();
            float tNear = Math.min(t1, t2);
            float tFar = Math.max(t1, t2);

            tmin = Math.max(tmin, tNear);
            tmax = Math.min(tmax, tFar);

            if (tmin > tmax) return new IntersectionResult(false);
        }

        if (tmax < 0) return new IntersectionResult(false);

        float t = tmin >= 0 ? tmin : tmax;
        if (t < 0 || t > ray.length) return new IntersectionResult(false);

        Vector3f point = ray.getPoint(t);
        Vector3f normal = calculateAABBHitNormal(point, aabb);
        return new IntersectionResult(true, t, point, normal, null);
    }

    private static Vector3f calculateAABBHitNormal(Vector3f point, AABB aabb) {
        Vector3f center = aabb.getCenter();
        Vector3f diff = point.subtract(center);

        float dx = (aabb.max.getX() - center.getX()) - Math.abs(diff.getX());
        float dy = (aabb.max.getY() - center.getY()) - Math.abs(diff.getY());
        float dz = (aabb.max.getZ() - center.getZ()) - Math.abs(diff.getZ());

        if (dx < dy && dx < dz) {
            return new Vector3f(Math.signum(diff.getX()), 0, 0);
        } else if (dy < dz) {
            return new Vector3f(0, Math.signum(diff.getY()), 0);
        } else {
            return new Vector3f(0, 0, Math.signum(diff.getZ()));
        }
    }

    /**
     * Ray-triangle intersection using Möller–Trumbore algorithm
     */
    public static IntersectionResult rayTriangle(Ray ray, Triangle triangle) {
        Vector3f edge1 = triangle.b.subtract(triangle.a);
        Vector3f edge2 = triangle.c.subtract(triangle.a);
        Vector3f pvec = ray.direction.cross(edge2);
        float det = edge1.dot(pvec);

        if (Math.abs(det) < MathUtil.EPSILON) {
            return new IntersectionResult(false);
        }

        float invDet = 1.0f / det;
        Vector3f tvec = ray.origin.subtract(triangle.a);
        float u = tvec.dot(pvec) * invDet;

        if (u < 0 || u > 1) {
            return new IntersectionResult(false);
        }

        Vector3f qvec = tvec.cross(edge1);
        float v = ray.direction.dot(qvec) * invDet;

        if (v < 0 || u + v > 1) {
            return new IntersectionResult(false);
        }

        float t = edge2.dot(qvec) * invDet;

        if (t < 0 || t > ray.length) {
            return new IntersectionResult(false);
        }

        Vector3f point = ray.getPoint(t);
        return new IntersectionResult(true, t, point, triangle.normal, new Vector3f(u, v, 1 - u - v));
    }

    /**
     * Ray-plane intersection
     */
    public static IntersectionResult rayPlane(Ray ray, Vector3f planePoint, Vector3f planeNormal) {
        float denom = ray.direction.dot(planeNormal);

        if (Math.abs(denom) < MathUtil.EPSILON) {
            // Ray is parallel to plane
            return new IntersectionResult(false);
        }

        float t = planePoint.subtract(ray.origin).dot(planeNormal) / denom;

        if (t < 0 || t > ray.length) {
            return new IntersectionResult(false);
        }

        Vector3f point = ray.getPoint(t);
        return new IntersectionResult(true, t, point, planeNormal, null);
    }

    /**
     * Ray-circle intersection (2D circle in 3D space)
     */
    public static IntersectionResult rayCircle(Ray ray, Vector3f circleCenter, Vector3f circleNormal, float radius) {
        // First check if ray intersects the plane
        IntersectionResult planeResult = rayPlane(ray, circleCenter, circleNormal);
        if (!planeResult.intersects) {
            return new IntersectionResult(false);
        }

        // Then check if intersection point is within the circle radius
        Vector3f point = planeResult.point;
        float distance = circleCenter.distance(point);

        if (distance > radius) {
            return new IntersectionResult(false);
        }

        // Calculate UV coordinates for circle
        Vector3f local = point.subtract(circleCenter);
        Vector3f right = circleNormal.cross(Vector3f.UNIT_Y);
        if (right.length() < MathUtil.EPSILON) {
            right = circleNormal.cross(Vector3f.UNIT_X);
        }
        right.normalizeLocal();

        Vector3f forward = right.cross(circleNormal).normalize();
        float u = (local.dot(right) / radius + 1) * 0.5f;
        float v = (local.dot(forward) / radius + 1) * 0.5f;

        return new IntersectionResult(true, planeResult.distance, point, circleNormal, new Vector3f(u, v, 0));
    }

    // ==============================================
    // SHAPE TO SHAPE INTERSECTIONS
    // ==============================================

    /**
     * Sphere-sphere intersection
     */
    public static boolean sphereSphere(Sphere s1, Sphere s2) {
        return s1.intersects(s2);
    }

    /**
     * AABB-AABB intersection
     */
    public static boolean aabbAABB(AABB b1, AABB b2) {
        return b1.intersects(b2);
    }

    /**
     * Sphere-AABB intersection
     */
    public static boolean sphereAABB(Sphere sphere, AABB aabb) {
        return sphere.intersects(aabb);
    }

    /**
     * Triangle-AABB intersection
     */
    public static boolean triangleAABB(Triangle triangle, AABB aabb) {
        // Use separating axis theorem
        Vector3f[] axes = getAABBAxes(aabb);

        // Test triangle edges against AABB axes
        Vector3f[] triangleEdges = {
            triangle.b.subtract(triangle.a),
            triangle.c.subtract(triangle.b),
            triangle.a.subtract(triangle.c)
        };

        for (Vector3f edge : triangleEdges) {
            for (Vector3f axis : axes) {
                Vector3f sepAxis = edge.cross(axis).normalize();
                if (!overlapsOnAxis(triangle, aabb, sepAxis)) {
                    return false;
                }
            }
        }

        // Test triangle normal against AABB axes
        Vector3f triangleNormal = triangle.normal;
        for (Vector3f axis : axes) {
            if (!overlapsOnAxis(triangle, aabb, triangleNormal.cross(axis).normalize())) {
                return false;
            }
        }

        return true;
    }

    private static Vector3f[] getAABBAxes(AABB aabb) {
        Vector3f size = aabb.getSize();
        Vector3f center = aabb.getCenter();

        return new Vector3f[]{
            new Vector3f(1, 0, 0),
            new Vector3f(0, 1, 0),
            new Vector3f(0, 0, 1)
        };
    }

    private static boolean overlapsOnAxis(Triangle triangle, AABB aabb, Vector3f axis) {
        float triangleMin = Float.MAX_VALUE;
        float triangleMax = Float.MIN_VALUE;

        Vector3f[] vertices = {triangle.a, triangle.b, triangle.c};
        for (Vector3f vertex : vertices) {
            float projection = vertex.dot(axis);
            triangleMin = Math.min(triangleMin, projection);
            triangleMax = Math.max(triangleMax, projection);
        }

        float aabbMin = aabb.min.dot(axis);
        float aabbMax = aabb.max.dot(axis);

        return !(triangleMax < aabbMin || triangleMin > aabbMax);
    }

    // ==============================================
    // DISTANCE CALCULATIONS
    // ==============================================

    /**
     * Distance between two AABBs
     */
    public static float distanceAABB(AABB a, AABB b) {
        float dx = Math.max(0, Math.max(a.min.getX() - b.max.getX(), b.min.getX() - a.max.getX()));
        float dy = Math.max(0, Math.max(a.min.getY() - b.max.getY(), b.min.getY() - a.max.getY()));
        float dz = Math.max(0, Math.max(a.min.getZ() - b.max.getZ(), b.min.getZ() - a.max.getZ()));
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Distance between point and AABB
     */
    public static float distancePointAABB(Vector3f point, AABB aabb) {
        float dx = Math.max(0, Math.max(aabb.min.getX() - point.getX(), point.getX() - aabb.max.getX()));
        float dy = Math.max(0, Math.max(aabb.min.getY() - point.getY(), point.getY() - aabb.max.getY()));
        float dz = Math.max(0, Math.max(aabb.min.getZ() - point.getZ(), point.getZ() - aabb.max.getZ()));
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Distance between sphere and AABB
     */
    public static float distanceSphereAABB(Sphere sphere, AABB aabb) {
        float pointDistance = distancePointAABB(sphere.center, aabb);
        return Math.max(0, pointDistance - sphere.radius);
    }

    // ==============================================
    // SPATIAL PARTITIONING
    // ==============================================

    /**
     * Create octree node for spatial partitioning
     */
    public static class OctreeNode {
        public final AABB bounds;
        public final List<Vector3f> points;
        public final List<OctreeNode> children;
        public final int maxPoints;
        public final int maxDepth;
        public final int depth;

        public OctreeNode(AABB bounds, int maxPoints, int maxDepth) {
            this(bounds, maxPoints, maxDepth, 0);
        }

        private OctreeNode(AABB bounds, int maxPoints, int maxDepth, int depth) {
            this.bounds = bounds;
            this.points = new ArrayList<>();
            this.children = new ArrayList<>();
            this.maxPoints = maxPoints;
            this.maxDepth = maxDepth;
            this.depth = depth;
        }

        public void insert(Vector3f point) {
            if (!bounds.contains(point)) return;

            if (children.isEmpty() && (points.size() < maxPoints || depth >= maxDepth)) {
                points.add(point);
                return;
            }

            if (children.isEmpty()) {
                subdivide();
            }

            for (OctreeNode child : children) {
                if (child.bounds.contains(point)) {
                    child.insert(point);
                    return;
                }
            }

            // Point doesn't fit in any child, add to current node
            points.add(point);
        }

        public List<Vector3f> query(AABB range) {
            List<Vector3f> result = new ArrayList<>();

            if (!bounds.intersects(range)) {
                return result;
            }

            for (Vector3f point : points) {
                if (range.contains(point)) {
                    result.add(point);
                }
            }

            for (OctreeNode child : children) {
                result.addAll(child.query(range));
            }

            return result;
        }

        private void subdivide() {
            Vector3f center = bounds.getCenter();
            Vector3f size = bounds.getSize().multiply(0.5f);

            // Create 8 child octants
            children.add(new OctreeNode(new AABB(bounds.min, center), maxPoints, maxDepth, depth + 1)); // (-,-,-)
            children.add(new OctreeNode(new AABB(
                new Vector3f(center.getX(), bounds.min.getY(), bounds.min.getZ()),
                new Vector3f(bounds.max.getX(), center.getY(), center.getZ())
            ), maxPoints, maxDepth, depth + 1)); // (+,-,-)

            // Continue with other octants...
            // (I'll add a few more for completeness)
            children.add(new OctreeNode(new AABB(
                new Vector3f(bounds.min.getX(), center.getY(), bounds.min.getZ()),
                new Vector3f(center.getX(), bounds.max.getY(), center.getZ())
            ), maxPoints, maxDepth, depth + 1)); // (-,+,-)

            children.add(new OctreeNode(new AABB(
                new Vector3f(center.getX(), center.getY(), bounds.min.getZ()),
                new Vector3f(bounds.max.getX(), bounds.max.getY(), center.getZ())
            ), maxPoints, maxDepth, depth + 1)); // (+,+,-)

            // Remaining 4 octants for positive Z
            children.add(new OctreeNode(new AABB(
                new Vector3f(bounds.min.getX(), bounds.min.getY(), center.getZ()),
                new Vector3f(center.getX(), center.getY(), bounds.max.getZ())
            ), maxPoints, maxDepth, depth + 1)); // (-,-,+)

            children.add(new OctreeNode(new AABB(
                new Vector3f(center.getX(), bounds.min.getY(), center.getZ()),
                new Vector3f(bounds.max.getX(), center.getY(), bounds.max.getZ())
            ), maxPoints, maxDepth, depth + 1)); // (+,-,+)

            children.add(new OctreeNode(new AABB(
                new Vector3f(bounds.min.getX(), center.getY(), center.getZ()),
                new Vector3f(center.getX(), bounds.max.getY(), bounds.max.getZ())
            ), maxPoints, maxDepth, depth + 1)); // (-,+,+)

            children.add(new OctreeNode(new AABB(center, bounds.max), maxPoints, maxDepth, depth + 1)); // (+,+,+)

            // Redistribute existing points to children
            points.removeIf(point -> {
                for (OctreeNode child : children) {
                    if (child.bounds.contains(point)) {
                        child.insert(point);
                        return true;
                    }
                }
                return false;
            });
        }
    }

    // ==============================================
    // UTILITY FUNCTIONS
    // ==============================================

    /**
     * Generate random points within a sphere
     */
    public static Vector3f randomPointInSphere(float radius) {
        Vector3f direction = RandomUtil.nextUnitVector3();
        float distance = (float) Math.cbrt(ThreadLocalRandom.current().nextDouble()) * radius;
        return direction.multiply(distance);
    }

    /**
     * Generate random points on a sphere surface
     */
    public static Vector3f randomPointOnSphere(float radius) {
        return RandomUtil.nextUnitVector3().multiply(radius);
    }

    /**
     * Generate random points within an AABB
     */
    public static Vector3f randomPointInAABB(AABB aabb) {
        Vector3f size = aabb.getSize();
        return new Vector3f(
            aabb.min.getX() + ThreadLocalRandom.current().nextFloat() * size.getX(),
            aabb.min.getY() + ThreadLocalRandom.current().nextFloat() * size.getY(),
            aabb.min.getZ() + ThreadLocalRandom.current().nextFloat() * size.getZ()
        );
    }

    /**
     * Calculate the minimum enclosing sphere for a set of points
     */
    public static Sphere minimumEnclosingSphere(List<Vector3f> points) {
        if (points.isEmpty()) {
            return new Sphere(Vector3f.ZERO, 0);
        }

        // Start with first point as center
        Vector3f center = new Vector3f(points.get(0));
        float radius = 0;

        for (Vector3f point : points) {
            float distance = center.distance(point);
            if (distance > radius) {
                // Update center and radius
                center = point;
                radius = distance;
            }
        }

        return new Sphere(center, radius);
    }

    /**
     * Calculate the convex hull of a set of 3D points (simplified)
     */
    public static List<Triangle> convexHull(List<Vector3f> points) {
        if (points.size() < 4) {
            return new ArrayList<>();
        }

        // Simplified convex hull - for production, use a proper algorithm like QuickHull
        List<Triangle> hull = new ArrayList<>();

        // Find extreme points
        Vector3f minX = points.get(0), maxX = points.get(0);
        Vector3f minY = points.get(0), maxY = points.get(0);
        Vector3f minZ = points.get(0), maxZ = points.get(0);

        for (Vector3f point : points) {
            if (point.getX() < minX.getX()) minX = point;
            if (point.getX() > maxX.getX()) maxX = point;
            if (point.getY() < minY.getY()) minY = point;
            if (point.getY() > maxY.getY()) maxY = point;
            if (point.getZ() < minZ.getZ()) minZ = point;
            if (point.getZ() > maxZ.getZ()) maxZ = point;
        }

        // Create basic tetrahedron
        hull.add(new Triangle(minX, maxX, minY));
        hull.add(new Triangle(minX, maxX, maxZ));
        hull.add(new Triangle(minX, minY, maxZ));
        hull.add(new Triangle(maxX, minY, maxZ));

        return hull;
    }

    /**
     * Calculate surface area of a triangle mesh
     */
    public static float surfaceArea(List<Triangle> triangles) {
        float area = 0;
        for (Triangle triangle : triangles) {
            area += triangle.area;
        }
        return area;
    }

    /**
     * Calculate volume of a closed triangle mesh
     */
    public static float volume(List<Triangle> triangles) {
        float volume = 0;
        for (Triangle triangle : triangles) {
            volume += triangle.a.dot(triangle.b.cross(triangle.c)) / 6.0f;
        }
        return Math.abs(volume);
    }

    /**
     * Find closest point on triangle to a given point
     */
    public static Vector3f closestPointOnTriangle(Vector3f point, Triangle triangle) {
        // Check if point is inside the triangle
        if (triangle.containsPoint(point)) {
            return point;
        }

        // Find closest point on edges
        Vector3f closest = null;
        float minDistance = Float.MAX_VALUE;

        Vector3f[][] edges = {
            {triangle.a, triangle.b},
            {triangle.b, triangle.c},
            {triangle.c, triangle.a}
        };

        for (Vector3f[] edge : edges) {
            Vector3f edgePoint = closestPointOnLineSegment(point, edge[0], edge[1]);
            float distance = point.distance(edgePoint);
            if (distance < minDistance) {
                minDistance = distance;
                closest = edgePoint;
            }
        }

        return closest;
    }

    private static Vector3f closestPointOnLineSegment(Vector3f point, Vector3f lineStart, Vector3f lineEnd) {
        Vector3f lineVec = lineEnd.subtract(lineStart);
        Vector3f pointVec = point.subtract(lineStart);

        float lineLengthSq = lineVec.lengthSquared();
        if (lineLengthSq == 0) {
            return lineStart;
        }

        float t = MathUtil.clamp(pointVec.dot(lineVec) / lineLengthSq, 0, 1);
        return lineStart.add(lineVec.multiply(t));
    }

    /**
     * Project point onto line
     */
    public static Vector3f projectPointOnLine(Vector3f point, Vector3f linePoint, Vector3f lineDirection) {
        Vector3f toPoint = point.subtract(linePoint);
        float t = toPoint.dot(lineDirection) / lineDirection.lengthSquared();
        return linePoint.add(lineDirection.multiply(t));
    }

    /**
     * Check if two line segments intersect in 2D
     */
    public static boolean lineSegmentsIntersect2D(Vector3f p1, Vector3f p2, Vector3f q1, Vector3f q2) {
        // Convert to 2D (ignore Z coordinate for this test)
        Vector2D a1 = new Vector2D(p1.getX(), p1.getY());
        Vector2D a2 = new Vector2D(p2.getX(), p2.getY());
        Vector2D b1 = new Vector2D(q1.getX(), q1.getY());
        Vector2D b2 = new Vector2D(q2.getX(), q2.getY());

        return lineLineIntersection(a1, a2, b1, b2).intersects;
    }

    /**
     * 2D Vector class for line intersection
     */
    private static class Vector2D {
        public final float x, y;

        public Vector2D(float x, float y) {
            this.x = x;
            this.y = y;
        }

        public Vector2D subtract(Vector2D other) {
            return new Vector2D(x - other.x, y - other.y);
        }

        public float cross(Vector2D other) {
            return x * other.y - y * other.x;
        }

        public float dot(Vector2D other) {
            return x * other.x + y * other.y;
        }
    }

    /**
     * 2D line intersection
     */
    private static class IntersectionResult2D {
        public final boolean intersects;
        public final Vector2D point;
        public final float t1, t2;

        public IntersectionResult2D(boolean intersects, Vector2D point, float t1, float t2) {
            this.intersects = intersects;
            this.point = point;
            this.t1 = t1;
            this.t2 = t2;
        }
    }

    private static IntersectionResult2D lineLineIntersection(Vector2D p1, Vector2D p2, Vector2D q1, Vector2D q2) {
        Vector2D r = p2.subtract(p1);
        Vector2D s = q2.subtract(q1);
        float rxs = r.cross(s);

        if (Math.abs(rxs) < MathUtil.EPSILON) {
            return new IntersectionResult2D(false, null, 0, 0); // Parallel or collinear
        }

        Vector2D qp = q1.subtract(p1);
        float t = qp.cross(s) / rxs;
        float u = qp.cross(r) / rxs;

        if (t >= 0 && t <= 1 && u >= 0 && u <= 1) {
            Vector2D point = new Vector2D(p1.x + r.x * t, p1.y + r.y * t);
            return new IntersectionResult2D(true, point, t, u);
        }

        return new IntersectionResult2D(false, null, t, u);
    }

    /**
     * Convert degrees to compass directions
     */
    public static String degreesToCompass(float degrees) {
        degrees = MathUtil.normalizeAngleDegrees(degrees);

        if (degrees >= 348.75f || degrees < 11.25f) return "N";
        else if (degrees < 33.75f) return "NNE";
        else if (degrees < 56.25f) return "NE";
        else if (degrees < 78.75f) return "ENE";
        else if (degrees < 101.25f) return "E";
        else if (degrees < 123.75f) return "ESE";
        else if (degrees < 146.25f) return "SE";
        else if (degrees < 168.75f) return "SSE";
        else if (degrees < 191.25f) return "S";
        else if (degrees < 213.75f) return "SSW";
        else if (degrees < 236.25f) return "SW";
        else if (degrees < 258.75f) return "WSW";
        else if (degrees < 281.25f) return "W";
        else if (degrees < 303.75f) return "WNW";
        else if (degrees < 326.25f) return "NW";
        else return "NNW";
    }

    // ==============================================
    // SPACE-SPECIFIC GEOMETRY
    // ==============================================

    /**
     * Calculate orbital path geometry
     */
    public static List<Vector3f> generateOrbitalPath(Vector3f focus, float semiMajorAxis, float eccentricity, int segments) {
        List<Vector3f> path = new ArrayList<>();

        for (int i = 0; i <= segments; i++) {
            float theta = (float) (2 * Math.PI * i / segments);
            float r = semiMajorAxis * (1 - eccentricity * eccentricity) / (1 + eccentricity * (float) Math.cos(theta));

            Vector3f point = new Vector3f(
                focus.getX() + r * (float) Math.cos(theta),
                focus.getY(),
                focus.getZ() + r * (float) Math.sin(theta)
            );
            path.add(point);
        }

        return path;
    }

    /**
     * Calculate intersection of two orbits (for orbital mechanics)
     */
    public static List<Vector3f> orbitalIntersections(Vector3f focus1, float semiMajorAxis1, float eccentricity1,
                                                    Vector3f focus2, float semiMajorAxis2, float eccentricity2) {
        // Simplified calculation - would need proper orbital mechanics for accurate results
        List<Vector3f> intersections = new ArrayList<>();

        float distance = focus1.distance(focus2);
        if (distance > semiMajorAxis1 + semiMajorAxis2 || distance < Math.abs(semiMajorAxis1 - semiMajorAxis2)) {
            return intersections; // No intersection
        }

        // Simplified approximation
        Vector3f midPoint = focus1.add(focus2).multiply(0.5f);
        Vector3f direction = focus2.subtract(focus1).normalize();

        intersections.add(midPoint.add(direction.multiply(distance * 0.3f)));
        intersections.add(midPoint.subtract(direction.multiply(distance * 0.3f)));

        return intersections;
    }

    /**
     * Generate spherical coordinates grid
     */
    public static List<Vector3f> generateSphereGrid(float radius, int longitudeSegments, int latitudeSegments) {
        List<Vector3f> grid = new ArrayList<>();

        for (int lat = 0; lat <= latitudeSegments; lat++) {
            float theta = (float) (Math.PI * lat / latitudeSegments); // 0 to π
            float sinTheta = (float) Math.sin(theta);
            float cosTheta = (float) Math.cos(theta);

            for (int lon = 0; lon <= longitudeSegments; lon++) {
                float phi = (float) (2 * Math.PI * lon / longitudeSegments); // 0 to 2π
                float sinPhi = (float) Math.sin(phi);
                float cosPhi = (float) Math.cos(phi);

                Vector3f point = new Vector3f(
                    radius * sinTheta * cosPhi,
                    radius * cosTheta,
                    radius * sinTheta * sinPhi
                );
                grid.add(point);
            }
        }

        return grid;
    }

    /**
     * Calculate gravitational sphere of influence
     */
    public static float sphereOfInfluence(float primaryMass, float secondaryMass, float separation) {
        // Simplified sphere of influence calculation
        // SOI ≈ a * (m/M)^(2/5) where a is semi-major axis, m is secondary mass, M is primary mass
        return separation * (float) Math.pow(secondaryMass / primaryMass, 0.4);
    }
}
```

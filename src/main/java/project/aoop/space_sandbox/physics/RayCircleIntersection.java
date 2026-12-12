package project.aoop.space_sandbox.physics;

public final class RayCircleIntersection {

    private RayCircleIntersection() {}

    public static double distance(double originX, double originY,
                                  double directionX, double directionY,
                                  double centerX, double centerY,
                                  double radius) {
        double fx = originX - centerX;
        double fy = originY - centerY;
        double c = fx * fx + fy * fy - radius * radius;
        if (c <= 0) return 0;

        double projection = fx * directionX + fy * directionY;
        double discriminant = projection * projection - c;
        if (discriminant < 0) return Double.POSITIVE_INFINITY;
        return -projection - Math.sqrt(discriminant);
    }
}

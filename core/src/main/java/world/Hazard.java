package world;

public class Hazard {
    // We use this to distinguish between different types of deaths
    public enum HazardType { SPIKE, WATER, FALL_ZONE }
    public HazardType type;

    public Hazard(HazardType type) {
        this.type = type;
    }
}

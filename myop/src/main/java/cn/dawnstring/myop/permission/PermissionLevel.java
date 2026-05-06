package cn.dawnstring.myop.permission;

public enum PermissionLevel {

    OWNER(3, "Owner"),
    ADMIN(2, "Admin"),
    USER(1, "User"),
    GUEST(0, "Guest");

    private final int level;
    private final String displayName;

    PermissionLevel(int level, String displayName) {
        this.level = level;
        this.displayName = displayName;
    }

    public int getLevel() {
        return level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isAtLeast(PermissionLevel other) {
        return this.level >= other.level;
    }

    public static PermissionLevel fromLevel(int level) {
        for (PermissionLevel pl : values()) {
            if (pl.level == level) return pl;
        }
        return GUEST;
    }

    public static PermissionLevel fromName(String name) {
        for (PermissionLevel pl : values()) {
            if (pl.name().equalsIgnoreCase(name) || pl.displayName.equalsIgnoreCase(name)) {
                return pl;
            }
        }
        return null;
    }
}

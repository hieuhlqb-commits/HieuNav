package com.hieuhlqb.hieunav;

public final class TrafficOverlayState {
    public final float currentSpeedKmh;
    public final int speedLimitKmh;
    public final boolean noStopping, noParking, noLeftTurn, noRightTurn, noUTurn, speedCameraAhead;
    public final int cameraDistanceMeters;
    public final String source;
    public final long updatedAtEpochMs;

    public TrafficOverlayState(float currentSpeedKmh, int speedLimitKmh,
            boolean noStopping, boolean noParking, boolean noLeftTurn,
            boolean noRightTurn, boolean noUTurn, boolean speedCameraAhead,
            int cameraDistanceMeters, String source, long updatedAtEpochMs) {
        this.currentSpeedKmh = Math.max(0f, currentSpeedKmh);
        this.speedLimitKmh = speedLimitKmh > 0 ? speedLimitKmh : -1;
        this.noStopping = noStopping;
        this.noParking = noParking;
        this.noLeftTurn = noLeftTurn;
        this.noRightTurn = noRightTurn;
        this.noUTurn = noUTurn;
        this.speedCameraAhead = speedCameraAhead;
        this.cameraDistanceMeters = cameraDistanceMeters >= 0 ? cameraDistanceMeters : -1;
        this.source = source == null ? "Không rõ nguồn" : source;
        this.updatedAtEpochMs = updatedAtEpochMs;
    }

    public static TrafficOverlayState empty() {
        return new TrafficOverlayState(0f, -1, false, false, false, false,
                false, false, -1, "Chưa có dữ liệu", 0L);
    }

    public boolean isOverSpeedLimit() {
        return speedLimitKmh > 0 && currentSpeedKmh > speedLimitKmh;
    }

    public boolean hasRestrictions() {
        return noStopping || noParking || noLeftTurn || noRightTurn || noUTurn;
    }
}

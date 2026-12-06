package com.hospital.hms.model;

import com.hospital.hms.exception.InvalidHospitalDataException;

/**
 * Concrete demonstration class implementing the {@link Resizable} interface.
 * Represents a configurable clinic notice board panel shown on the OOP Concepts page.
 *
 * <p>OOP Concept Demonstrated: Implementing an interface, encapsulation,
 * and throwing a custom exception for out-of-range dimensions.
 */
public class ClinicNoticePanel implements Resizable {

    public static final int MIN_DIMENSION = 120;
    public static final int MAX_WIDTH = 720;
    public static final int MAX_HEIGHT = 420;

    private String title;
    private int width;
    private int height;

    public ClinicNoticePanel() {
        this.title = "OPD Notice Board Panel";
        this.width = 320;
        this.height = 180;
    }

    public ClinicNoticePanel(String title, int width, int height) {
        this.title = title;
        resizeWidth(width);
        resizeHeight(height);
    }

    @Override
    public void resizeWidth(int width) {
        if (width < MIN_DIMENSION || width > MAX_WIDTH) {
            throw new InvalidHospitalDataException(
                    "INVALID_PANEL_WIDTH",
                    "Panel width must be between " + MIN_DIMENSION + " and " + MAX_WIDTH + " px.");
        }
        this.width = width;
    }

    @Override
    public void resizeHeight(int height) {
        if (height < MIN_DIMENSION || height > MAX_HEIGHT) {
            throw new InvalidHospitalDataException(
                    "INVALID_PANEL_HEIGHT",
                    "Panel height must be between " + MIN_DIMENSION + " and " + MAX_HEIGHT + " px.");
        }
        this.height = height;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /**
     * Uses Integer wrapper autoboxing to compute area for display.
     */
    public Integer getAreaPixels() {
        int rawArea = this.width * this.height;
        // Autoboxing primitive int to Integer wrapper object
        return rawArea;
    }
}

package com.hospital.hms.model;

/**
 * Interface defining resize behavior for UI or hospital display components.
 *
 * <p>OOP Concept Demonstrated: Java Interface contract with abstract methods.
 */
public interface Resizable {

    void resizeWidth(int width);

    void resizeHeight(int height);
}

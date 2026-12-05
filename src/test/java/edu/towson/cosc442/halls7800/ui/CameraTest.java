package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CameraTest {

    @Test
    void centersSmallFloorsAndClampsLargeFloorOrigins() {
        assertEquals(-3, Camera.origin(4, 10, 4));
        assertEquals(0, Camera.origin(1, 5, 20));
        assertEquals(15, Camera.origin(19, 5, 20));
        assertEquals(8, Camera.origin(10, 5, 20));
    }
}
